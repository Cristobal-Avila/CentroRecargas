
package com.example.centrorecargas.repository;

import com.example.centrorecargas.clases.Permiso;
import com.example.centrorecargas.clases.Rol;
import com.example.centrorecargas.dao.RolDAO;

import java.util.List;

public class RolRepository {

    private final RolDAO rolDAO = new RolDAO();

    public boolean insertar(Rol rol) {
        return rolDAO.insertar(rol);
    }

    public List<Rol> listar() {
        return rolDAO.listar();
    }

    public Rol buscarPorId(int id) {
        return rolDAO.buscarPorId(id);
    }

    public boolean actualizar(Rol rol) {
        return rolDAO.actualizar(rol);
    }

    public boolean eliminar(int id) {
        return rolDAO.eliminar(id);
    }

    public List<Permiso> listarPermisos(int idRol) {
        return rolDAO.listarPermisos(idRol);
    }

    public boolean actualizarPermisos(int idRol, List<Permiso> permisos) {
        return rolDAO.actualizarPermisos(idRol, permisos);
    }
}
