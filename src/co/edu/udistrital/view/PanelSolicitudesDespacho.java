package co.edu.udistrital.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import co.edu.udistrital.model.enums.TipoCliente;
import co.edu.udistrital.model.enums.TipoIncidente;

/**
 * Panel para registrar clientes y solicitudes, ver las colas ordinaria y
 * prioritaria, despachar recursos y gestionar los rescates activos.
 */
public class PanelSolicitudesDespacho extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JTextField txtCliId = new JTextField(9);
    private final JTextField txtCliNombre = new JTextField(14);
    private final JTextField txtCliTel = new JTextField(10);
    private final JComboBox<TipoCliente> cmbTipoCliente = new JComboBox<>(TipoCliente.values());

    private final JComboBox<TipoIncidente> cmbTipoIncidente = new JComboBox<>(TipoIncidente.values());
    private final JTextField txtUbicacion = new JTextField(20);
    private final JSpinner spPeligro = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
    private final JSpinner spAfectacion = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
    private final JSpinner spSeveridad = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
    private final JButton btnRegistrarSolicitud = new JButton("Registrar solicitud");

    private final JComboBox<Object> cmbUnidades = new JComboBox<>();
    private final JComboBox<Object> cmbTecnicos = new JComboBox<>();
    private final JButton btnDespachar = new JButton("Despachar siguiente solicitud");

    private final JComboBox<Object> cmbTecnicosReasignar = new JComboBox<>();
    private final JButton btnReasignar = new JButton("Reasignar tecnico");
    private final JButton btnFinalizar = new JButton("Finalizar servicio");

    private final ModeloTabla modeloPrioritaria = new ModeloTabla(new String[] {
            "Codigo", "Puntaje", "Incidente", "Cliente", "Ubicacion" });
    private final ModeloTabla modeloOrdinaria = new ModeloTabla(new String[] {
            "Codigo", "Incidente", "Cliente", "Ubicacion", "Registro" });
    private final ModeloTabla modeloRescates = new ModeloTabla(new String[] {
            "Codigo", "Incidente", "Cliente", "Unidad", "Tecnico", "Maletin", "Estado" });
    private final JTable tablaPrioritaria = FabricaComponentes.crearTabla(modeloPrioritaria);
    private final JTable tablaOrdinaria = FabricaComponentes.crearTabla(modeloOrdinaria);
    private final JTable tablaRescates = FabricaComponentes.crearTabla(modeloRescates);

    /**
     * Construye el panel con formularios, colas, despacho y rescates activos.
     */
    public PanelSolicitudesDespacho() {
        setLayout(new BorderLayout());

        Dimension ancho = new Dimension(330, cmbUnidades.getPreferredSize().height);
        cmbUnidades.setPreferredSize(ancho);
        cmbTecnicos.setPreferredSize(ancho);
        cmbTecnicosReasignar.setPreferredSize(ancho);

        JPanel formularios = new JPanel();
        formularios.setLayout(new BoxLayout(formularios, BoxLayout.Y_AXIS));
        formularios.add(FabricaComponentes.fila("Datos del cliente (obligatorios)",
                new JLabel("ID:"), txtCliId,
                new JLabel("Nombre:"), txtCliNombre,
                new JLabel("Telefono:"), txtCliTel,
                new JLabel("Tipo:"), cmbTipoCliente));
        formularios.add(FabricaComponentes.fila("Solicitud de asistencia (criterios de 1 a 5)",
                new JLabel("Incidente:"), cmbTipoIncidente,
                new JLabel("Ubicacion:"), txtUbicacion,
                new JLabel("Peligro:"), spPeligro,
                new JLabel("Afectacion vial:"), spAfectacion,
                new JLabel("Severidad:"), spSeveridad, btnRegistrarSolicitud));
        add(formularios, BorderLayout.NORTH);

        JPanel colas = new JPanel(new GridLayout(1, 2, 4, 0));
        colas.add(FabricaComponentes.conTitulo(tablaPrioritaria, "Cola prioritaria (por puntaje)"));
        colas.add(FabricaComponentes.conTitulo(tablaOrdinaria, "Cola ordinaria (FIFO)"));

        JPanel arriba = new JPanel(new BorderLayout());
        arriba.add(colas, BorderLayout.CENTER);
        arriba.add(FabricaComponentes.fila("Despacho (la cola prioritaria tiene prelacion)",
                new JLabel("Unidad disponible:"), cmbUnidades,
                new JLabel("Tecnico libre:"), cmbTecnicos, btnDespachar), BorderLayout.SOUTH);

        JPanel abajo = new JPanel(new BorderLayout());
        abajo.add(FabricaComponentes.conTitulo(tablaRescates, "Rescates activos"), BorderLayout.CENTER);
        abajo.add(FabricaComponentes.fila("Sobre el rescate seleccionado",
                new JLabel("Nuevo tecnico:"), cmbTecnicosReasignar, btnReasignar, btnFinalizar),
                BorderLayout.SOUTH);

        JSplitPane division = new JSplitPane(JSplitPane.VERTICAL_SPLIT, arriba, abajo);
        division.setResizeWeight(0.5);
        add(division, BorderLayout.CENTER);
    }

    /** @return Identificacion del cliente escrita en el formulario. */
    public String getIdCliente() {
        return txtCliId.getText();
    }

    /** @return Nombre del cliente escrito en el formulario. */
    public String getNombreCliente() {
        return txtCliNombre.getText();
    }

    /** @return Telefono del cliente escrito en el formulario. */
    public String getTelefonoCliente() {
        return txtCliTel.getText();
    }

    /** @return Tipo de cliente elegido. */
    public TipoCliente getTipoCliente() {
        return (TipoCliente) cmbTipoCliente.getSelectedItem();
    }

    /** @return Tipo de incidente elegido. */
    public TipoIncidente getTipoIncidente() {
        return (TipoIncidente) cmbTipoIncidente.getSelectedItem();
    }

    /** @return Ubicacion del incidente escrita en el formulario. */
    public String getUbicacion() {
        return txtUbicacion.getText();
    }

    /** @return Nivel de peligro (1 a 5). */
    public int getPeligro() {
        return (Integer) spPeligro.getValue();
    }

    /** @return Afectacion vial (1 a 5). */
    public int getAfectacionVial() {
        return (Integer) spAfectacion.getValue();
    }

    /** @return Severidad de la averia (1 a 5). */
    public int getSeveridad() {
        return (Integer) spSeveridad.getValue();
    }

    /** @return Unidad elegida para el despacho, o {@code null}. */
    public Object getUnidadSeleccionada() {
        return cmbUnidades.getSelectedItem();
    }

    /** @return Tecnico elegido para el despacho, o {@code null}. */
    public Object getTecnicoSeleccionado() {
        return cmbTecnicos.getSelectedItem();
    }

    /** @return Tecnico elegido para la reasignacion, o {@code null}. */
    public Object getTecnicoReasignar() {
        return cmbTecnicosReasignar.getSelectedItem();
    }

    /** @return Codigo del rescate activo seleccionado, o {@code null}. */
    public String getCodigoRescateSeleccionado() {
        return FabricaComponentes.valorSeleccionado(tablaRescates, 0);
    }

    /** Limpia los formularios de cliente y solicitud. */
    public void limpiarFormulario() {
        txtCliId.setText("");
        txtCliNombre.setText("");
        txtCliTel.setText("");
        txtUbicacion.setText("");
        spPeligro.setValue(1);
        spAfectacion.setValue(1);
        spSeveridad.setValue(1);
    }

    /** @param filas Filas de la cola prioritaria. */
    public void actualizarColaPrioritaria(Object[][] filas) {
        modeloPrioritaria.setDatos(filas);
    }

    /** @param filas Filas de la cola ordinaria. */
    public void actualizarColaOrdinaria(Object[][] filas) {
        modeloOrdinaria.setDatos(filas);
    }

    /** @param filas Filas de los rescates activos. */
    public void actualizarRescates(Object[][] filas) {
        modeloRescates.setDatos(filas);
    }

    /**
     * Recarga la lista de unidades disponibles para despacho.
     *
     * @param unidades Unidades disponibles (se muestran con su toString).
     */
    public void actualizarUnidadesDisponibles(Object[] unidades) {
        cmbUnidades.removeAllItems();
        for (Object u : unidades) {
            cmbUnidades.addItem(u);
        }
    }

    /**
     * Recarga las listas de tecnicos libres (despacho y reasignacion).
     *
     * @param tecnicos Tecnicos libres (se muestran con su toString).
     */
    public void actualizarTecnicosLibres(Object[] tecnicos) {
        cmbTecnicos.removeAllItems();
        cmbTecnicosReasignar.removeAllItems();
        for (Object t : tecnicos) {
            cmbTecnicos.addItem(t);
            cmbTecnicosReasignar.addItem(t);
        }
    }

    /** @param l Escuchador del boton "Registrar solicitud". */
    public void addRegistrarSolicitudListener(ActionListener l) {
        btnRegistrarSolicitud.addActionListener(l);
    }

    /** @param l Escuchador del boton "Despachar". */
    public void addDespacharListener(ActionListener l) {
        btnDespachar.addActionListener(l);
    }

    /** @param l Escuchador del boton "Reasignar tecnico". */
    public void addReasignarListener(ActionListener l) {
        btnReasignar.addActionListener(l);
    }

    /** @param l Escuchador del boton "Finalizar servicio". */
    public void addFinalizarListener(ActionListener l) {
        btnFinalizar.addActionListener(l);
    }
}