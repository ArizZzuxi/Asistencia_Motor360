package co.edu.udistrital.model.enums;

/**
 * Categorias de vehiculos que conforman la flota de rescate de Asistencia Motor 360.
 */
public enum TipoUnidad {

    /** Vehiculo pesado para remolque de automoviles o buses. */
    GRUA("Grua de Remolque"),

    /** Motocicleta agil para atencion rapida en trafico denso. */
    MOTOCICLETA_RAPIDA("Motocicleta de Respuesta Rapida"),

    /** Vehiculo utilitario equipado con herramientas y repuestos. */
    VEHICULO_UTILITARIO("Vehiculo Utilitario"),

    /** Automovil ligero para diagnostico y asistencias menores. */
    COCHE_LIGERO("Coche Ligero");

    private final String descripcion;

    /**
     * Constructor del enumerado.
     *
     * @param descripcion Nombre legible de la categoria.
     */
    TipoUnidad(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Obtiene la descripcion legible del tipo de unidad.
     *
     * @return Descripcion de la categoria.
     */
    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}