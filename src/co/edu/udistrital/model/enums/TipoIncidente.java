package co.edu.udistrital.model.enums;

/**
 * Catalogo de incidentes viales atendidos por Asistencia Motor 360.
 */
public enum TipoIncidente {

    /** Falla mecanica general en carretera. */
    AVERIA_MECANICA("Averia Mecanica"),

    /** Daño o perdida de presion en neumaticos. */
    PINCHAZO("Pinchazo"),

    /** Descarga de bateria vehicular. */
    RECARGA_BATERIA("Recarga de Bateria"),

    /** Traslado del vehiculo mediante grua. */
    REMOLQUE_GRUA("Remolque con Grua"),

    /** Apertura de vehiculo o problemas con llaves. */
    CERRAJERIA_VEHICULAR("Cerrajeria Vehicular"),

    /** Suministro de combustible en ruta. */
    ENTREGA_COMBUSTIBLE("Entrega de Combustible"),

    /** Inspeccion preventiva en el lugar del evento. */
    DIAGNOSTICO_PREVENTIVO("Diagnostico Preventivo");

    private final String descripcion;

    /**
     * Constructor del enumerado.
     *
     * @param descripcion Nombre legible del tipo de incidente.
     */
    TipoIncidente(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Obtiene la descripcion legible del incidente.
     *
     * @return Descripcion del servicio.
     */
    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}