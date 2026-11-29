package co.edu.udistrital.model.enums;

/**
 * Estados vigentes del personal tecnico de asistencia vial.
 * Permite controlar que ningun tecnico atienda mas de un servicio simultaneamente.
 */
public enum EstadoTecnico {

    /** El tecnico esta libre para ser vinculado a una solicitud. */
    LIBRE("Libre"),

    /** El tecnico se encuentra asignado a un servicio activo. */
    EN_ATENCION("En Atencion");

    private final String descripcion;

    /**
     * Constructor del enumerado.
     *
     * @param descripcion Nombre legible del estado del tecnico.
     */
    EstadoTecnico(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Obtiene la descripcion legible del estado.
     *
     * @return Descripcion del estado.
     */
    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}