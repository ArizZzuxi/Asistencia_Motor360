package co.edu.udistrital.model.enums;

/**
 * Tipos de operaciones registradas en la pila de reversion (Deshacer / Undo)
 * para recuperar la consistencia operativa ante errores de digitacion.
 */
public enum TipoAccion {

    /** Reversion de una modificacion en el estatus operativo de una unidad movil. */
    CAMBIO_ESTADO_UNIDAD("Cambio de Estado de Unidad"),

    /** Reversion del cierre prematuro de una solicitud en curso. */
    CIERRE_SOLICITUD("Cierre de Solicitud"),

    /** Reversion de la reasignacion de un tecnico a un siniestro activo. */
    REASIGNACION_TECNICO("Reasignacion de Tecnico");

    private final String descripcion;

    /**
     * Constructor del enumerado.
     *
     * @param descripcion Nombre legible de la accion operativa.
     */
    TipoAccion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Obtiene la descripcion legible del tipo de accion.
     *
     * @return Descripcion de la transaccion.
     */
    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}