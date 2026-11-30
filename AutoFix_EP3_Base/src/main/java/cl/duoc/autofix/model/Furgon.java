package cl.duoc.autofix.model;

/**
 * Furgón.
 * <p>
 * Costo del servicio: base de $35.000; si la capacidad de carga supera 1,5 toneladas, se incrementa en un 25%.
 */
public class Furgon extends Vehiculo {

    public static final String TIPO = "Furgón";
    private static final double COSTO_BASE = 35000;
    private static final double RECARGO = 0.25;

    private double capacidadCarga;

    public Furgon(String marca, int anioFabricacion, int kilometraje, double capacidadCarga) {
        super(marca, anioFabricacion, kilometraje);
        setCapacidadCarga(capacidadCarga);
    }

    public double getCapacidadCarga() {
        return capacidadCarga;
    }

    public void setCapacidadCarga(double capacidadCarga) {
        if (capacidadCarga <= 0) {
            throw new IllegalArgumentException("La capacidad de carga debe ser mayor que cero.");
        }
        this.capacidadCarga = capacidadCarga;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoServicio() {
        double costo = COSTO_BASE;
        if (capacidadCarga > 1.5) {
            costo += COSTO_BASE * RECARGO;
        }
        return costo;
    }
}
