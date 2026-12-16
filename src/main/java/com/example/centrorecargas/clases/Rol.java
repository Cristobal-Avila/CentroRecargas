
package com.example.centrorecargas.clases;

import java.util.ArrayList;
import java.util.List;

public class Rol {

    private int idRol;
    private String nombreRol;
    private List<Permiso> permisos;

    public Rol(int idRol, String nombreRol) {
        this.idRol = idRol;
        this.nombreRol = nombreRol;
        this.permisos = new ArrayList<>();
    }

    public int getIdRol() {
        return idRol;
    }

    public void setIdRol(int idRol) {
        this.idRol = idRol;
    }

    public String getNombreRol() {
        return nombreRol;
    }

    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }

    public List<Permiso> getPermisos() {
        return permisos;
    }

    public void setPermisos(List<Permiso> permisos) {
        this.permisos = new ArrayList<>(permisos);
    }

    public void agregarPermiso(Permiso permiso) {
        permisos.add(permiso);
    }

    public void eliminarPermiso(Permiso permiso) {
        permisos.remove(permiso);
    }

    public boolean tienePermiso(String nombrePermiso) {
        return permisos.stream()
                .anyMatch(p -> p.getNombrePermiso().equalsIgnoreCase(nombrePermiso));
    }
}
