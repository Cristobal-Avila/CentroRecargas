
package com.example.centrorecargas.repository;

import com.example.centrorecargas.clases.RecargaBidon;
import com.example.centrorecargas.dao.RecargaBidonDAO;

import java.util.List;

public class RecargaRepository {

    private final RecargaBidonDAO recargaDAO = new RecargaBidonDAO();

    public boolean insertar(RecargaBidon recarga) {
        return recargaDAO.insertar(recarga);
    }

    public List<RecargaBidon> listar() {
        return recargaDAO.listar();
    }
}
