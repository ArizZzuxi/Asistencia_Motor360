package co.edu.udistrital.model;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import co.edu.udistrital.model.entidades.AccionOperativa;
import co.edu.udistrital.model.entidades.Cliente;
import co.edu.udistrital.model.entidades.Maletin;
import co.edu.udistrital.model.entidades.Repuesto;
import co.edu.udistrital.model.entidades.Solicitud;
import co.edu.udistrital.model.entidades.Tecnico;
import co.edu.udistrital.model.entidades.UnidadMovil;
import co.edu.udistrital.model.enums.EstadoSolicitud;
import co.edu.udistrital.model.enums.EstadoTecnico;
import co.edu.udistrital.model.enums.EstadoUnidad;
import co.edu.udistrital.model.enums.TipoAccion;
import co.edu.udistrital.model.enums.TipoCliente;
import co.edu.udistrital.model.enums.TipoIncidente;
import co.edu.udistrital.model.enums.TipoUnidad;
import co.edu.udistrital.model.estructuras.Cola;
import co.edu.udistrital.model.estructuras.ColaPrioridad;
import co.edu.udistrital.model.estructuras.ListaDoble;
import co.edu.udistrital.model.estructuras.ListaSimple;
import co.edu.udistrital.model.estructuras.Pila;

/**
 * Fachada central del modelo de negocio de Asistencia Motor 360.
 * Coordina todas las estructuras de datos construidas manualmente (listas, colas y pilas),
 * aplica las 11 reglas de negocio, gestiona la auditoria de insumos LIFO y controla
 * el historial de reversion paso a paso (Deshacer / Undo).
 */
public class SistemaAsistencia {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Estructuras de datos propias (cero uso de Java Collections Framework)
    private final ListaDoble<UnidadMovil> unidades;
    private final ListaDoble<Tecnico> tecnicos;
    private final Cola<Solicitud> colaOrdinaria;
    private final ColaPrioridad<Solicitud> colaPrioritaria;
    private final ListaSimple<Solicitud> rescatesActivos;
    private final ListaSimple<Solicitud> incidenciasSolucionadas;
    private final Pila<Maletin> pilaAuditoriaMaletines;
    private final ListaSimple<Maletin> maletinesAuditados;
    private final Pila<Repuesto> pilaRepuestos;
    private final Pila<AccionOperativa> pilaAcciones;

    private final ExportadorCSV exportadorCSV;
    private int consecutivoSolicitud;
    private int consecutivoMaletin;
    private int consecutivoRepuesto;

    /**
     * Inicializa el sistema de asistencia con todas sus estructuras vacias.
     */
    public SistemaAsistencia() {
        this.unidades = new ListaDoble<>();
        this.tecnicos = new ListaDoble<>();
        this.colaOrdinaria = new Cola<>();
        this.colaPrioritaria = new ColaPrioridad<>();
        this.rescatesActivos = new ListaSimple<>();
        this.incidenciasSolucionadas = new ListaSimple<>();
        this.pilaAuditoriaMaletines = new Pila<>();
        this.maletinesAuditados = new ListaSimple<>();
        this.pilaRepuestos = new Pila<>();
        this.pilaAcciones = new Pila<>();
        this.exportadorCSV = new ExportadorCSV();
        this.consecutivoSolicitud = 1;
        this.consecutivoMaletin = 1;
        this.consecutivoRepuesto = 1;
    }

    /**
     * Obtiene la marca de tiempo actual formateada.
     *
     * @return Fecha y hora actual en formato {@code yyyy-MM-dd HH:mm:ss}.
     */
    private String ahora() {
        return LocalDateTime.now().format(FORMATO_FECHA);
    }

    // =========================================================================
    // MODULO A: GESTION DE FLOTA Y PERSONAL TECNICO
    // =========================================================================

    /**
     * Registra una nueva unidad movil generando automaticamente un UUID unico
     * (Reglas de negocio 1 y 2).
     *
     * @param tipo          Categoria de la unidad movil.
     * @param zonaOperacion Zona geografica asignada.
     * @return Unidad movil registrada.
     */
    public UnidadMovil registrarUnidadMovil(TipoUnidad tipo, String zonaOperacion) {
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar una categoria para la unidad movil.");
        }
        if (zonaOperacion == null || zonaOperacion.trim().isEmpty()) {
            throw new IllegalArgumentException("La zona de operacion de la unidad es obligatoria.");
        }

        String uuid = GeneradorUUID.generar();
        UnidadMovil unidad = new UnidadMovil(uuid, tipo, zonaOperacion.trim());
        unidades.agregarAlFinal(unidad);
        return unidad;
    }

    /**
     * Busca una unidad movil en la lista doble por su UUID.
     * Complejidad temporal: {@code O(n)}.
     *
     * @param uuid Identificador unico de la unidad.
     * @return Unidad encontrada, o {@code null} si no existe.
     */
    public UnidadMovil buscarUnidadPorUuid(String uuid) {
        if (uuid == null) {
            return null;
        }
        Object[] arreglo = unidades.toArreglo();
        for (int i = 0; i < arreglo.length; i++) {
            UnidadMovil u = (UnidadMovil) arreglo[i];
            if (u.getUuid().equals(uuid)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Cambia manualmente el estado operativo de una unidad entre {@code DISPONIBLE}
     * y {@code EN_MANTENIMIENTO} y apila la transaccion en el historial de reversion.
     * Impide alterar manualmente una unidad que actualmente atiende un siniestro activo.
     *
     * @param uuid        UUID de la unidad a modificar.
     * @param nuevoEstado Estado destino ({@code DISPONIBLE} o {@code EN_MANTENIMIENTO}).
     */
    public void cambiarEstadoUnidad(String uuid, EstadoUnidad nuevoEstado) {
        UnidadMovil unidad = buscarUnidadPorUuid(uuid);
        if (unidad == null) {
            throw new IllegalArgumentException("No existe ninguna unidad con el UUID indicado.");
        }
        if (nuevoEstado == null || nuevoEstado == EstadoUnidad.ASIGNADA) {
            throw new IllegalArgumentException(
                    "El estado 'Asignada' solo puede establecerse despachando una solicitud.");
        }
        if (unidad.getEstado() == EstadoUnidad.ASIGNADA) {
            throw new IllegalStateException(
                    "No se puede cambiar manualmente el estado de una unidad en servicio activo.");
        }
        if (unidad.getEstado() == nuevoEstado) {
            throw new IllegalStateException(
                    "La unidad ya se encuentra en estado " + nuevoEstado.getDescripcion() + ".");
        }

        EstadoUnidad estadoAnterior = unidad.getEstado();
        unidad.setEstado(nuevoEstado);

        AccionOperativa accion = AccionOperativa.crearCambioEstadoUnidad(
                unidad, estadoAnterior, nuevoEstado, ahora());
        pilaAcciones.apilar(accion);
    }

    /**
     * Registra un nuevo tecnico validando que su identificacion no este duplicada
     * (Regla de negocio 3).
     *
     * @param identificacion   Documento o codigo unico del tecnico.
     * @param nombre           Nombre completo del tecnico.
     * @param especialidad     Area tecnica de especializacion.
     * @param sectorPatrullaje Sector de cobertura asignado.
     * @return Tecnico registrado.
     */
    public Tecnico registrarTecnico(String identificacion, String nombre,
                                    String especialidad, String sectorPatrullaje) {
        if (identificacion == null || identificacion.trim().isEmpty()) {
            throw new IllegalArgumentException("La identificacion del tecnico es obligatoria.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del tecnico es obligatorio.");
        }
        if (especialidad == null || especialidad.trim().isEmpty()) {
            throw new IllegalArgumentException("El area de especialidad es obligatoria.");
        }
        if (sectorPatrullaje == null || sectorPatrullaje.trim().isEmpty()) {
            throw new IllegalArgumentException("El sector de patrullaje es obligatorio.");
        }
        if (buscarTecnicoPorId(identificacion.trim()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un tecnico registrado con la identificacion " + identificacion.trim() + ".");
        }

        Tecnico tecnico = new Tecnico(
                identificacion.trim(), nombre.trim(), especialidad.trim(), sectorPatrullaje.trim());
        tecnicos.agregarAlFinal(tecnico);
        return tecnico;
    }

    /**
     * Busca un tecnico en la lista doble por su identificacion.
     * Complejidad temporal: {@code O(n)}.
     *
     * @param identificacion Codigo o documento del tecnico.
     * @return Tecnico encontrado, o {@code null} si no existe.
     */
    public Tecnico buscarTecnicoPorId(String identificacion) {
        if (identificacion == null) {
            return null;
        }
        Object[] arreglo = tecnicos.toArreglo();
        for (int i = 0; i < arreglo.length; i++) {
            Tecnico t = (Tecnico) arreglo[i];
            if (t.getIdentificacion().equals(identificacion)) {
                return t;
            }
        }
        return null;
    }

    // =========================================================================
    // MODULO B: SOLICITUDES, DESPACHO Y CIERRE DE INCIDENCIAS
    // =========================================================================

    /**
     * Registra una nueva solicitud vinculada obligatoriamente a un cliente (Regla 7)
     * y la enruta a la cola prioritaria o a la cola ordinaria FIFO segun su puntaje
     * de criticidad (Reglas 10 y 11).
     *
     * @param cliente         Datos del cliente solicitante.
     * @param tipoIncidente   Tipo de incidente vial reportado.
     * @param ubicacion       Direccion o punto de referencia.
     * @param nivelPeligro    Escala de riesgo de 1 a 5.
     * @param afectacionVial  Escala de congestion o bloqueo vial de 1 a 5.
     * @param severidadEvento Escala de gravedad de la averia de 1 a 5.
     * @return Solicitud creada y encolada.
     */
    public Solicitud registrarSolicitud(Cliente cliente, TipoIncidente tipoIncidente, String ubicacion,
                                        int nivelPeligro, int afectacionVial, int severidadEvento) {
        if (cliente == null || cliente.getIdentificacion().trim().isEmpty()
                || cliente.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Toda solicitud debe estar vinculada obligatoriamente a los datos de un cliente.");
        }
        if (tipoIncidente == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de incidente.");
        }
        if (ubicacion == null || ubicacion.trim().isEmpty()) {
            throw new IllegalArgumentException("La ubicacion del incidente es obligatoria.");
        }
        if (nivelPeligro < 1 || nivelPeligro > 5
                || afectacionVial < 1 || afectacionVial > 5
                || severidadEvento < 1 || severidadEvento > 5) {
            throw new IllegalArgumentException("Los criterios de criticidad deben estar entre 1 y 5.");
        }

        String codigo = String.format("SOL-%04d", consecutivoSolicitud++);
        Solicitud solicitud = new Solicitud(
                codigo, cliente, tipoIncidente, ubicacion.trim(),
                nivelPeligro, afectacionVial, severidadEvento, ahora());

        if (solicitud.isPrioritaria()) {
            colaPrioritaria.encolar(solicitud, solicitud.getPuntajePrioridad());
        } else {
            colaOrdinaria.encolar(solicitud);
        }
        return solicitud;
    }

    /**
     * Despacha la siguiente solicitud pendiente dando prelacion a la cola prioritaria
     * sobre la ordinaria. Valida estrictamente las reglas de negocio 4, 5 y 6 antes de
     * extraer la solicitud de su cola para no perderla si algun recurso es invalido.
     *
     * @param uuidUnidad UUID de la unidad seleccionada para el despacho.
     * @param idTecnico  Identificacion del tecnico seleccionado para el despacho.
     * @return Solicitud despachada y movida a rescates activos.
     */
    public Solicitud despacharSiguienteSolicitud(String uuidUnidad, String idTecnico) {
        if (colaPrioritaria.estaVacia() && colaOrdinaria.estaVacia()) {
            throw new IllegalStateException("No existen solicitudes pendientes en ninguna cola.");
        }

        UnidadMovil unidad = buscarUnidadPorUuid(uuidUnidad);
        if (unidad == null) {
            throw new IllegalArgumentException("Debe seleccionar una unidad movil valida.");
        }
        // Regla de negocio 6: Bloqueo por mantenimiento
        if (unidad.estaEnMantenimiento()) {
            throw new IllegalStateException(
                    "Regla de negocio 6: La unidad " + unidad.getUuid()
                    + " se encuentra EN MANTENIMIENTO y no puede ser asignada.");
        }
        // Regla de negocio 4: Exclusion entre disponible y asignada
        if (!unidad.estaDisponible()) {
            throw new IllegalStateException(
                    "Regla de negocio 4: La unidad " + unidad.getUuid()
                    + " ya se encuentra asignada a otro servicio.");
        }

        Tecnico tecnico = buscarTecnicoPorId(idTecnico);
        if (tecnico == null) {
            throw new IllegalArgumentException("Debe seleccionar un tecnico valido.");
        }
        // Regla de negocio 5: Un tecnico no puede atender mas de un servicio activo
        if (!tecnico.estaLibre()) {
            throw new IllegalStateException(
                    "Regla de negocio 5: El tecnico " + tecnico.getNombre()
                    + " ya tiene un servicio activo a su cargo.");
        }

        // Extraer de cola prioritaria primero; si esta vacia, extraer de cola ordinaria FIFO
        Solicitud solicitud = !colaPrioritaria.estaVacia()
                ? colaPrioritaria.desencolar()
                : colaOrdinaria.desencolar();

        // Asignar recursos y generar/vincular maletin de respuesta rapida
        unidad.setEstado(EstadoUnidad.ASIGNADA);
        tecnico.setEstado(EstadoTecnico.EN_ATENCION);
        // Politica: se reutiliza primero un maletin ya auditado (reincorporado a operacion);
        // solo si no hay ninguno listo se pone en servicio un maletin nuevo.
        Maletin maletin;
        if (!maletinesAuditados.estaVacia()) {
            maletin = maletinesAuditados.obtener(0);
            maletinesAuditados.eliminar(maletin);
            maletin.setAuditado(false);
        } else {
            maletin = new Maletin(
                    String.format("MAL-%03d", consecutivoMaletin++),
                    "Kit de respuesta rapida");
        }

        solicitud.setUnidadAsignada(unidad);
        solicitud.setTecnicoAsignado(tecnico);
        solicitud.setMaletinAsignado(maletin);
        solicitud.setEstado(EstadoSolicitud.EN_ATENCION);

        rescatesActivos.agregarAlFinal(solicitud);
        return solicitud;
    }

    /**
     * Reasigna el tecnico responsable de un rescate activo y registra la operacion
     * en la pila de reversion (Deshacer) para corregir vinculaciones equivocadas.
     *
     * @param codigoSolicitud Codigo de la solicitud en curso.
     * @param idNuevoTecnico  Identificacion del nuevo tecnico (debe estar libre).
     */
    public void reasignarTecnico(String codigoSolicitud, String idNuevoTecnico) {
        Solicitud solicitud = buscarRescateActivoPorCodigo(codigoSolicitud);
        if (solicitud == null) {
            throw new IllegalArgumentException("No se encontro el rescate activo " + codigoSolicitud + ".");
        }

        Tecnico nuevoTecnico = buscarTecnicoPorId(idNuevoTecnico);
        if (nuevoTecnico == null) {
            throw new IllegalArgumentException("El tecnico seleccionado no existe.");
        }
        if (!nuevoTecnico.estaLibre()) {
            throw new IllegalStateException(
                    "Regla de negocio 5: El tecnico " + nuevoTecnico.getNombre()
                    + " ya se encuentra atendiendo otro siniestro.");
        }

        Tecnico tecnicoAnterior = solicitud.getTecnicoAsignado();
        tecnicoAnterior.setEstado(EstadoTecnico.LIBRE);
        nuevoTecnico.setEstado(EstadoTecnico.EN_ATENCION);
        solicitud.setTecnicoAsignado(nuevoTecnico);

        AccionOperativa accion = AccionOperativa.crearReasignacionTecnico(
                solicitud, tecnicoAnterior, nuevoTecnico, ahora());
        pilaAcciones.apilar(accion);
    }

    /**
     * Marca una solicitud activa como solucionada (Reglas 8 y 9), libera la unidad
     * y el tecnico, envia el maletin usado a la pila LIFO de auditoria, mueve el ticket
     * al historial de cierre y registra la accion en la pila de reversion (Undo).
     *
     * @param codigoSolicitud Codigo de la solicitud activa a cerrar.
     * @return Solicitud finalizada.
     */
    public Solicitud finalizarSolicitud(String codigoSolicitud) {
        Solicitud solicitud = buscarRescateActivoPorCodigo(codigoSolicitud);
        if (solicitud == null) {
            throw new IllegalArgumentException("No se encontro un rescate activo con codigo " + codigoSolicitud + ".");
        }
        // Regla de negocio 8: Requisito de recursos asignados previamente
        if (!solicitud.tieneRecursosAsignados()) {
            throw new IllegalStateException(
                    "Regla de negocio 8: No se puede finalizar una solicitud sin recursos asignados.");
        }

        UnidadMovil unidad = solicitud.getUnidadAsignada();
        Tecnico tecnico = solicitud.getTecnicoAsignado();
        Maletin maletin = solicitud.getMaletinAsignado();

        // Regla de negocio 9: Retirar del flujo activo y trasladar al historial de solucionadas
        rescatesActivos.eliminar(solicitud);
        solicitud.setEstado(EstadoSolicitud.SOLUCIONADA);
        solicitud.setFechaCierre(ahora());
        incidenciasSolucionadas.agregarAlFinal(solicitud);

        // Liberar recursos operativos
        unidad.setEstado(EstadoUnidad.DISPONIBLE);
        tecnico.setEstado(EstadoTecnico.LIBRE);

        // Apilar el maletin en la estacion de auditoria (politica LIFO)
        if (maletin != null) {
            maletin.setAuditado(false);
            maletin.setUltimaObservacion("Retornado tras cierre de " + solicitud.getCodigo());
            pilaAuditoriaMaletines.apilar(maletin);
        }

        // Registrar cierre en la pila de Undo
        AccionOperativa accion = AccionOperativa.crearCierreSolicitud(
                solicitud, unidad, tecnico, maletin, ahora());
        pilaAcciones.apilar(accion);

        return solicitud;
    }

    /**
     * Busca una solicitud dentro de la lista simple de rescates activos por su codigo.
     * Complejidad temporal: {@code O(n)}.
     *
     * @param codigo Codigo unico de la solicitud.
     * @return Solicitud encontrada, o {@code null} si no esta activa.
     */
    public Solicitud buscarRescateActivoPorCodigo(String codigo) {
        if (codigo == null) {
            return null;
        }
        Object[] arreglo = rescatesActivos.toArreglo();
        for (int i = 0; i < arreglo.length; i++) {
            Solicitud s = (Solicitud) arreglo[i];
            if (s.getCodigo().equals(codigo)) {
                return s;
            }
        }
        return null;
    }

    // =========================================================================
    // MODULO C: INVENTARIO DE INSUMOS Y AUDITORIA (LIFO)
    // =========================================================================

    /**
     * Extrae de la pila de auditoria el ultimo maletin apilado (LIFO), registra la
     * observacion de revision/reposicion y lo traslada a la lista de maletines auditados, que quedan listos para reincorporarse a operacion en el siguiente despacho.
     * Complejidad temporal: {@code O(1)}.
     *
     * @param observacion Nota de auditoria del encargado de almacen.
     * @return Maletin auditado.
     */
    public Maletin auditarUltimoMaletin(String observacion) {
        if (pilaAuditoriaMaletines.estaVacia()) {
            throw new IllegalStateException("No hay maletines pendientes en la estacion de auditoria.");
        }
        Maletin maletin = pilaAuditoriaMaletines.desapilar();
        maletin.setAuditado(true);
        String obs = (observacion == null || observacion.trim().isEmpty())
                ? "Contenido verificado y piezas repuestas correctamente"
                : observacion.trim();
        maletin.setUltimaObservacion(obs);
        maletinesAuditados.agregarAlFinal(maletin);
        return maletin;
    }

    /**
     * Apila un nuevo repuesto de alta rotacion en el acopio temporal (LIFO).
     * Complejidad temporal: {@code O(1)}.
     *
     * @param nombre    Nombre del repuesto.
     * @param categoria Categoria tecnica.
     * @param lote      Identificador del lote.
     * @return Repuesto apilado.
     */
    public Repuesto apilarRepuesto(String nombre, String categoria, String lote) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del repuesto es obligatorio.");
        }
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoria del repuesto es obligatoria.");
        }
        String loteFinal = (lote == null || lote.trim().isEmpty()) ? "LOTE-STD" : lote.trim();
        String codigo = String.format("REP-%03d", consecutivoRepuesto++);
        Repuesto repuesto = new Repuesto(codigo, nombre.trim(), categoria.trim(), loteFinal);
        pilaRepuestos.apilar(repuesto);
        return repuesto;
    }

    /**
     * Despacha la ultima pieza acomodada en la pila de repuestos de alta rotacion (LIFO).
     * Complejidad temporal: {@code O(1)}.
     *
     * @return Repuesto despachado desde la cima de la pila.
     */
    public Repuesto despacharUltimoRepuesto() {
        if (pilaRepuestos.estaVacia()) {
            throw new IllegalStateException("No hay repuestos de alta rotacion apilados para despachar.");
        }
        return pilaRepuestos.desapilar();
    }

    // =========================================================================
    // MODULO D: CONTROL OPERATIVO Y REVERSION PASO A PASO (UNDO)
    // =========================================================================

    /**
     * Deshace la ultima transaccion operativa registrada en la pila de acciones (LIFO),
     * restaurando la consistencia de los datos sin comprometer el resto del historial.
     *
     * @return Descripcion detallada de la reversion efectuada.
     */
    public String deshacerUltimaAccion() {
        if (pilaAcciones.estaVacia()) {
            throw new IllegalStateException("No hay acciones recientes disponibles para deshacer.");
        }

        AccionOperativa accion = pilaAcciones.verCima();
        TipoAccion tipo = accion.getTipoAccion();

        if (tipo == TipoAccion.CAMBIO_ESTADO_UNIDAD) {
            UnidadMovil unidad = accion.getUnidadAfectada();
            if (unidad.getEstado() == EstadoUnidad.ASIGNADA) {
                throw new IllegalStateException(
                        "No se puede deshacer: la unidad " + unidad.getUuid()
                        + " ya fue asignada posteriormente a un servicio activo.");
            }
            pilaAcciones.desapilar();
            unidad.setEstado(accion.getEstadoUnidadAnterior());
            return "Revertido cambio de estado: unidad " + unidad.getUuid()
                    + " restaurada a " + unidad.getEstado().getDescripcion() + ".";
        }

        if (tipo == TipoAccion.REASIGNACION_TECNICO) {
            Solicitud solicitud = accion.getSolicitudAfectada();
            Tecnico anterior = accion.getTecnicoAnterior();
            Tecnico nuevo = accion.getTecnicoNuevo();

            if (solicitud.getEstado() != EstadoSolicitud.EN_ATENCION) {
                throw new IllegalStateException(
                        "No se puede revertir la reasignacion porque la solicitud "
                        + solicitud.getCodigo() + " ya no se encuentra activa.");
            }
            if (!anterior.estaLibre()) {
                throw new IllegalStateException(
                        "No se puede revertir: el tecnico original " + anterior.getNombre()
                        + " actualmente atiende otro siniestro.");
            }

            pilaAcciones.desapilar();
            nuevo.setEstado(EstadoTecnico.LIBRE);
            anterior.setEstado(EstadoTecnico.EN_ATENCION);
            solicitud.setTecnicoAsignado(anterior);
            return "Revertida reasignacion en " + solicitud.getCodigo()
                    + ": tecnico restaurado a " + anterior.getNombre() + ".";
        }

        if (tipo == TipoAccion.CIERRE_SOLICITUD) {
            Solicitud solicitud = accion.getSolicitudAfectada();
            UnidadMovil unidad = accion.getUnidadAfectada();
            Tecnico tecnico = accion.getTecnicoAnterior();
            Maletin maletin = accion.getMaletinAfectado();

            if (!unidad.estaDisponible()) {
                throw new IllegalStateException(
                        "No se puede reabrir " + solicitud.getCodigo() + ": la unidad "
                        + unidad.getUuid() + " ya no esta disponible.");
            }
            if (!tecnico.estaLibre()) {
                throw new IllegalStateException(
                        "No se puede reabrir " + solicitud.getCodigo() + ": el tecnico "
                        + tecnico.getNombre() + " ya fue asignado a otro servicio.");
            }

            // Si el maletin ya salio de la pila (auditado o reutilizado), el cierre no se puede deshacer
            if (maletin != null && !retirarMaletinDePilaAuditoria(maletin)) {
                throw new IllegalStateException(
                        "No se puede reabrir " + solicitud.getCodigo() + ": su maletin ya fue auditado.");
            }

            pilaAcciones.desapilar();

            // Retirar del historial de solucionadas y devolver a rescates activos
            incidenciasSolucionadas.eliminar(solicitud);
            solicitud.setEstado(EstadoSolicitud.EN_ATENCION);
            solicitud.setFechaCierre("");
            unidad.setEstado(EstadoUnidad.ASIGNADA);
            tecnico.setEstado(EstadoTecnico.EN_ATENCION);
            rescatesActivos.agregarAlFinal(solicitud);

            return "Revertido cierre prematuro: la solicitud " + solicitud.getCodigo()
                    + " vuelve a estar activa con su unidad y tecnico originales.";
        }

        pilaAcciones.desapilar();
        return "Accion revertida.";
    }

    /**
     * Retira un maletin especifico de la pila de auditoria utilizando una pila auxiliar
     * para preservar el orden LIFO de los demas maletines sin usar colecciones de Java.
     * Complejidad temporal: {@code O(n)}.
     *
     * @param objetivo Maletin que regresa al servicio activo tras un Undo.
     * @return {@code true} si el maletin estaba en la pila y fue retirado.
     */
    private boolean retirarMaletinDePilaAuditoria(Maletin objetivo) {
        Pila<Maletin> auxiliar = new Pila<>();
        boolean encontrado = false;
        while (!pilaAuditoriaMaletines.estaVacia()) {
            Maletin actual = pilaAuditoriaMaletines.desapilar();
            if (actual.equals(objetivo)) {
                encontrado = true;
                break;
            }
            auxiliar.apilar(actual);
        }
        while (!auxiliar.estaVacia()) {
            pilaAuditoriaMaletines.apilar(auxiliar.desapilar());
        }
        return encontrado;
    }

    // =========================================================================
    // MODULO E: REPORTE CSV Y DATOS DE PRUEBA
    // =========================================================================

    /**
     * Exporta a un archivo plano CSV todas las incidencias solucionadas durante la jornada.
     *
     * @param archivo Archivo destino.
     * @return Cantidad de incidencias exportadas.
     * @throws IOException Si ocurre un fallo de entrada/salida.
     */
    public int exportarReporteCierreCSV(File archivo) throws IOException {
        if (incidenciasSolucionadas.estaVacia()) {
            throw new IllegalStateException(
                    "No hay incidencias solucionadas en la jornada para exportar.");
        }
        return exportadorCSV.exportar(incidenciasSolucionadas, archivo);
    }

    /**
     * Precarga un conjunto realista de unidades, tecnicos, solicitudes y repuestos
     * para facilitar las pruebas funcionales y la sustentacion del proyecto.
     */
    public void cargarDatosIniciales() {
        UnidadMovil u1 = registrarUnidadMovil(TipoUnidad.GRUA, "Autopista Norte");
        registrarUnidadMovil(TipoUnidad.MOTOCICLETA_RAPIDA, "Chapinero / Centro");
        UnidadMovil u3 = registrarUnidadMovil(TipoUnidad.VEHICULO_UTILITARIO, "Avenida Boyaca");
        registrarUnidadMovil(TipoUnidad.COCHE_LIGERO, "Usaquen");

        // Dejar una unidad en taller para evidenciar el bloqueo de la Regla 6
        u3.setEstado(EstadoUnidad.EN_MANTENIMIENTO);

        Tecnico t1 = registrarTecnico("TEC-101", "Carlos Mendez", "Mecanica Pesada y Remolque", "Autopista Norte");
        registrarTecnico("TEC-102", "Laura Ramirez", "Electricidad y Bateria", "Centro");
        registrarTecnico("TEC-103", "Andres Torres", "Cerrajeria y Llantas", "Occidente");

        // Repuestos iniciales apilados (LIFO)
        apilarRepuesto("Bateria 12V 750CCA", "Electrico", "LOTE-A1");
        apilarRepuesto("Kit Despinche Rapido", "Llantas", "LOTE-B2");
        apilarRepuesto("Fusible Maestro 40A", "Electrico", "LOTE-C3");

        // Solicitudes de ejemplo: 2 ordinarias (FIFO) y 2 criticas (ColaPrioridad)
        registrarSolicitud(
                new Cliente("10102030", "Pedro Gomez", "3105551100", TipoCliente.PARTICULAR),
                TipoIncidente.RECARGA_BATERIA, "Parqueadero Residencial Cedritos", 1, 1, 1);

        registrarSolicitud(
                new Cliente("90080070", "TransCapital S.A.", "3204449988", TipoCliente.FLOTA_TRANSPORTE),
                TipoIncidente.REMOLQUE_GRUA, "Autopista Norte Calle 170 - Carril Central", 4, 5, 5);

        registrarSolicitud(
                new Cliente("80011122", "Ambulancia Cruz Roja #14", "3009110001", TipoCliente.EMERGENCIA),
                TipoIncidente.AVERIA_MECANICA, "Avenida El Dorado Cra 68", 5, 5, 5);

        registrarSolicitud(
                new Cliente("52334455", "Maria Fernanda Diaz", "3157772233", TipoCliente.ASEGURADORA),
                TipoIncidente.PINCHAZO, "Calle 85 - Bahias de parqueo", 1, 2, 2);

        // Despachar un rescate inicial para que el monitor activo muestre operacion en vivo
        despacharSiguienteSolicitud(u1.getUuid(), t1.getIdentificacion());
    }

    // =========================================================================
    // CONSULTAS PARA LA VISTA (A TRAVES DEL CONTROLADOR)
    // =========================================================================

    /**
     * Obtiene la lista doble de unidades moviles registradas.
     *
     * @return Inventario de unidades moviles.
     */
    public ListaDoble<UnidadMovil> getUnidades() {
        return unidades;
    }

    /**
     * Obtiene la lista doble de tecnicos registrados.
     *
     * @return Directorio de tecnicos.
     */
    public ListaDoble<Tecnico> getTecnicos() {
        return tecnicos;
    }

    /**
     * Obtiene la cola FIFO de solicitudes ordinarias pendientes.
     *
     * @return Cola ordinaria.
     */
    public Cola<Solicitud> getColaOrdinaria() {
        return colaOrdinaria;
    }

    /**
     * Obtiene la cola de prioridad de solicitudes criticas pendientes.
     *
     * @return Cola prioritaria.
     */
    public ColaPrioridad<Solicitud> getColaPrioritaria() {
        return colaPrioritaria;
    }

    /**
     * Obtiene la lista simple de rescates actualmente en curso.
     *
     * @return Rescates activos.
     */
    public ListaSimple<Solicitud> getRescatesActivos() {
        return rescatesActivos;
    }

    /**
     * Obtiene la lista simple de incidencias solucionadas en la jornada.
     *
     * @return Historial de incidencias solucionadas.
     */
    public ListaSimple<Solicitud> getIncidenciasSolucionadas() {
        return incidenciasSolucionadas;
    }

    /**
     * Obtiene la pila LIFO de maletines pendientes de auditoria.
     *
     * @return Pila de auditoria de maletines.
     */
    public Pila<Maletin> getPilaAuditoriaMaletines() {
        return pilaAuditoriaMaletines;
    }

    /**
     * Obtiene la lista simple de maletines que ya completaron auditoria.
     *
     * @return Maletines auditados.
     */
    public ListaSimple<Maletin> getMaletinesAuditados() {
        return maletinesAuditados;
    }

    /**
     * Obtiene la pila LIFO de repuestos de alta rotacion en almacen.
     *
     * @return Pila de repuestos.
     */
    public Pila<Repuesto> getPilaRepuestos() {
        return pilaRepuestos;
    }

    /**
     * Obtiene la pila LIFO de acciones operativas reversibles (Undo).
     *
     * @return Pila de historial de transacciones.
     */
    public Pila<AccionOperativa> getPilaAcciones() {
        return pilaAcciones;
    }
}