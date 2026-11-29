package co.edu.udistrital.model.enums;

/**
 * Perfiles de cliente atendidos por la organizacion y su aporte numerico
 * al calculo de prioridad de las solicitudes criticas.
 */
public enum TipoCliente {

    /** Conductor particular estandar. */
    PARTICULAR("Conductor Particular", 5),

    /** Usuario cubierto mediante convenio con compania de seguros. */
    ASEGURADORA("Compania de Seguros", 10),

    /** Vehiculo perteneciente a una flota de transporte o autobus de pasajeros. */
    FLOTA_TRANSPORTE("Flota de Transporte", 18),

    /** Vehiculo de emergencia, como una ambulancia inmovilizada. */
    EMERGENCIA("Vehiculo de Emergencia", 25);

    private final String descripcion;
    private final int pesoPrioridad;

    /**
     * Constructor del enumerado.
     *
     * @param descripcion   Nombre legible del perfil de cliente.
     * @param pesoPrioridad Puntaje aportado al calculo de criticidad (5 a 25).
     */
    TipoCliente(String descripcion, int pesoPrioridad) {
        this.descripcion = descripcion;
        this.pesoPrioridad = pesoPrioridad;
    }

    /**
     * Obtiene la descripcion legible del tipo de cliente.
     *
     * @return Descripcion del perfil.
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Obtiene el peso numerico que este perfil aporta a la prioridad de atencion.
     *
     * @return Puntaje de prioridad del perfil.
     */
    public int getPesoPrioridad() {
        return pesoPrioridad;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}