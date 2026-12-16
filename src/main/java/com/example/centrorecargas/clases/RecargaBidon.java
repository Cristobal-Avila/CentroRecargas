
package com.example.centrorecargas.clases;

import com.example.centrorecargas.interfaces.Calculable;
import java.time.LocalDate;

public class RecargaBidon extends ServicioAgua implements Calculable {

    private Bidon bidon;

    public RecargaBidon(int idServicio, LocalDate fecha,
                        Cliente cliente, String estado,
                        Empleado empleado, Bidon bidon) {

        super(idServicio, fecha, cliente, 0, estado, empleado);
        this.bidon = bidon;
        this.precioFinal = calcularPrecio();
    }

    @Override
    public double calcularPrecio() {

        if (bidon.getCapacidadLitros() == 10) {
            return 4950;
        }

        if (bidon.getCapacidadLitros() == 20) {
            return 9880;
        }

        return 0;
    }

    public Bidon getBidon() {
        return bidon;
    }

    public void setBidon(Bidon bidon) {
        this.bidon = bidon;
        this.precioFinal = calcularPrecio();
    }
}
