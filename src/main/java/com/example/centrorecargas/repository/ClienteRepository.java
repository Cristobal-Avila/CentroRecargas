
package com.example.centrorecargas.repository;

import com.example.centrorecargas.clases.Cliente;
import com.example.centrorecargas.dao.ClienteDAO;

import java.util.List;

public class ClienteRepository {

    private final ClienteDAO clienteDAO;

    public ClienteRepository() {
        this.clienteDAO = new ClienteDAO();
    }

    public List<Cliente> listar() {
        return clienteDAO.listar();
    }

    public Cliente buscarPorId(int idCliente) {
        return clienteDAO.buscarPorId(idCliente);
    }

    public Cliente buscarPorRut(String rut) {
        return clienteDAO.buscarPorRut(rut);
    }

    public boolean insertar(Cliente cliente) {
        return clienteDAO.insertar(cliente);
    }

    public Cliente obtenerOCrear(
            String nombre,
            String rut,
            String telefono,
            String correo
    ) {
        return clienteDAO.obtenerOCrear(
                nombre, rut, telefono, correo
        );
    }
}
