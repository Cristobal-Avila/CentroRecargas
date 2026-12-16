
package com.example.centrorecargas.clases;

import java.time.LocalDate;

public class RegistroBidon {

    private int idRegistro;
    private Bidon bidon;
    private Cliente cliente;
    private LocalDate fechaEntrega;
    private LocalDate fechaDevolucion;

    public RegistroBidon(int idRegistro, Bidon bidon,
                         Cliente cliente, LocalDate fechaEntrega,
                         LocalDate fechaDevolucion) {

        this.idRegistro = idRegistro;
        this.bidon = bidon;
        this.cliente = cliente;
        this.fechaEntrega = fechaEntrega;
        this.fechaDevolucion = fechaDevolucion;
    }

    public int getIdRegistro() {
        return idRegistro;
    }

    public void setIdRegistro(int idRegistro) {
        this.idRegistro = idRegistro;
    }

    public Bidon getBidon() {
        return bidon;
    }

    public void setBidon(Bidon bidon) {
        this.bidon = bidon;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDate fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDate fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public boolean estaActivo() {
        return fechaDevolucion == null;
    }

    public void devolverBidon(LocalDate fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }
}
