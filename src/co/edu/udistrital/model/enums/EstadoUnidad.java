package co.edu.udistrital.model.enums;

/**
 * Estados operativos mutuamente excluyentes de una unidad movil.
 * Garantiza que una unidad no pueda figurar como disponible y asignada al mismo tiempo.
 */
public enum EstadoUnidad {

    /** La unidad esta lista para ser despachada a un nuevo incidente. */
    DISPONIBLE("Disponible"),

    /** La unidad se encuentra atendiendo actualmente un siniestro activo. */
    ASIGNADA("Asignada"),

    /** La unidad esta en taller y tiene bloqueada cualquier asignacion. */
    EN_MANTENIMIENTO("En Mantenimiento");

    private final String descripcion;

    /**
     * Constructor del enumerado.
     *
     * @param descripcion Nombre legible del estado.
     */
    EstadoUnidad(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Obtiene la descripcion legible del estado.
     *
     * @return Descripcion del estado operativo.
     */
    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}