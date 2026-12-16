
package com.example.centrorecargas.dao;

import com.example.centrorecargas.clases.*;
import com.example.centrorecargas.conexion.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecargaBidonDAO {

    public boolean insertar(RecargaBidon recarga) {

        String sqlCliente = """
            SELECT idCliente
            FROM cliente
            WHERE idCliente = ?
            FOR UPDATE
            """;

        String sqlBidon = """
            SELECT b.capacidadLitros, b.recargasDisponibles
            FROM registro_bidon rb
            INNER JOIN bidon b ON rb.idBidon = b.idBidon
            WHERE rb.idBidon = ?
            AND rb.idCliente = ?
            AND rb.fechaDevolucion IS NULL
            FOR UPDATE
            """;

        String sqlServicio = """
            INSERT INTO servicio_agua
            (fecha, idCliente, idEmpleado, precioFinal, estado, tipoServicio)
            VALUES (CURDATE(), ?, ?, ?, 'Completado', 'Recarga')
            """;

        String sqlRecarga = """
            INSERT INTO recarga_bidon
            (idServicio, idBidon, descuento10Litros, descuento20Litros)
            VALUES (?, ?, 10.00, 5.00)
            """;

        String sqlDescontar = """
            UPDATE bidon
            SET recargasDisponibles = recargasDisponibles - 1
            WHERE idBidon = ?
            AND recargasDisponibles > 0
            """;

        String sqlDevolver = """
            UPDATE registro_bidon
            SET fechaDevolucion = CURDATE()
            WHERE idBidon = ?
            AND idCliente = ?
            AND fechaDevolucion IS NULL
            """;

        try (Connection con = ConexionDB.conectar()) {

            con.setAutoCommit(false);

            try {

                // 1. Validar cliente.
                try (PreparedStatement ps = con.prepareStatement(sqlCliente)) {

                    ps.setInt(1, recarga.getCliente().getIdCliente());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("El cliente no existe.");
                        }
                    }
                }

                // 2. Validar pertenencia y bloquear bidón.
                int capacidad;
                int recargasDisponibles;

                try (PreparedStatement ps = con.prepareStatement(sqlBidon)) {

                    ps.setInt(1, recarga.getBidon().getIdBidon());
                    ps.setInt(2, recarga.getCliente().getIdCliente());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "El bidón no está asignado a este cliente."
                            );
                        }

                        capacidad = rs.getInt("capacidadLitros");
                        recargasDisponibles = rs.getInt("recargasDisponibles");
                    }
                }

                // 3. Validar recargas disponibles.
                if (recargasDisponibles <= 0) {
                    throw new SQLException(
                            "El bidón no tiene recargas disponibles."
                    );
                }

                // 4. Validar capacidad.
                if (recarga.getBidon().getCapacidadLitros() != capacidad) {
                    throw new SQLException(
                            "La capacidad del bidón no coincide."
                    );
                }

                // 5. Calcular precio.
                double precio;

                if (capacidad == 10) {
                    precio = 4950;
                } else if (capacidad == 20) {
                    precio = 9880;
                } else {
                    throw new SQLException(
                            "Capacidad de bidón no válida."
                    );
                }

                // 6. Registrar servicio.
                int idServicio;

                try (PreparedStatement ps = con.prepareStatement(
                        sqlServicio,
                        Statement.RETURN_GENERATED_KEYS
                )) {

                    ps.setInt(1, recarga.getCliente().getIdCliente());

                    if (recarga.getEmpleado() != null) {
                        ps.setInt(2, recarga.getEmpleado().getIdEmpleado());
                    } else {
                        ps.setNull(2, Types.INTEGER);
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

                // 7. Registrar detalle de recarga.
                try (PreparedStatement ps = con.prepareStatement(sqlRecarga)) {

                    ps.setInt(1, idServicio);
                    ps.setInt(2, recarga.getBidon().getIdBidon());
                    ps.executeUpdate();
                }

                // 8. Descontar una recarga.
                try (PreparedStatement ps = con.prepareStatement(sqlDescontar)) {

                    ps.setInt(1, recarga.getBidon().getIdBidon());

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException(
                                "No fue posible descontar la recarga."
                        );
                    }
                }

                // 9. Devolver automáticamente si era la última recarga.
                if (recargasDisponibles == 1) {

                    try (PreparedStatement ps = con.prepareStatement(sqlDevolver)) {

                        ps.setInt(1, recarga.getBidon().getIdBidon());
                        ps.setInt(2, recarga.getCliente().getIdCliente());

                        if (ps.executeUpdate() == 0) {
                            throw new SQLException(
                                    "No fue posible devolver el bidón."
                            );
                        }
                    }
                }

                // 10. Confirmar transacción.
                con.commit();
                return true;

            } catch (SQLException e) {

                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error al registrar recarga: " + e.getMessage()
            );

            return false;
        }
    }

    public List<RecargaBidon> listar() {

        List<RecargaBidon> recargas = new ArrayList<>();

        String sql = """
            SELECT s.*,
                   b.idBidon,
                   b.capacidadLitros,
                   b.recargasDisponibles,
                   c.nombreCliente,
                   e.idEmpleado,
                   e.nombre AS nombreEmpleado,
                   e.usuario,
                   e.contrasena,
                   e.idRol,
                   r.nombreRol
            FROM servicio_agua s
            INNER JOIN recarga_bidon rb
                ON s.idServicio = rb.idServicio
            INNER JOIN bidon b
                ON rb.idBidon = b.idBidon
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
                        rs.getString("nombreCliente")
                );

                Empleado empleado = null;

                if (rs.getObject("idEmpleado") != null) {

                    Rol rol = new Rol(
                            rs.getInt("idRol"),
                            rs.getString("nombreRol")
                    );

                    empleado = new Empleado(
                            rs.getInt("idEmpleado"),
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

                RecargaBidon recarga = new RecargaBidon(
                        rs.getInt("idServicio"),
                        rs.getDate("fecha").toLocalDate(),
                        cliente,
                        rs.getString("estado"),
                        empleado,
                        bidon
                );

                recargas.add(recarga);
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error al listar recargas: " + e.getMessage()
            );
        }

        return recargas;
    }
}
