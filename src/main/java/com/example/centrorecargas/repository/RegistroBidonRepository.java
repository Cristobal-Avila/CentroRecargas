
package com.example.centrorecargas.repository;

import com.example.centrorecargas.clases.RegistroBidon;
import com.example.centrorecargas.dao.RegistroBidonDAO;

import java.time.LocalDate;
import java.util.List;

public class RegistroBidonRepository {

    private final RegistroBidonDAO registroDAO = new RegistroBidonDAO();

    public boolean insertar(RegistroBidon registro) {
        return registroDAO.insertar(registro);
    }

    public List<RegistroBidon> listar() {
        return registroDAO.listar();
    }

    public RegistroBidon buscarPorId(int id) {
        return registroDAO.buscarPorId(id);
    }

    public RegistroBidon buscarRegistroActivo(int idBidon) {
        return registroDAO.buscarRegistroActivo(idBidon);
    }

    public boolean registrarDevolucion(int idRegistro, LocalDate fecha) {
        return registroDAO.registrarDevolucion(idRegistro, fecha);
    }

    public boolean eliminar(int id) {
        return registroDAO.eliminar(id);
    }
}
