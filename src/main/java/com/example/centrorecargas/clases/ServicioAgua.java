
package com.example.centrorecargas.clases;

import java.time.LocalDate;

public abstract class ServicioAgua {

    protected int idServicio;
    protected LocalDate fecha;
    protected Cliente cliente;
    protected double precioFinal;
    protected String estado;
    protected Empleado empleado;

    public ServicioAgua(int idServicio, LocalDate fecha,
                        Cliente cliente, double precioFinal,
                        String estado, Empleado empleado) {

        this.idServicio = idServicio;
        this.fecha = fecha;
        this.cliente = cliente;
        this.precioFinal = precioFinal;
        this.estado = estado;
        this.empleado = empleado;
    }

    public int getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public double getPrecioFinal() {
        return precioFinal;
    }

    public void setPrecioFinal(double precioFinal) {
        this.precioFinal = precioFinal;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }
}
