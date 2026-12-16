
package com.example.centrorecargas.clases;

public class Bidon {

    private int idBidon;
    private int capacidadLitros;
    private int recargasDisponibles;

    public Bidon(int idBidon, int capacidadLitros) {
        this.idBidon = idBidon;
        this.capacidadLitros = capacidadLitros;
        this.recargasDisponibles = 2;
    }

    public int getIdBidon() {
        return idBidon;
    }

    public void setIdBidon(int idBidon) {
        this.idBidon = idBidon;
    }

    public int getCapacidadLitros() {
        return capacidadLitros;
    }

    public void setCapacidadLitros(int capacidadLitros) {
        this.capacidadLitros = capacidadLitros;
    }

    public int getRecargasDisponibles() {
        return recargasDisponibles;
    }

    public void setRecargasDisponibles(int recargasDisponibles) {
        if (recargasDisponibles >= 0 && recargasDisponibles <= 2) {
            this.recargasDisponibles = recargasDisponibles;
        }
    }

    public boolean consumirRecarga() {
        if (recargasDisponibles > 0) {
            recargasDisponibles--;
            return true;
        }
        return false;
    }

    public void reiniciarRecargas() {
        recargasDisponibles = 2;
    }
}
