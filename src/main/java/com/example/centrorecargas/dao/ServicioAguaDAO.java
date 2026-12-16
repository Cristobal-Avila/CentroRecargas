
package com.example.centrorecargas.dao;

import com.example.centrorecargas.conexion.ConexionDB;

import java.sql.*;

public class ServicioAguaDAO {

    public boolean cambiarEstado(int idServicio, String nuevoEstado) {

        String sql = """
                UPDATE servicio_agua
                SET estado = ?
                WHERE idServicio = ?
                AND estado <> 'Completado'
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, idServicio);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al cambiar estado: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int idServicio) {

        String sql = "DELETE FROM servicio_agua WHERE idServicio = ? AND estado <> 'Completado'";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idServicio);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar servicio: " + e.getMessage());
            return false;
        }
    }

    public int contarServiciosActivos(String tipoServicio) {

        String sql = """
                SELECT COUNT(*) AS total
                FROM servicio_agua
                WHERE tipoServicio = ?
                AND estado IN ('Pendiente', 'En proceso')
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tipoServicio);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al contar servicios: " + e.getMessage());
        }

        return 0;
    }
}
