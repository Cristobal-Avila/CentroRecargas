
package com.example.centrorecargas.clases;

public class Cliente {

    private int idCliente;
    private String nombreCliente;
    private String rutCliente;
    private String telefono;
    private String correo;
    private int cantidadBidones;

    public Cliente(int idCliente, String nombreCliente) {
        this(idCliente, nombreCliente, null, null, null, 0);
    }

    public Cliente(int idCliente, String nombreCliente,
                   String rutCliente, String telefono, String correo) {
        this(idCliente, nombreCliente, rutCliente, telefono, correo, 0);
    }

    public Cliente(int idCliente, String nombreCliente,
                   String rutCliente, String telefono,
                   String correo, int cantidadBidones) {
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.rutCliente = rutCliente;
        this.telefono = telefono;
        this.correo = correo;
        this.cantidadBidones = cantidadBidones;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getRutCliente() {
        return rutCliente;
    }

    public void setRutCliente(String rutCliente) {
        this.rutCliente = rutCliente;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public int getCantidadBidones() {
        return cantidadBidones;
    }

    public void setCantidadBidones(int cantidadBidones) {
        this.cantidadBidones = cantidadBidones;
    }

    @Override
    public String toString() {
        return nombreCliente;
    }
}
