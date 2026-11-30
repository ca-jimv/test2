package cl.duoc.autofix.model;

/**
 * Auto.
 * <p>
 * Costo del servicio: base de $25.000; si no cuenta con garantía de fábrica vigente, se incrementa en un 30%.
 */
public class Auto extends Vehiculo implements Garantizable {

    public static final String TIPO = "Auto";
    private static final double COSTO_BASE = 25000;
    private static final double RECARGO = 0.3;

    private String modelo;
    private boolean garantiaFabrica;
    private boolean garantiaActiva;

    public Auto(String marca, int anioFabricacion, int kilometraje, String modelo, boolean garantiaFabrica, boolean garantiaActiva) {
        super(marca, anioFabricacion, kilometraje);
        setModelo(modelo);
        this.garantiaFabrica = garantiaFabrica;
        this.garantiaActiva = garantiaActiva;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public boolean isGarantiaFabrica() {
        return garantiaFabrica;
    }

    public void setGarantiaFabrica(boolean garantiaFabrica) {
        this.garantiaFabrica = garantiaFabrica;
    }

    @Override
    public boolean isGarantiaActiva() {
        return garantiaActiva;
    }

    @Override
    public void setGarantiaActiva(boolean garantiaActiva) {
        this.garantiaActiva = garantiaActiva;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoServicio() {
        double costo = COSTO_BASE;
        if (!garantiaFabrica) {
            costo += COSTO_BASE * RECARGO;
        }
        return costo;
    }
}
