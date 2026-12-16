
package com.example.centrorecargas.dao;

import com.example.centrorecargas.clases.HistorialItem;
import com.example.centrorecargas.conexion.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HistorialDAO {

    public List<HistorialItem> listar() {

        List<HistorialItem> historial = new ArrayList<>();

        String sql = """
                SELECT *
                FROM (
                    SELECT
                        s.idServicio,
                        s.fecha,
                        'Compra' AS tipo,
                        c.nombreCliente,
                        c.rutCliente,
                        b.idBidon,
                        b.capacidadLitros,
                        s.precioFinal,
                        COALESCE(e.nombre, 'Sin empleado') AS nombreEmpleado
                    FROM servicio_agua s
                    INNER JOIN compra_bidon cb
                        ON s.idServicio = cb.idServicio
                    INNER JOIN bidon b
                        ON cb.idBidon = b.idBidon
                    INNER JOIN cliente c
                        ON s.idCliente = c.idCliente
                    LEFT JOIN empleado e
                        ON s.idEmpleado = e.idEmpleado

                    UNION ALL

                    SELECT
                        s.idServicio,
                        s.fecha,
                        'Recarga' AS tipo,
                        c.nombreCliente,
                        c.rutCliente,
                        b.idBidon,
                        b.capacidadLitros,
                        s.precioFinal,
                        COALESCE(e.nombre, 'Sin empleado') AS nombreEmpleado
                    FROM servicio_agua s
                    INNER JOIN recarga_bidon rb
                        ON s.idServicio = rb.idServicio
                    INNER JOIN bidon b
                        ON rb.idBidon = b.idBidon
                    INNER JOIN cliente c
                        ON s.idCliente = c.idCliente
                    LEFT JOIN empleado e
                        ON s.idEmpleado = e.idEmpleado
                ) AS movimientos
                ORDER BY fecha DESC, idServicio DESC
                """;

        try (
                Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                HistorialItem item = new HistorialItem(
                        rs.getInt("idServicio"),
                        rs.getDate("fecha").toLocalDate(),
                        rs.getString("tipo"),
                        rs.getString("nombreCliente"),
                        rs.getString("rutCliente"),
                        rs.getInt("idBidon"),
                        rs.getInt("capacidadLitros"),
                        rs.getDouble("precioFinal"),
                        rs.getString("nombreEmpleado")
                );

                historial.add(item);
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error al consultar historial: " + e.getMessage()
            );

            e.printStackTrace();
        }

        return historial;
    }
}
