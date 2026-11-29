package co.edu.udistrital.model.enums;

/**
 * Ciclo de vida de una solicitud de asistencia dentro del sistema.
 */
public enum EstadoSolicitud {

    /** La solicitud se encuentra esperando asignacion en cola ordinaria o prioritaria. */
    PENDIENTE("Pendiente"),

    /** La solicitud cuenta con unidad y tecnico asignados y esta en rescate activo. */
    EN_ATENCION("En Atencion"),

    /** El incidente fue solucionado y trasladado al historial de cierre del dia. */
    SOLUCIONADA("Solucionada");

    private final String descripcion;

    /**
     * Constructor del enumerado.
     *
     * @param descripcion Nombre legible del estado de la solicitud.
     */
    EstadoSolicitud(String descripcion) {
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