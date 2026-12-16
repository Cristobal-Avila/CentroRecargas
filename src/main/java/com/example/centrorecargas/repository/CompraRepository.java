
package com.example.centrorecargas.repository;

import com.example.centrorecargas.clases.*;
import com.example.centrorecargas.dao.BidonDAO;
import com.example.centrorecargas.dao.ClienteDAO;
import com.example.centrorecargas.dao.CompraBidonDAO;
import com.example.centrorecargas.dao.RegistroBidonDAO;

import java.util.List;

public class CompraRepository {

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final BidonDAO bidonDAO = new BidonDAO();
    private final CompraBidonDAO compraDAO = new CompraBidonDAO();
    private final RegistroBidonDAO registroDAO = new RegistroBidonDAO();

    public Cliente buscarClientePorRut(String rut) {
        return clienteDAO.buscarPorRut(rut);
    }

    public Cliente obtenerOCrearCliente(
            String nombre,
            String rut,
            String telefono,
            String correo
    ) {
        return clienteDAO.obtenerOCrear(
                nombre, rut, telefono, correo
        );
    }

    public List<Bidon> listarBidones() {
        return bidonDAO.listar();
    }

    public RegistroBidon buscarRegistroActivo(int idBidon) {
        return registroDAO.buscarRegistroActivo(idBidon);
    }

    public int contarBidonesActivos(int idCliente) {
        return compraDAO.contarBidonesActivos(idCliente);
    }

    public boolean insertarVarios(
            Cliente cliente,
            List<Bidon> bidones,
            Empleado empleado
    ) {
        return compraDAO.insertarVarios(
                cliente, bidones, empleado
        );
    }
}
