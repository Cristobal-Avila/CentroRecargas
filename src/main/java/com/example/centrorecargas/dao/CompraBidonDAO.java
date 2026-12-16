
package com.example.centrorecargas.dao;

import com.example.centrorecargas.clases.*;
import com.example.centrorecargas.conexion.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CompraBidonDAO {

    private static final int LIMITE_BIDONES = 3;

    // Mantener compatibilidad con compras individuales.
    public boolean insertar(CompraBidon compra) {

        if (compra == null || compra.getBidon() == null) {
            return false;
        }

        return insertarVarios(
                compra.getCliente(),
                List.of(compra.getBidon()),
                compra.getEmpleado()
        );
    }

    // Contar los bidones activos de un cliente.
    public int contarBidonesActivos(int idCliente) {

        String sql = """
                SELECT COUNT(*) AS total
                FROM registro_bidon
                WHERE idCliente = ?
                AND fechaDevolucion IS NULL
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error al contar bidones activos: " + e.getMessage()
            );
        }

        return -1;
    }

    // Registrar varios bidones en una sola transacción.
    public boolean insertarVarios(
            Cliente cliente,
            List<Bidon> bidones,
            Empleado empleado
    ) {

        if (cliente == null || bidones == null || bidones.isEmpty()) {
            return false;
        }

        String bloquearCliente = """
                SELECT idCliente
                FROM cliente
                WHERE idCliente = ?
                FOR UPDATE
                """;

        String contarActivos = """
                SELECT COUNT(*) AS total
                FROM registro_bidon
                WHERE idCliente = ?
                AND fechaDevolucion IS NULL
                """;

        String bloquearBidon = """
                SELECT capacidadLitros
                FROM bidon
                WHERE idBidon = ?
                FOR UPDATE
                """;

        String verificarAsignacion = """
                SELECT idRegistro
                FROM registro_bidon
                WHERE idBidon = ?
                AND fechaDevolucion IS NULL
                FOR UPDATE
                """;

        String sqlServicio = """
                INSERT INTO servicio_agua
                (fecha, idCliente, idEmpleado, precioFinal, estado, tipoServicio)
                VALUES (CURDATE(), ?, ?, ?, 'Completado', 'Compra')
                """;

        String sqlCompra = """
                INSERT INTO compra_bidon
                (idServicio, idBidon, tarifa10Litros, tarifa20Litros)
                VALUES (?, ?, 5500, 10400)
                """;

        String sqlRegistro = """
                INSERT INTO registro_bidon
                (idBidon, idCliente, fechaEntrega, fechaDevolucion)
                VALUES (?, ?, CURDATE(), NULL)
                """;

        String actualizarBidon = """
                UPDATE bidon
                SET recargasDisponibles = 2
                WHERE idBidon = ?
                """;

        try (Connection con = ConexionDB.conectar()) {

            con.setAutoCommit(false);

            try {

                // 1. Bloquear al cliente.
                try (PreparedStatement ps =
                             con.prepareStatement(bloquearCliente)) {

                    ps.setInt(1, cliente.getIdCliente());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("El cliente no existe.");
                        }
                    }
                }

                // 2. Consultar el cupo actual.
                int activos;

                try (PreparedStatement ps =
                             con.prepareStatement(contarActivos)) {

                    ps.setInt(1, cliente.getIdCliente());

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        activos = rs.getInt("total");
                    }
                }

                if (activos + bidones.size() > LIMITE_BIDONES) {
                    throw new SQLException(
                            "El cliente solo puede tener 3 bidones activos."
                    );
                }

                // 3. Comprobar que no se repitan bidones.
                Set<Integer> ids = new HashSet<>();

                for (Bidon bidon : bidones) {

                    if (bidon == null
                            || !ids.add(bidon.getIdBidon())) {
                        throw new SQLException(
                                "La selección contiene bidones inválidos o repetidos."
                        );
                    }
                }

                // 4. Validar y bloquear cada bidón.
                List<Integer> capacidades = new ArrayList<>();

                for (Bidon bidon : bidones) {

                    int capacidad;

                    try (PreparedStatement ps =
                                 con.prepareStatement(bloquearBidon)) {

                        ps.setInt(1, bidon.getIdBidon());

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                        "Uno de los bidones no existe."
                                );
                            }

                            capacidad = rs.getInt("capacidadLitros");
                        }
                    }

                    if (capacidad != 10 && capacidad != 20) {
                        throw new SQLException(
                                "Capacidad de bidón inválida."
                        );
                    }

                    try (PreparedStatement ps =
                                 con.prepareStatement(verificarAsignacion)) {

                        ps.setInt(1, bidon.getIdBidon());

                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                throw new SQLException(
                                        "Uno de los bidones ya está asignado."
                                );
                            }
                        }
                    }

                    capacidades.add(capacidad);
                }

                // 5. Registrar cada bidón como un servicio independiente.
                for (int i = 0; i < bidones.size(); i++) {

                    Bidon bidon = bidones.get(i);
                    int capacidad = capacidades.get(i);

                    double precio = capacidad == 10 ? 5500 : 10400;

                    int idServicio;

                    try (PreparedStatement ps = con.prepareStatement(
                            sqlServicio,
                            Statement.RETURN_GENERATED_KEYS
                    )) {

                        ps.setInt(1, cliente.getIdCliente());

                        if (empleado == null) {
                            ps.setNull(2, Types.INTEGER);
                        } else {
                            ps.setInt(2, empleado.getIdEmpleado());
                        }

                        ps.setDouble(3, precio);
                        ps.executeUpdate();

                        try (ResultSet rs = ps.getGeneratedKeys()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                        "No se generó el ID del servicio."
                                );
                            }

                            idServicio = rs.getInt(1);
                        }
                    }

                    // Registrar detalle de compra.
                    try (PreparedStatement ps =
                                 con.prepareStatement(sqlCompra)) {

                        ps.setInt(1, idServicio);
                        ps.setInt(2, bidon.getIdBidon());
                        ps.executeUpdate();
                    }

                    // Reiniciar recargas del bidón.
                    try (PreparedStatement ps =
                                 con.prepareStatement(actualizarBidon)) {

                        ps.setInt(1, bidon.getIdBidon());
                        ps.executeUpdate();
                    }

                    // Asignar bidón al cliente.
                    try (PreparedStatement ps =
                                 con.prepareStatement(sqlRegistro)) {

                        ps.setInt(1, bidon.getIdBidon());
                        ps.setInt(2, cliente.getIdCliente());
                        ps.executeUpdate();
                    }
                }

                con.commit();
                return true;

            } catch (SQLException e) {

                con.rollback();

                System.out.println(
                        "Error en la transacción de compra: "
                                + e.getMessage()
                );

                return false;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error al registrar compras: " + e.getMessage()
            );

            return false;
        }
    }

    public List<CompraBidon> listar() {

        List<CompraBidon> compras = new ArrayList<>();

        String sql = """
                SELECT s.*, b.idBidon, b.capacidadLitros,
                       b.recargasDisponibles,
                       c.idCliente, c.nombreCliente, c.rutCliente,
                       c.telefono, c.correo,
                       e.idEmpleado, e.nombre AS nombreEmpleado,
                       e.usuario, e.contrasena, e.idRol,
                       r.nombreRol
                FROM servicio_agua s
                INNER JOIN compra_bidon cb
                    ON s.idServicio = cb.idServicio
                INNER JOIN bidon b
                    ON cb.idBidon = b.idBidon
                INNER JOIN cliente c
                    ON s.idCliente = c.idCliente
                LEFT JOIN empleado e
                    ON s.idEmpleado = e.idEmpleado
                LEFT JOIN rol r
                    ON e.idRol = r.idRol
                ORDER BY s.fecha DESC
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cliente cliente = new Cliente(
                        rs.getInt("idCliente"),
                        rs.getString("nombreCliente"),
                        rs.getString("rutCliente"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );

                Empleado empleado = null;

                int idEmpleado = rs.getInt("idEmpleado");

                if (!rs.wasNull()) {

                    Rol rol = new Rol(
                            rs.getInt("idRol"),
                            rs.getString("nombreRol")
                    );

                    empleado = new Empleado(
                            idEmpleado,
                            rs.getString("nombreEmpleado"),
                            rs.getString("usuario"),
                            rs.getString("contrasena"),
                            rol
                    );
                }

                Bidon bidon = new Bidon(
                        rs.getInt("idBidon"),
                        rs.getInt("capacidadLitros")
                );

                bidon.setRecargasDisponibles(
                        rs.getInt("recargasDisponibles")
                );

                CompraBidon compra = new CompraBidon(
                        rs.getInt("idServicio"),
                        rs.getDate("fecha").toLocalDate(),
                        cliente,
                        rs.getString("estado"),
                        empleado,
                        bidon
                );

                compras.add(compra);
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error al listar compras: " + e.getMessage()
            );
        }

        return compras;
    }
}
