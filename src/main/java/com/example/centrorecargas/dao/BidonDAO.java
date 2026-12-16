
package com.example.centrorecargas.dao;

import com.example.centrorecargas.clases.Bidon;
import com.example.centrorecargas.conexion.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BidonDAO {

    public boolean insertar(Bidon bidon) {

        String sql = "INSERT INTO bidon (capacidadLitros, recargasDisponibles) VALUES (?, ?)";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bidon.getCapacidadLitros());
            ps.setInt(2, bidon.getRecargasDisponibles());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al insertar bidon: " + e.getMessage());
            return false;
        }
    }

    public List<Bidon> listar() {

        List<Bidon> bidones = new ArrayList<>();
        String sql = "SELECT * FROM bidon";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Bidon bidon = new Bidon(
                        rs.getInt("idBidon"),
                        rs.getInt("capacidadLitros")
                );

                bidon.setRecargasDisponibles(
                        rs.getInt("recargasDisponibles")
                );

                bidones.add(bidon);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar bidones: " + e.getMessage());
        }

        return bidones;
    }

    public Bidon buscarPorId(int id) {

        String sql = "SELECT * FROM bidon WHERE idBidon = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Bidon bidon = new Bidon(
                            rs.getInt("idBidon"),
                            rs.getInt("capacidadLitros")
                    );

                    bidon.setRecargasDisponibles(
                            rs.getInt("recargasDisponibles")
                    );

                    return bidon;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar bidon: " + e.getMessage());
        }

        return null;
    }

    public boolean actualizar(Bidon bidon) {

        String sql = "UPDATE bidon SET capacidadLitros = ?, recargasDisponibles = ? WHERE idBidon = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bidon.getCapacidadLitros());
            ps.setInt(2, bidon.getRecargasDisponibles());
            ps.setInt(3, bidon.getIdBidon());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar bidon: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {

        String sql = "DELETE FROM bidon WHERE idBidon = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar bidon: " + e.getMessage());
            return false;
        }
    }
}
