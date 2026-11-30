package cl.duoc.sonrisasana.model;

/**
 * Datos comunes de todos los registros de tipo tratamiento.
 * <p>
 * El identificador (id) vale 0 mientras el registro no ha sido almacenado.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class Tratamiento {

    private int id;
    private String descripcion;
    private int sesiones;
    private int duracion;

    protected Tratamiento(String descripcion, int sesiones, int duracion) {
        setDescripcion(descripcion);
        setSesiones(sesiones);
        setDuracion(duracion);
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getSesiones() {
        return sesiones;
    }

    public void setSesiones(int sesiones) {
        if (sesiones < 1 || sesiones > 12) {
            throw new IllegalArgumentException("El número de sesiones debe estar entre 1 y 12.");
        }
        this.sesiones = sesiones;
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        if (duracion <= 0) {
            throw new IllegalArgumentException("La duración debe ser mayor que cero.");
        }
        this.duracion = duracion;
    }

    /** @return tipo del registro: "Ortodoncia" o "Implante". */
    public abstract String getTipo();

    /** @return costo del tratamiento, en pesos. */
    public abstract double calcularCostoTratamiento();
}
