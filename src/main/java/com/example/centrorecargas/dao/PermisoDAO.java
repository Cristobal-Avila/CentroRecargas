
package com.example.centrorecargas.dao;

import com.example.centrorecargas.clases.Permiso;
import com.example.centrorecargas.conexion.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PermisoDAO {

    public boolean insertar(Permiso permiso) {
        String sql = """
                INSERT INTO permiso (nombrePermiso, descripcion)
                VALUES (?, ?)
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, permiso.getNombrePermiso());
            ps.setString(2, permiso.getDescripcion());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al insertar permiso: " + e.getMessage());
            return false;
        }
    }

    public List<Permiso> listar() {
        List<Permiso> permisos = new ArrayList<>();
        String sql = "SELECT * FROM permiso";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                permisos.add(new Permiso(
                        rs.getInt("idPermiso"),
                        rs.getString("nombrePermiso"),
                        rs.getString("descripcion")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar permisos: " + e.getMessage());
        }

        return permisos;
    }

    public Permiso buscarPorId(int id) {
        String sql = "SELECT * FROM permiso WHERE idPermiso = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Permiso(
                            rs.getInt("idPermiso"),
                            rs.getString("nombrePermiso"),
                            rs.getString("descripcion")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar permiso: " + e.getMessage());
        }

        return null;
    }

    public boolean actualizar(Permiso permiso) {
        String sql = """
                UPDATE permiso
                SET nombrePermiso = ?, descripcion = ?
                WHERE idPermiso = ?
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, permiso.getNombrePermiso());
            ps.setString(2, permiso.getDescripcion());
            ps.setInt(3, permiso.getIdPermiso());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar permiso: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM permiso WHERE idPermiso = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar permiso: " + e.getMessage());
            return false;
        }
    }
}
