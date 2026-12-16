
package com.example.centrorecargas.dao;

import com.example.centrorecargas.clases.Empleado;
import com.example.centrorecargas.clases.Rol;
import com.example.centrorecargas.conexion.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpleadoDAO {

    public boolean insertar(Empleado empleado) {

        String sql = "INSERT INTO empleado (nombre, usuario, contrasena, idRol) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getUsuario());
            ps.setString(3, empleado.getContrasena());
            ps.setInt(4, empleado.getRol().getIdRol());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al insertar empleado: " + e.getMessage());
            return false;
        }
    }

    public List<Empleado> listar() {

        List<Empleado> empleados = new ArrayList<>();

        String sql = """
                SELECT e.*, r.nombreRol
                FROM empleado e
                INNER JOIN rol r ON e.idRol = r.idRol
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Rol rol = new Rol(
                        rs.getInt("idRol"),
                        rs.getString("nombreRol")
                );

                empleados.add(new Empleado(
                        rs.getInt("idEmpleado"),
                        rs.getString("nombre"),
                        rs.getString("usuario"),
                        rs.getString("contrasena"),
                        rol
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar empleados: " + e.getMessage());
        }

        return empleados;
    }

    public Empleado buscarPorId(int id) {

        String sql = """
                SELECT e.*, r.nombreRol
                FROM empleado e
                INNER JOIN rol r ON e.idRol = r.idRol
                WHERE e.idEmpleado = ?
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Rol rol = new Rol(
                            rs.getInt("idRol"),
                            rs.getString("nombreRol")
                    );

                    return new Empleado(
                            rs.getInt("idEmpleado"),
                            rs.getString("nombre"),
                            rs.getString("usuario"),
                            rs.getString("contrasena"),
                            rol
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar empleado: " + e.getMessage());
        }

        return null;
    }

    public boolean actualizar(Empleado empleado) {

        String sql = """
                UPDATE empleado
                SET nombre = ?, usuario = ?, contrasena = ?, idRol = ?
                WHERE idEmpleado = ?
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, empleado.getNombre());
            ps.setString(2, empleado.getUsuario());
            ps.setString(3, empleado.getContrasena());
            ps.setInt(4, empleado.getRol().getIdRol());
            ps.setInt(5, empleado.getIdEmpleado());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar empleado: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {

        String sql = "DELETE FROM empleado WHERE idEmpleado = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar empleado: " + e.getMessage());
            return false;
        }
    }


    public Empleado buscarPorUsuario(String usuario) {

        String sql = """
            SELECT e.*, r.nombreRol
            FROM empleado e
            INNER JOIN rol r ON e.idRol = r.idRol
            WHERE e.usuario = ?
            """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Rol rol = new Rol(
                            rs.getInt("idRol"),
                            rs.getString("nombreRol")
                    );

                    return new Empleado(
                            rs.getInt("idEmpleado"),
                            rs.getString("nombre"),
                            rs.getString("usuario"),
                            rs.getString("contrasena"),
                            rol
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar empleado por usuario: " + e.getMessage());
        }

        return null;
    }

}
