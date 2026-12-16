
package com.example.centrorecargas.dao;

import com.example.centrorecargas.clases.Permiso;
import com.example.centrorecargas.clases.Rol;
import com.example.centrorecargas.conexion.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RolDAO {

    public boolean insertar(Rol rol) {
        String sql = "INSERT INTO rol (nombreRol) VALUES (?)";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rol.getNombreRol());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al insertar rol: " + e.getMessage());
            return false;
        }
    }

    public List<Rol> listar() {
        List<Rol> roles = new ArrayList<>();
        String sql = "SELECT * FROM rol";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Rol rol = new Rol(
                        rs.getInt("idRol"),
                        rs.getString("nombreRol")
                );

                rol.setPermisos(listarPermisos(rs.getInt("idRol")));
                roles.add(rol);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar roles: " + e.getMessage());
        }

        return roles;
    }

    public Rol buscarPorId(int id) {
        String sql = "SELECT * FROM rol WHERE idRol = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Rol rol = new Rol(
                            rs.getInt("idRol"),
                            rs.getString("nombreRol")
                    );

                    rol.setPermisos(listarPermisos(id));
                    return rol;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar rol: " + e.getMessage());
        }

        return null;
    }

    public boolean actualizar(Rol rol) {
        String sql = "UPDATE rol SET nombreRol = ? WHERE idRol = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rol.getNombreRol());
            ps.setInt(2, rol.getIdRol());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar rol: " + e.getMessage());
            return false;
        }
    }


    public boolean eliminar(int id) {
        String sqlPermisos = "DELETE FROM rol_permiso WHERE idRol = ?";
        String sqlRol = "DELETE FROM rol WHERE idRol = ?";

        try (Connection con = ConexionDB.conectar()) {
            con.setAutoCommit(false);

            try (
                    PreparedStatement psPermisos = con.prepareStatement(sqlPermisos);
                    PreparedStatement psRol = con.prepareStatement(sqlRol)
            ) {
                // Primero elimina las relaciones con los permisos.
                psPermisos.setInt(1, id);
                psPermisos.executeUpdate();

                // Después elimina el rol.
                psRol.setInt(1, id);
                int filas = psRol.executeUpdate();

                if (filas > 0) {
                    con.commit();
                    return true;
                }

                con.rollback();
                return false;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Error al eliminar rol: " + e.getMessage());
            return false;
        }
    }


    public List<Permiso> listarPermisos(int idRol) {
        List<Permiso> permisos = new ArrayList<>();

        String sql = """
                SELECT p.idPermiso, p.nombrePermiso, p.descripcion
                FROM permiso p
                INNER JOIN rol_permiso rp ON p.idPermiso = rp.idPermiso
                WHERE rp.idRol = ?
                """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idRol);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    permisos.add(new Permiso(
                            rs.getInt("idPermiso"),
                            rs.getString("nombrePermiso"),
                            rs.getString("descripcion")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al listar permisos del rol: " + e.getMessage());
        }

        return permisos;
    }

    public boolean actualizarPermisos(int idRol, List<Permiso> permisos) {
        String eliminar = "DELETE FROM rol_permiso WHERE idRol = ?";
        String insertar = """
                INSERT INTO rol_permiso (idRol, idPermiso)
                VALUES (?, ?)
                """;

        try (Connection con = ConexionDB.conectar()) {
            con.setAutoCommit(false);

            try (PreparedStatement psEliminar = con.prepareStatement(eliminar);
                 PreparedStatement psInsertar = con.prepareStatement(insertar)) {

                psEliminar.setInt(1, idRol);
                psEliminar.executeUpdate();

                for (Permiso permiso : permisos) {
                    psInsertar.setInt(1, idRol);
                    psInsertar.setInt(2, permiso.getIdPermiso());
                    psInsertar.addBatch();
                }

                psInsertar.executeBatch();
                con.commit();

                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Error al actualizar permisos: " + e.getMessage());
            return false;
        }
    }
}
