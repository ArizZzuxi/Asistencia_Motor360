package co.edu.udistrital.model.entidades;

import co.edu.udistrital.model.enums.EstadoUnidad;
import co.edu.udistrital.model.enums.TipoAccion;

/**
 * Encapsula los datos de una transaccion operativa reversible almacenada en la
 * pila de historial (Deshacer / Undo). Permite restaurar el estado previo exacto
 * sin comprometer otros servicios procesados correctamente.
 */
public class AccionOperativa {

    private final TipoAccion tipoAccion;
    private final String descripcion;
    private final String fechaHora;

    private UnidadMovil unidadAfectada;
    private EstadoUnidad estadoUnidadAnterior;
    private Solicitud solicitudAfectada;
    private Tecnico tecnicoAnterior;
    private Tecnico tecnicoNuevo;
    private Maletin maletinAfectado;

    /**
     * Constructor privado utilizado por los metodos fabrica para garantizar
     * que cada tipo de accion almacene exactamente las referencias que requiere.
     *
     * @param tipoAccion  Categoria de la transaccion reversible.
     * @param descripcion Resumen legible de la operacion ejecutada.
     * @param fechaHora   Marca de tiempo de la transaccion.
     */
    private AccionOperativa(TipoAccion tipoAccion, String descripcion, String fechaHora) {
        this.tipoAccion = tipoAccion;
        this.descripcion = descripcion;
        this.fechaHora = fechaHora;
    }

    /**
     * Crea un registro reversible para un cambio manual de estado de una unidad movil.
     *
     * @param unidad         Unidad cuyo estado fue modificado.
     * @param estadoAnterior Estado que tenia la unidad antes del cambio.
     * @param estadoNuevo    Nuevo estado asignado.
     * @param fechaHora      Marca temporal de la operacion.
     * @return Instancia de {@code AccionOperativa} lista para apilarse.
     */
    public static AccionOperativa crearCambioEstadoUnidad(UnidadMovil unidad, EstadoUnidad estadoAnterior,
                                                          EstadoUnidad estadoNuevo, String fechaHora) {
        String desc = "Unidad " + unidad.getUuid() + " paso de "
                + estadoAnterior.getDescripcion() + " a " + estadoNuevo.getDescripcion();
        AccionOperativa accion = new AccionOperativa(TipoAccion.CAMBIO_ESTADO_UNIDAD, desc, fechaHora);
        accion.unidadAfectada = unidad;
        accion.estadoUnidadAnterior = estadoAnterior;
        return accion;
    }

    /**
     * Crea un registro reversible para el cierre de una solicitud activa.
     *
     * @param solicitud Solicitud que fue marcada como solucionada.
     * @param unidad    Unidad movil liberada al cerrar el servicio.
     * @param tecnico   Tecnico liberado al cerrar el servicio.
     * @param maletin   Maletin enviado a la pila de auditoria.
     * @param fechaHora Marca temporal del cierre.
     * @return Instancia de {@code AccionOperativa} lista para apilarse.
     */
    public static AccionOperativa crearCierreSolicitud(Solicitud solicitud, UnidadMovil unidad,
                                                       Tecnico tecnico, Maletin maletin, String fechaHora) {
        String desc = "Cierre de solicitud " + solicitud.getCodigo()
                + " (Unidad: " + unidad.getUuid() + ", Tecnico: " + tecnico.getNombre() + ")";
        AccionOperativa accion = new AccionOperativa(TipoAccion.CIERRE_SOLICITUD, desc, fechaHora);
        accion.solicitudAfectada = solicitud;
        accion.unidadAfectada = unidad;
        accion.tecnicoAnterior = tecnico;
        accion.maletinAfectado = maletin;
        return accion;
    }

    /**
     * Crea un registro reversible para la reasignacion de tecnico en un rescate activo.
     *
     * @param solicitud       Solicitud en curso afectada.
     * @param tecnicoAnterior Tecnico que atendia originalmente el caso.
     * @param tecnicoNuevo    Nuevo tecnico vinculado al siniestro.
     * @param fechaHora       Marca temporal de la reasignacion.
     * @return Instancia de {@code AccionOperativa} lista para apilarse.
     */
    public static AccionOperativa crearReasignacionTecnico(Solicitud solicitud, Tecnico tecnicoAnterior,
                                                           Tecnico tecnicoNuevo, String fechaHora) {
        String desc = "Reasignacion en " + solicitud.getCodigo() + ": "
                + tecnicoAnterior.getNombre() + " -> " + tecnicoNuevo.getNombre();
        AccionOperativa accion = new AccionOperativa(TipoAccion.REASIGNACION_TECNICO, desc, fechaHora);
        accion.solicitudAfectada = solicitud;
        accion.tecnicoAnterior = tecnicoAnterior;
        accion.tecnicoNuevo = tecnicoNuevo;
        return accion;
    }

    /**
     * Obtiene el tipo de accion operativa.
     *
     * @return Tipo de accion.
     */
    public TipoAccion getTipoAccion() {
        return tipoAccion;
    }

    /**
     * Obtiene la descripcion legible de la transaccion.
     *
     * @return Descripcion de la accion.
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Obtiene la marca temporal en que se ejecuto la transaccion.
     *
     * @return Fecha y hora de ejecucion.
     */
    public String getFechaHora() {
        return fechaHora;
    }

    /**
     * Obtiene la unidad movil involucrada en la accion.
     *
     * @return Unidad afectada, o {@code null} si no aplica.
     */
    public UnidadMovil getUnidadAfectada() {
        return unidadAfectada;
    }

    /**
     * Obtiene el estado previo de la unidad antes de la modificacion.
     *
     * @return Estado anterior de la unidad.
     */
    public EstadoUnidad getEstadoUnidadAnterior() {
        return estadoUnidadAnterior;
    }

    /**
     * Obtiene la solicitud involucrada en la accion.
     *
     * @return Solicitud afectada, o {@code null} si no aplica.
     */
    public Solicitud getSolicitudAfectada() {
        return solicitudAfectada;
    }

    /**
     * Obtiene el tecnico previo involucrado en un cierre o reasignacion.
     *
     * @return Tecnico anterior.
     */
    public Tecnico getTecnicoAnterior() {
        return tecnicoAnterior;
    }

    /**
     * Obtiene el nuevo tecnico vinculado en una reasignacion.
     *
     * @return Tecnico nuevo.
     */
    public Tecnico getTecnicoNuevo() {
        return tecnicoNuevo;
    }

    /**
     * Obtiene el maletin involucrado en el cierre de una solicitud.
     *
     * @return Maletin afectado.
     */
    public Maletin getMaletinAfectado() {
        return maletinAfectado;
    }

    @Override
    public String toString() {
        return "[" + fechaHora + "] " + tipoAccion.getDescripcion() + ": " + descripcion;
    }
}