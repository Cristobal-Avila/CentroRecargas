
package com.example.centrorecargas.repository;

import com.example.centrorecargas.clases.HistorialItem;
import com.example.centrorecargas.dao.HistorialDAO;

import java.util.List;

public class HistorialRepository {

    private final HistorialDAO historialDAO = new HistorialDAO();

    public List<HistorialItem> listar() {
        return historialDAO.listar();
    }
}
