
package com.example.centrorecargas.dao;

import com.example.centrorecargas.clases.Cliente;
import com.example.centrorecargas.conexion.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public List<Cliente> listar() {
        List<Cliente> clientes = new ArrayList<>();

        String sql = """
            SELECT c.idCliente, c.nombreCliente, c.rutCliente,
                   c.telefono, c.correo,
                   COUNT(rb.idBidon) AS cantidadBidones
            FROM cliente c
            LEFT JOIN registro_bidon rb
                ON c.idCliente = rb.idCliente
                AND rb.fechaDevolucion IS NULL
            GROUP BY c.idCliente, c.nombreCliente,
                     c.rutCliente, c.telefono, c.correo
            ORDER BY c.idCliente
            """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error al listar clientes: " + e.getMessage());
        }

        return clientes;
    }

    public Cliente buscarPorId(int idCliente) {
        String sql = """
            SELECT c.idCliente, c.nombreCliente, c.rutCliente,
                   c.telefono, c.correo,
                   COUNT(rb.idBidon) AS cantidadBidones
            FROM cliente c
            LEFT JOIN registro_bidon rb
                ON c.idCliente = rb.idCliente
                AND rb.fechaDevolucion IS NULL
            WHERE c.idCliente = ?
            GROUP BY c.idCliente, c.nombreCliente,
                     c.rutCliente, c.telefono, c.correo
            """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar cliente: " + e.getMessage());
        }

        return null;
    }

    public Cliente buscarPorRut(String rut) {
        String sql = """
            SELECT idCliente, nombreCliente, rutCliente,
                   telefono, correo
            FROM cliente
            WHERE rutCliente = ?
            """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getInt("idCliente"),
                            rs.getString("nombreCliente"),
                            rs.getString("rutCliente"),
                            rs.getString("telefono"),
                            rs.getString("correo")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar RUT: " + e.getMessage());
        }

        return null;
    }

    public boolean insertar(Cliente cliente) {
        String sql = """
            INSERT INTO cliente
                (nombreCliente, rutCliente, telefono, correo)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombreCliente());
            ps.setString(2, cliente.getRutCliente());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al insertar cliente: " + e.getMessage());
            return false;
        }
    }

    public Cliente obtenerOCrear(String nombre, String rut,
                                 String telefono, String correo) {

        Cliente existente = buscarPorRut(rut);

        if (existente != null) {
            return existente;
        }

        Cliente nuevo = new Cliente(
                0, nombre, rut, telefono, correo
        );

        String sql = """
            INSERT INTO cliente
                (nombreCliente, rutCliente, telefono, correo)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS
             )) {

            ps.setString(1, nombre);
            ps.setString(2, rut);
            ps.setString(3, telefono);
            ps.setString(4, correo);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    nuevo.setIdCliente(rs.getInt(1));
                    return nuevo;
                }
            }

        } catch (SQLException e) {
            // Puede ocurrir si otro proceso registró el mismo RUT.
            Cliente clienteExistente = buscarPorRut(rut);

            if (clienteExistente != null) {
                return clienteExistente;
            }

            System.out.println("Error al crear cliente: " + e.getMessage());
        }

        return null;
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("idCliente"),
                rs.getString("nombreCliente"),
                rs.getString("rutCliente"),
                rs.getString("telefono"),
                rs.getString("correo"),
                rs.getInt("cantidadBidones")
        );
    }
}
