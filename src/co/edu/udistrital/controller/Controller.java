package co.edu.udistrital.controller;

import java.io.File;
import java.io.IOException;

import co.edu.udistrital.model.SistemaAsistencia;
import co.edu.udistrital.model.entidades.AccionOperativa;
import co.edu.udistrital.model.entidades.Cliente;
import co.edu.udistrital.model.entidades.Maletin;
import co.edu.udistrital.model.entidades.Repuesto;
import co.edu.udistrital.model.entidades.Solicitud;
import co.edu.udistrital.model.entidades.Tecnico;
import co.edu.udistrital.model.entidades.UnidadMovil;
import co.edu.udistrital.model.enums.EstadoTecnico;
import co.edu.udistrital.model.enums.EstadoUnidad;
import co.edu.udistrital.view.PanelControlReportes;
import co.edu.udistrital.view.PanelFlotaTecnicos;
import co.edu.udistrital.view.PanelInsumosAuditoria;
import co.edu.udistrital.view.PanelSolicitudesDespacho;
import co.edu.udistrital.view.VentanaPrincipal;

/**
 * Controlador MVC: conecta los eventos de la vista con el modelo y convierte
 * las estructuras propias a arreglos nativos para las tablas Swing.
 */
public class Controller {

    /** Si es {@code true}, precarga datos de prueba al iniciar (util para la sustentacion). */
    private static final boolean CARGAR_DATOS_DE_PRUEBA = true;

    private final SistemaAsistencia modelo;
    private final VentanaPrincipal vista;

    /**
     * Crea el modelo y la vista, conecta los eventos y carga las tablas iniciales.
     */
    public Controller() {
        modelo = new SistemaAsistencia();
        if (CARGAR_DATOS_DE_PRUEBA) {
            modelo.cargarDatosIniciales();
        }
        vista = new VentanaPrincipal();
        conectarFlota();
        conectarSolicitudes();
        conectarInsumos();
        conectarControl();
        refrescarTodo();
    }

    /**
     * Muestra la ventana principal.
     */
    public void iniciar() {
        vista.setVisible(true);
    }

    // ------------------------------------------------------------------
    // Ejecucion segura de operaciones
    // ------------------------------------------------------------------

    /**
     * Ejecuta una operacion del modelo mostrando como advertencia cualquier
     * regla de negocio violada, y refresca todas las vistas al terminar.
     *
     * @param operacion Accion a ejecutar.
     */
    private void ejecutar(Runnable operacion) {
        try {
            operacion.run();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            vista.mostrarAdvertencia(ex.getMessage());
        }
        refrescarTodo();
    }

    // ------------------------------------------------------------------
    // Conexion de eventos
    // ------------------------------------------------------------------

    /** Conecta los eventos del panel de flota y tecnicos. */
    private void conectarFlota() {
        PanelFlotaTecnicos p = vista.getPanelFlota();

        p.addRegistrarUnidadListener(e -> ejecutar(() -> {
            UnidadMovil u = modelo.registrarUnidadMovil(p.getTipoUnidad(), p.getZona());
            p.limpiarFormularioUnidad();
            vista.mostrarInfo("Unidad registrada con UUID:\n" + u.getUuid());
        }));

        p.addCambiarEstadoListener(e -> ejecutar(() -> {
            String uuid = p.getUuidSeleccionado();
            if (uuid == null) {
                throw new IllegalArgumentException("Seleccione una unidad en la tabla.");
            }
            modelo.cambiarEstadoUnidad(uuid, p.getEstadoDestino());
        }));

        p.addRegistrarTecnicoListener(e -> ejecutar(() -> {
            modelo.registrarTecnico(p.getIdTecnico(), p.getNombreTecnico(),
                    p.getEspecialidadTecnico(), p.getSectorTecnico());
            p.limpiarFormularioTecnico();
        }));

        p.addFiltroListener(e -> refrescarFlota());
    }

    /** Conecta los eventos del panel de solicitudes y despacho. */
    private void conectarSolicitudes() {
        PanelSolicitudesDespacho p = vista.getPanelSolicitudes();

        p.addRegistrarSolicitudListener(e -> ejecutar(() -> {
            Cliente cliente = new Cliente(p.getIdCliente().trim(), p.getNombreCliente().trim(),
                    p.getTelefonoCliente().trim(), p.getTipoCliente());
            Solicitud s = modelo.registrarSolicitud(cliente, p.getTipoIncidente(), p.getUbicacion(),
                    p.getPeligro(), p.getAfectacionVial(), p.getSeveridad());
            p.limpiarFormulario();
            vista.mostrarInfo(s.getCodigo() + " registrada en la cola "
                    + (s.isPrioritaria() ? "PRIORITARIA" : "ordinaria")
                    + " (puntaje " + s.getPuntajePrioridad() + ").");
        }));

        p.addDespacharListener(e -> ejecutar(() -> {
            Object unidad = p.getUnidadSeleccionada();
            Object tecnico = p.getTecnicoSeleccionado();
            if (unidad == null || tecnico == null) {
                throw new IllegalArgumentException("Seleccione una unidad disponible y un tecnico libre.");
            }
            Solicitud s = modelo.despacharSiguienteSolicitud(
                    ((UnidadMovil) unidad).getUuid(), ((Tecnico) tecnico).getIdentificacion());
            vista.mostrarInfo("Despachada " + s.getCodigo() + " con el maletin "
                    + s.getMaletinAsignado().getCodigo() + ".");
        }));

        p.addReasignarListener(e -> ejecutar(() -> {
            String codigo = p.getCodigoRescateSeleccionado();
            Object nuevo = p.getTecnicoReasignar();
            if (codigo == null || nuevo == null) {
                throw new IllegalArgumentException(
                        "Seleccione un rescate activo y un tecnico libre para reasignar.");
            }
            modelo.reasignarTecnico(codigo, ((Tecnico) nuevo).getIdentificacion());
        }));

        p.addFinalizarListener(e -> ejecutar(() -> {
            String codigo = p.getCodigoRescateSeleccionado();
            if (codigo == null) {
                throw new IllegalArgumentException("Seleccione un rescate activo para finalizar.");
            }
            modelo.finalizarSolicitud(codigo);
        }));
    }

    /** Conecta los eventos del panel de insumos y auditoria. */
    private void conectarInsumos() {
        PanelInsumosAuditoria p = vista.getPanelInsumos();

        p.addAuditarListener(e -> ejecutar(() -> {
            Maletin m = modelo.auditarUltimoMaletin(p.getObservacionAuditoria());
            p.limpiarObservacion();
            vista.mostrarInfo("Maletin " + m.getCodigo() + " auditado.");
        }));

        p.addApilarRepuestoListener(e -> ejecutar(() -> {
            modelo.apilarRepuesto(p.getNombreRepuesto(), p.getCategoriaRepuesto(), p.getLoteRepuesto());
            p.limpiarFormularioRepuesto();
        }));

        p.addDespacharRepuestoListener(e -> ejecutar(() -> {
            Repuesto r = modelo.despacharUltimoRepuesto();
            vista.mostrarInfo("Repuesto despachado: " + r.getCodigo() + " - " + r.getNombre());
        }));
    }

    /** Conecta los eventos del panel de control y reportes. */
    private void conectarControl() {
        PanelControlReportes p = vista.getPanelControl();

        p.addDeshacerListener(e -> ejecutar(() -> p.setMensaje(modelo.deshacerUltimaAccion())));

        p.addExportarListener(e -> ejecutar(() -> {
            File archivo = p.solicitarArchivoCSV();
            if (archivo == null) {
                return;
            }
            try {
                int total = modelo.exportarReporteCierreCSV(archivo);
                vista.mostrarInfo("Se exportaron " + total + " incidencias a:\n"
                        + archivo.getAbsolutePath());
            } catch (IOException ex) {
                vista.mostrarAdvertencia("No se pudo escribir el archivo: " + ex.getMessage());
            }
        }));
    }

    // ------------------------------------------------------------------
    // Refresco de la vista
    // ------------------------------------------------------------------

    /** Actualiza todas las tablas y listas de la interfaz. */
    private void refrescarTodo() {
        refrescarFlota();
        refrescarSolicitudes();
        refrescarInsumos();
        refrescarControl();
    }

    /** Actualiza las tablas de unidades y tecnicos aplicando busqueda y filtros. */
    private void refrescarFlota() {
        PanelFlotaTecnicos p = vista.getPanelFlota();
        p.actualizarUnidades(filasUnidades(p.getTextoBusquedaUuid(), p.getFiltroEstadoUnidad()));
        p.actualizarTecnicos(filasTecnicos(p.getFiltroEstadoTecnico()));
    }

    /** Actualiza colas, rescates activos y listas de recursos para el despacho. */
    private void refrescarSolicitudes() {
        PanelSolicitudesDespacho p = vista.getPanelSolicitudes();

        Object[] prioritarias = modelo.getColaPrioritaria().toArreglo();
        Object[][] filasP = new Object[prioritarias.length][];
        for (int i = 0; i < prioritarias.length; i++) {
            Solicitud s = (Solicitud) prioritarias[i];
            filasP[i] = new Object[] { s.getCodigo(), s.getPuntajePrioridad(),
                    s.getTipoIncidente().getDescripcion(), s.getCliente().getNombre(), s.getUbicacion() };
        }
        p.actualizarColaPrioritaria(filasP);

        Object[] ordinarias = modelo.getColaOrdinaria().toArreglo();
        Object[][] filasO = new Object[ordinarias.length][];
        for (int i = 0; i < ordinarias.length; i++) {
            Solicitud s = (Solicitud) ordinarias[i];
            filasO[i] = new Object[] { s.getCodigo(), s.getTipoIncidente().getDescripcion(),
                    s.getCliente().getNombre(), s.getUbicacion(), s.getFechaRegistro() };
        }
        p.actualizarColaOrdinaria(filasO);

        Object[] activos = modelo.getRescatesActivos().toArreglo();
        Object[][] filasR = new Object[activos.length][];
        for (int i = 0; i < activos.length; i++) {
            Solicitud s = (Solicitud) activos[i];
            filasR[i] = new Object[] { s.getCodigo(), s.getTipoIncidente().getDescripcion(),
                    s.getCliente().getNombre(), s.getUnidadAsignada().getUuid(),
                    s.getTecnicoAsignado().getNombre(), s.getMaletinAsignado().getCodigo(),
                    s.getEstado().getDescripcion() };
        }
        p.actualizarRescates(filasR);

        Object[] unidades = modelo.getUnidades().toArreglo();
        Object[] disponibles = new Object[unidades.length];
        int nu = 0;
        for (int i = 0; i < unidades.length; i++) {
            if (((UnidadMovil) unidades[i]).estaDisponible()) {
                disponibles[nu++] = unidades[i];
            }
        }
        p.actualizarUnidadesDisponibles(recortar(disponibles, nu));

        Object[] tecnicos = modelo.getTecnicos().toArreglo();
        Object[] libres = new Object[tecnicos.length];
        int nt = 0;
        for (int i = 0; i < tecnicos.length; i++) {
            if (((Tecnico) tecnicos[i]).estaLibre()) {
                libres[nt++] = tecnicos[i];
            }
        }
        p.actualizarTecnicosLibres(recortar(libres, nt));
    }

    /** Actualiza la pila de auditoria, los maletines auditados y la pila de repuestos. */
    private void refrescarInsumos() {
        PanelInsumosAuditoria p = vista.getPanelInsumos();

        p.actualizarPendientes(filasMaletines(modelo.getPilaAuditoriaMaletines().toArreglo(), "Pendiente"));
        p.actualizarAuditados(filasMaletines(modelo.getMaletinesAuditados().toArreglo(), "Auditado"));

        Object[] repuestos = modelo.getPilaRepuestos().toArreglo();
        Object[][] filas = new Object[repuestos.length][];
        for (int i = 0; i < repuestos.length; i++) {
            Repuesto r = (Repuesto) repuestos[i];
            filas[i] = new Object[] { r.getCodigo(), r.getNombre(), r.getCategoria(), r.getLote() };
        }
        p.actualizarRepuestos(filas);
    }

    /** Actualiza el resumen global, el historial de acciones y las incidencias solucionadas. */
    private void refrescarControl() {
        PanelControlReportes p = vista.getPanelControl();

        Object[] unidades = modelo.getUnidades().toArreglo();
        int disponibles = 0;
        int asignadas = 0;
        int mantenimiento = 0;
        for (int i = 0; i < unidades.length; i++) {
            EstadoUnidad estado = ((UnidadMovil) unidades[i]).getEstado();
            if (estado == EstadoUnidad.DISPONIBLE) {
                disponibles++;
            } else if (estado == EstadoUnidad.ASIGNADA) {
                asignadas++;
            } else {
                mantenimiento++;
            }
        }
        Object[] tecnicos = modelo.getTecnicos().toArreglo();
        int libres = 0;
        for (int i = 0; i < tecnicos.length; i++) {
            if (((Tecnico) tecnicos[i]).getEstado() == EstadoTecnico.LIBRE) {
                libres++;
            }
        }

        p.actualizarResumen(new Object[][] {
            { "Unidades registradas", unidades.length },
            { "  Disponibles (listas para despacho)", disponibles },
            { "  Asignadas / operando", asignadas },
            { "  En mantenimiento / taller", mantenimiento },
            { "Tecnicos registrados", tecnicos.length },
            { "  Libres", libres },
            { "  En atencion de siniestro", tecnicos.length - libres },
            { "Solicitudes ordinarias en cola", modelo.getColaOrdinaria().getTamanio() },
            { "Solicitudes prioritarias en cola", modelo.getColaPrioritaria().getTamanio() },
            { "Rescates activos", modelo.getRescatesActivos().getTamanio() },
            { "Incidencias solucionadas", modelo.getIncidenciasSolucionadas().getTamanio() },
            { "Maletines pendientes de auditoria", modelo.getPilaAuditoriaMaletines().getTamanio() },
            { "Maletines auditados", modelo.getMaletinesAuditados().getTamanio() },
            { "Repuestos apilados", modelo.getPilaRepuestos().getTamanio() }
        });

        Object[] acciones = modelo.getPilaAcciones().toArreglo();
        Object[][] filasA = new Object[acciones.length][];
        for (int i = 0; i < acciones.length; i++) {
            AccionOperativa a = (AccionOperativa) acciones[i];
            filasA[i] = new Object[] { a.getFechaHora(), a.getTipoAccion().getDescripcion(), a.getDescripcion() };
        }
        p.actualizarAcciones(filasA);

        Object[] solucionadas = modelo.getIncidenciasSolucionadas().toArreglo();
        Object[][] filasS = new Object[solucionadas.length][];
        for (int i = 0; i < solucionadas.length; i++) {
            Solicitud s = (Solicitud) solucionadas[i];
            filasS[i] = new Object[] { s.getCodigo(), s.getTipoIncidente().getDescripcion(),
                    s.getCliente().getNombre(), s.getTecnicoAsignado().getNombre(), s.getFechaCierre() };
        }
        p.actualizarSolucionadas(filasS);
    }

    // ------------------------------------------------------------------
    // Conversion de estructuras propias a arreglos nativos
    // ------------------------------------------------------------------

    /**
     * Construye las filas de unidades que cumplen la busqueda por UUID y el filtro de estado.
     *
     * @param textoUuid Texto (parcial) del UUID, vacio si no se busca.
     * @param filtro    Estado requerido, o {@code null} para todos.
     * @return Matriz de filas para la tabla.
     */
    private Object[][] filasUnidades(String textoUuid, EstadoUnidad filtro) {
        Object[] todas = modelo.getUnidades().toArreglo();
        Object[][] temporal = new Object[todas.length][];
        int n = 0;
        String buscado = textoUuid.toLowerCase();
        for (int i = 0; i < todas.length; i++) {
            UnidadMovil u = (UnidadMovil) todas[i];
            boolean coincideUuid = buscado.isEmpty() || u.getUuid().toLowerCase().contains(buscado);
            boolean coincideEstado = (filtro == null) || u.getEstado() == filtro;
            if (coincideUuid && coincideEstado) {
                temporal[n++] = new Object[] { u.getUuid(), u.getTipo().getDescripcion(),
                        u.getEstado().getDescripcion(), u.getNivelDisponibilidad(), u.getZonaOperacion() };
            }
        }
        Object[][] filas = new Object[n][];
        System.arraycopy(temporal, 0, filas, 0, n);
        return filas;
    }

    /**
     * Construye las filas de tecnicos que cumplen el filtro de estado.
     *
     * @param filtro Estado requerido, o {@code null} para todos.
     * @return Matriz de filas para la tabla.
     */
    private Object[][] filasTecnicos(EstadoTecnico filtro) {
        Object[] todos = modelo.getTecnicos().toArreglo();
        Object[][] temporal = new Object[todos.length][];
        int n = 0;
        for (int i = 0; i < todos.length; i++) {
            Tecnico t = (Tecnico) todos[i];
            if (filtro == null || t.getEstado() == filtro) {
                temporal[n++] = new Object[] { t.getIdentificacion(), t.getNombre(), t.getEspecialidad(),
                        t.getSectorPatrullaje(), t.getEstado().getDescripcion() };
            }
        }
        Object[][] filas = new Object[n][];
        System.arraycopy(temporal, 0, filas, 0, n);
        return filas;
    }

    /**
     * Convierte un arreglo de maletines en filas para la tabla.
     *
     * @param maletines Arreglo de objetos {@link Maletin}.
     * @param estado    Texto de estado a mostrar.
     * @return Matriz de filas para la tabla.
     */
    private Object[][] filasMaletines(Object[] maletines, String estado) {
        Object[][] filas = new Object[maletines.length][];
        for (int i = 0; i < maletines.length; i++) {
            Maletin m = (Maletin) maletines[i];
            filas[i] = new Object[] { m.getCodigo(), m.getDescripcion(), estado, m.getUltimaObservacion() };
        }
        return filas;
    }

    /**
     * Copia los primeros {@code n} elementos de un arreglo en uno nuevo del tamano exacto.
     *
     * @param origen Arreglo con espacio sobrante.
     * @param n      Cantidad de elementos validos.
     * @return Arreglo recortado.
     */
    private Object[] recortar(Object[] origen, int n) {
        Object[] resultado = new Object[n];
        System.arraycopy(origen, 0, resultado, 0, n);
        return resultado;
    }
}