package cl.duoc.sonrisasana.model;

/**
 * Implante.
 * <p>
 * Costo del tratamiento: base de $350.000; si incluye corona de porcelana, se incrementa en un 20%.
 */
public class Implante extends Tratamiento {

    public static final String TIPO = "Implante";
    private static final double COSTO_BASE = 350000;
    private static final double RECARGO = 0.2;

    private boolean coronaPorcelana;

    public Implante(String descripcion, int sesiones, int duracion, boolean coronaPorcelana) {
        super(descripcion, sesiones, duracion);
        this.coronaPorcelana = coronaPorcelana;
    }

    public boolean isCoronaPorcelana() {
        return coronaPorcelana;
    }

    public void setCoronaPorcelana(boolean coronaPorcelana) {
        this.coronaPorcelana = coronaPorcelana;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoTratamiento() {
        double costo = COSTO_BASE;
        if (coronaPorcelana) {
            costo += COSTO_BASE * RECARGO;
        }
        return costo;
    }
}
