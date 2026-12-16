
package com.example.centrorecargas.repository;

import com.example.centrorecargas.clases.Bidon;
import com.example.centrorecargas.dao.BidonDAO;

import java.util.List;

public class BidonRepository {

    private final BidonDAO bidonDAO;

    public BidonRepository() {
        this.bidonDAO = new BidonDAO();
    }

    public boolean insertar(Bidon bidon) {
        return bidonDAO.insertar(bidon);
    }

    public List<Bidon> listar() {
        return bidonDAO.listar();
    }

    public Bidon buscarPorId(int id) {
        return bidonDAO.buscarPorId(id);
    }

    public boolean actualizar(Bidon bidon) {
        return bidonDAO.actualizar(bidon);
    }

    public boolean eliminar(int id) {
        return bidonDAO.eliminar(id);
    }
}
