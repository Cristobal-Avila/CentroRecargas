
package com.example.centrorecargas.repository;

import com.example.centrorecargas.clases.Empleado;
import com.example.centrorecargas.dao.EmpleadoDAO;

import java.util.List;

public class EmpleadoRepository {

    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();

    public boolean insertar(Empleado empleado) {
        return empleadoDAO.insertar(empleado);
    }

    public List<Empleado> listar() {
        return empleadoDAO.listar();
    }

    public Empleado buscarPorId(int id) {
        return empleadoDAO.buscarPorId(id);
    }

    public boolean actualizar(Empleado empleado) {
        return empleadoDAO.actualizar(empleado);
    }

    public boolean eliminar(int id) {
        return empleadoDAO.eliminar(id);
    }

    public Empleado buscarPorUsuario(String usuario) {
        return empleadoDAO.buscarPorUsuario(usuario);
    }
}
