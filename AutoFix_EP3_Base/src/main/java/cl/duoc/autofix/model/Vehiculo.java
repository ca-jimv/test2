package cl.duoc.autofix.model;

/**
 * Datos comunes de todos los registros de tipo vehículo.
 * <p>
 * El identificador (id) vale 0 mientras el registro no ha sido almacenado.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class Vehiculo {

    private int id;
    private String marca;
    private int anioFabricacion;
    private int kilometraje;

    protected Vehiculo(String marca, int anioFabricacion, int kilometraje) {
        setMarca(marca);
        setAnioFabricacion(anioFabricacion);
        setKilometraje(kilometraje);
    }

    /** @return identificador (0 si aún no ha sido almacenado). */
    public int getId() {
        return id;
    }

    /** @param id identificador asignado al almacenar el registro (no negativo). */
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        if (anioFabricacion < 1990 || anioFabricacion > 2026) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre 1990 y 2026.");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public int getKilometraje() {
        return kilometraje;
    }

    public void setKilometraje(int kilometraje) {
        if (kilometraje <= 0) {
            throw new IllegalArgumentException("El kilometraje debe ser mayor que cero.");
        }
        this.kilometraje = kilometraje;
    }

    /** @return tipo del registro: "Auto" o "Furgón". */
    public abstract String getTipo();

    /** @return costo del servicio, en pesos. */
    public abstract double calcularCostoServicio();
}
