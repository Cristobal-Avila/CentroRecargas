
package com.example.centrorecargas.dao;

import com.example.centrorecargas.clases.Bidon;
import com.example.centrorecargas.clases.Cliente;
import com.example.centrorecargas.clases.RegistroBidon;
import com.example.centrorecargas.conexion.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RegistroBidonDAO {

    public boolean insertar(RegistroBidon registro) {
        String sql = """
                INSERT INTO registro_bidon
                (idBidon, idCliente, fechaEntrega, fechaDevolucion)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, registro.getBidon().getIdBidon());
            ps.setInt(2, registro.getCliente().getIdCliente());
            ps.setDate(3, Date.valueOf(registro.getFechaEntrega()));

            if (registro.getFechaDevolucion() == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, Date.valueOf(registro.getFechaDevolucion()));
            }

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al insertar registro: " + e.getMessage());
            return false;
        }
    }

    public List<RegistroBidon> listar() {
        List<RegistroBidon> registros = new ArrayList<>();

        String sql = """
                SELECT r.*, b.capacidadLitros, b.recargasDisponibles,
                       c.nombreCliente
                FROM registro_bidon r
                INNER JOIN bidon b ON r.idBidon = b.idBidon
                INNER JOIN cliente c ON r.idCliente = c.idCliente
                ORDER BY r.fechaEntrega DESC
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                registros.add(mapearRegistro(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar registros: " + e.getMessage());
        }

        return registros;
    }

    public RegistroBidon buscarPorId(int id) {
        String sql = """
                SELECT r.*, b.capacidadLitros, b.recargasDisponibles,
                       c.nombreCliente
                FROM registro_bidon r
                INNER JOIN bidon b ON r.idBidon = b.idBidon
                INNER JOIN cliente c ON r.idCliente = c.idCliente
                WHERE r.idRegistro = ?
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearRegistro(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar registro: " + e.getMessage());
        }

        return null;
    }

    public RegistroBidon buscarRegistroActivo(int idBidon) {
        String sql = """
                SELECT r.*, b.capacidadLitros, b.recargasDisponibles,
                       c.nombreCliente
                FROM registro_bidon r
                INNER JOIN bidon b ON r.idBidon = b.idBidon
                INNER JOIN cliente c ON r.idCliente = c.idCliente
                WHERE r.idBidon = ? AND r.fechaDevolucion IS NULL
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idBidon);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearRegistro(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar registro activo: " + e.getMessage());
        }

        return null;
    }

    public boolean registrarDevolucion(int idRegistro, java.time.LocalDate fecha) {
        String sql = """
                UPDATE registro_bidon
                SET fechaDevolucion = ?
                WHERE idRegistro = ? AND fechaDevolucion IS NULL
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fecha));
            ps.setInt(2, idRegistro);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al registrar devolución: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM registro_bidon WHERE idRegistro = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar registro: " + e.getMessage());
            return false;
        }
    }

    private RegistroBidon mapearRegistro(ResultSet rs) throws SQLException {

        Bidon bidon = new Bidon(
                rs.getInt("idBidon"),
                rs.getInt("capacidadLitros")
        );

        bidon.setRecargasDisponibles(rs.getInt("recargasDisponibles"));

        Cliente cliente = new Cliente(
                rs.getInt("idCliente"),
                rs.getString("nombreCliente")
        );

        Date fechaDevolucion = rs.getDate("fechaDevolucion");

        return new RegistroBidon(
                rs.getInt("idRegistro"),
                bidon,
                cliente,
                rs.getDate("fechaEntrega").toLocalDate(),
                fechaDevolucion == null ? null : fechaDevolucion.toLocalDate()
        );
    }
}
