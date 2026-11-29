package co.edu.udistrital.model.entidades;

import co.edu.udistrital.model.enums.EstadoSolicitud;
import co.edu.udistrital.model.enums.TipoCliente;
import co.edu.udistrital.model.enums.TipoIncidente;

/**
 * Representa una peticion de asistencia vial registrada por la mesa de ayuda.
 * Calcula automaticamente su puntaje de criticidad con base en el nivel de peligro,
 * la afectacion vial, la severidad del evento y el perfil del cliente.
 */
public class Solicitud {

    /** Umbral a partir del cual una solicitud se escala a la cola prioritaria. */
    public static final int UMBRAL_PRIORITARIO = 55;

    private final String codigo;
    private final Cliente cliente;
    private final TipoIncidente tipoIncidente;
    private final String ubicacion;
    private final int nivelPeligro;
    private final int afectacionVial;
    private final int severidadEvento;
    private final int puntajePrioridad;
    private final boolean prioritaria;
    private final String fechaRegistro;

    private EstadoSolicitud estado;
    private UnidadMovil unidadAsignada;
    private Tecnico tecnicoAsignado;
    private Maletin maletinAsignado;
    private String fechaCierre;

    /**
     * Construye una nueva solicitud en estado {@link EstadoSolicitud#PENDIENTE}
     * y determina si corresponde al flujo ordinario o prioritario.
     *
     * @param codigo          Identificador unico de la solicitud.
     * @param cliente         Cliente solicitante (obligatorio).
     * @param tipoIncidente   Tipo de incidente reportado.
     * @param ubicacion       Direccion o sector del incidente.
     * @param nivelPeligro    Nivel de peligro evaluado en escala de 1 a 5.
     * @param afectacionVial  Nivel de congestion o bloqueo vial en escala de 1 a 5.
     * @param severidadEvento Gravedad mecanica o de emergencia en escala de 1 a 5.
     * @param fechaRegistro   Marca de tiempo de ingreso de la solicitud.
     */
    public Solicitud(String codigo, Cliente cliente, TipoIncidente tipoIncidente, String ubicacion,
                     int nivelPeligro, int afectacionVial, int severidadEvento, String fechaRegistro) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.tipoIncidente = tipoIncidente;
        this.ubicacion = ubicacion;
        this.nivelPeligro = nivelPeligro;
        this.afectacionVial = afectacionVial;
        this.severidadEvento = severidadEvento;
        this.fechaRegistro = fechaRegistro;
        this.estado = EstadoSolicitud.PENDIENTE;
        this.fechaCierre = "";

        // Calculo transparente de prioridad sobre 100 puntos maximos
        this.puntajePrioridad = (nivelPeligro * 6)
                + (afectacionVial * 5)
                + (severidadEvento * 4)
                + cliente.getTipoCliente().getPesoPrioridad();

        // Se clasifica como prioritaria si supera el umbral o presenta factores criticos directos
        this.prioritaria = this.puntajePrioridad >= UMBRAL_PRIORITARIO
                || cliente.getTipoCliente() == TipoCliente.EMERGENCIA
                || nivelPeligro >= 4
                || afectacionVial >= 4;
    }

    /**
     * Obtiene el codigo unico de la solicitud.
     *
     * @return Codigo de la solicitud.
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Obtiene el cliente vinculado a la solicitud.
     *
     * @return Cliente solicitante.
     */
    public Cliente getCliente() {
        return cliente;
    }

    /**
     * Obtiene el tipo de incidente reportado.
     *
     * @return Tipo de incidente.
     */
    public TipoIncidente getTipoIncidente() {
        return tipoIncidente;
    }

    /**
     * Obtiene la ubicacion del evento.
     *
     * @return Direccion o sector del siniestro.
     */
    public String getUbicacion() {
        return ubicacion;
    }

    /**
     * Obtiene el nivel de peligro evaluado (1 a 5).
     *
     * @return Nivel de peligro.
     */
    public int getNivelPeligro() {
        return nivelPeligro;
    }

    /**
     * Obtiene el nivel de afectacion vial evaluado (1 a 5).
     *
     * @return Nivel de afectacion vial.
     */
    public int getAfectacionVial() {
        return afectacionVial;
    }

    /**
     * Obtiene la severidad del evento evaluada (1 a 5).
     *
     * @return Severidad del evento.
     */
    public int getSeveridadEvento() {
        return severidadEvento;
    }

    /**
     * Obtiene el puntaje total de criticidad calculado (escala de 20 a 100).
     *
     * @return Puntaje numerico de prioridad.
     */
    public int getPuntajePrioridad() {
        return puntajePrioridad;
    }

    /**
     * Indica si la solicitud debe enrutarse a la cola prioritaria.
     *
     * @return {@code true} si es critica/prioritaria; {@code false} si es ordinaria.
     */
    public boolean isPrioritaria() {
        return prioritaria;
    }

    /**
     * Obtiene la fecha y hora de registro de la solicitud.
     *
     * @return Marca temporal de registro.
     */
    public String getFechaRegistro() {
        return fechaRegistro;
    }

    /**
     * Obtiene el estado actual de la solicitud.
     *
     * @return Estado de la solicitud.
     */
    public EstadoSolicitud getEstado() {
        return estado;
    }

    /**
     * Actualiza el estado de la solicitud.
     *
     * @param estado Nuevo estado del ciclo de vida.
     */
    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado;
    }

    /**
     * Obtiene la unidad movil asignada al rescate.
     *
     * @return Unidad asignada, o {@code null} si aun esta pendiente.
     */
    public UnidadMovil getUnidadAsignada() {
        return unidadAsignada;
    }

    /**
     * Asigna una unidad movil a la solicitud.
     *
     * @param unidadAsignada Unidad despachada.
     */
    public void setUnidadAsignada(UnidadMovil unidadAsignada) {
        this.unidadAsignada = unidadAsignada;
    }

    /**
     * Obtiene el tecnico asignado a la atencion del incidente.
     *
     * @return Tecnico asignado, o {@code null} si aun esta pendiente.
     */
    public Tecnico getTecnicoAsignado() {
        return tecnicoAsignado;
    }

    /**
     * Asigna un tecnico a la solicitud.
     *
     * @param tecnicoAsignado Tecnico responsable del rescate.
     */
    public void setTecnicoAsignado(Tecnico tecnicoAsignado) {
        this.tecnicoAsignado = tecnicoAsignado;
    }

    /**
     * Obtiene el maletin de respuesta rapida vinculado al servicio.
     *
     * @return Maletin asignado, o {@code null} si no se ha despachado.
     */
    public Maletin getMaletinAsignado() {
        return maletinAsignado;
    }

    /**
     * Vincula un maletin de respuesta rapida al rescate.
     *
     * @param maletinAsignado Maletin utilizado durante la atencion.
     */
    public void setMaletinAsignado(Maletin maletinAsignado) {
        this.maletinAsignado = maletinAsignado;
    }

    /**
     * Obtiene la fecha y hora en que fue solucionado el incidente.
     *
     * @return Marca temporal de cierre, o cadena vacia si sigue abierto.
     */
    public String getFechaCierre() {
        return fechaCierre;
    }

    /**
     * Establece la fecha y hora de cierre del servicio.
     *
     * @param fechaCierre Marca temporal de solucion.
     */
    public void setFechaCierre(String fechaCierre) {
        this.fechaCierre = fechaCierre;
    }

    /**
     * Verifica la regla de negocio 8: la solicitud cuenta con recursos asignados
     * previamente (unidad movil y tecnico).
     *
     * @return {@code true} si tiene unidad y tecnico asignados; {@code false} en caso contrario.
     */
    public boolean tieneRecursosAsignados() {
        return unidadAsignada != null && tecnicoAsignado != null;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Solicitud otra = (Solicitud) obj;
        return codigo != null && codigo.equals(otra.codigo);
    }

    @Override
    public String toString() {
        return codigo + " | " + tipoIncidente.getDescripcion() + " - " + cliente.getNombre();
    }
}