
package com.example.centrorecargas.clases;

import java.time.LocalDate;

public class HistorialItem {

    private int idServicio;
    private LocalDate fecha;
    private String tipo;
    private String nombreCliente;
    private String rutCliente;
    private int idBidon;
    private int capacidadLitros;
    private double precioFinal;
    private String nombreEmpleado;

    public HistorialItem(
            int idServicio,
            LocalDate fecha,
            String tipo,
            String nombreCliente,
            String rutCliente,
            int idBidon,
            int capacidadLitros,
            double precioFinal,
            String nombreEmpleado
    ) {
        this.idServicio = idServicio;
        this.fecha = fecha;
        this.tipo = tipo;
        this.nombreCliente = nombreCliente;
        this.rutCliente = rutCliente;
        this.idBidon = idBidon;
        this.capacidadLitros = capacidadLitros;
        this.precioFinal = precioFinal;
        this.nombreEmpleado = nombreEmpleado;
    }

    public int getIdServicio() {
        return idServicio;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public String getRutCliente() {
        return rutCliente;
    }

    public int getIdBidon() {
        return idBidon;
    }

    public int getCapacidadLitros() {
        return capacidadLitros;
    }

    public double getPrecioFinal() {
        return precioFinal;
    }

    public String getNombreEmpleado() {
        return nombreEmpleado;
    }
}
