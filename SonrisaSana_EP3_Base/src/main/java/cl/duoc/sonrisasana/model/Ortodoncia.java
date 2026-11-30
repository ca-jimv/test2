package cl.duoc.sonrisasana.model;

/**
 * Ortodoncia.
 * <p>
 * Costo del tratamiento: base de $85.000; si el paciente no cuenta con plan dental previo, se incrementa en un 15%.
 */
public class Ortodoncia extends Tratamiento implements Financiable {

    public static final String TIPO = "Ortodoncia";
    private static final double COSTO_BASE = 85000;
    private static final double RECARGO = 0.15;

    private String brackets;
    private boolean planPrevio;
    private boolean financiamiento;

    public Ortodoncia(String descripcion, int sesiones, int duracion, String brackets, boolean planPrevio, boolean financiamiento) {
        super(descripcion, sesiones, duracion);
        setBrackets(brackets);
        this.planPrevio = planPrevio;
        this.financiamiento = financiamiento;
    }

    public String getBrackets() {
        return brackets;
    }

    public void setBrackets(String brackets) {
        if (brackets == null || brackets.isBlank()) {
            throw new IllegalArgumentException("El tipo de brackets no puede estar vacío.");
        }
        this.brackets = brackets.trim();
    }

    public boolean isPlanPrevio() {
        return planPrevio;
    }

    public void setPlanPrevio(boolean planPrevio) {
        this.planPrevio = planPrevio;
    }

    @Override
    public boolean isFinanciamiento() {
        return financiamiento;
    }

    @Override
    public void setFinanciamiento(boolean financiamiento) {
        this.financiamiento = financiamiento;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoTratamiento() {
        double costo = COSTO_BASE;
        if (!planPrevio) {
            costo += COSTO_BASE * RECARGO;
        }
        return costo;
    }
}
