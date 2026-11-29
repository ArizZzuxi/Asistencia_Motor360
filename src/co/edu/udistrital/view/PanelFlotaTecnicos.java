package co.edu.udistrital.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

import co.edu.udistrital.model.enums.EstadoTecnico;
import co.edu.udistrital.model.enums.EstadoUnidad;
import co.edu.udistrital.model.enums.TipoUnidad;

/**
 * Panel para registrar unidades moviles y tecnicos, cambiar el estado de una
 * unidad y consultar/filtrar los recursos registrados.
 */
public class PanelFlotaTecnicos extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String TODOS = "Todos";

    private final JComboBox<TipoUnidad> cmbTipoUnidad = new JComboBox<>(TipoUnidad.values());
    private final JTextField txtZona = new JTextField(14);
    private final JButton btnRegistrarUnidad = new JButton("Registrar unidad");

    private final JComboBox<EstadoUnidad> cmbEstadoDestino = new JComboBox<>(
            new EstadoUnidad[] { EstadoUnidad.DISPONIBLE, EstadoUnidad.EN_MANTENIMIENTO });
    private final JButton btnCambiarEstado = new JButton("Aplicar a la unidad seleccionada");

    private final JTextField txtTecId = new JTextField(8);
    private final JTextField txtTecNombre = new JTextField(14);
    private final JTextField txtTecEspecialidad = new JTextField(14);
    private final JTextField txtTecSector = new JTextField(12);
    private final JButton btnRegistrarTecnico = new JButton("Registrar tecnico");

    private final JTextField txtBuscarUuid = new JTextField(16);
    private final JButton btnBuscar = new JButton("Buscar / filtrar");
    private final JComboBox<Object> cmbFiltroUnidad = new JComboBox<>();
    private final JComboBox<Object> cmbFiltroTecnico = new JComboBox<>();

    private final ModeloTabla modeloUnidades = new ModeloTabla(new String[] {
            "UUID", "Tipo", "Estado", "Nivel de disponibilidad", "Zona de operacion" });
    private final ModeloTabla modeloTecnicos = new ModeloTabla(new String[] {
            "Identificacion", "Nombre", "Especialidad", "Sector de patrullaje", "Estado" });
    private final JTable tablaUnidades = FabricaComponentes.crearTabla(modeloUnidades);
    private final JTable tablaTecnicos = FabricaComponentes.crearTabla(modeloTecnicos);

    /**
     * Construye el panel con formularios, filtros y tablas.
     */
    public PanelFlotaTecnicos() {
        setLayout(new BorderLayout());

        cmbFiltroUnidad.addItem(TODOS);
        for (EstadoUnidad e : EstadoUnidad.values()) {
            cmbFiltroUnidad.addItem(e);
        }
        cmbFiltroTecnico.addItem(TODOS);
        for (EstadoTecnico e : EstadoTecnico.values()) {
            cmbFiltroTecnico.addItem(e);
        }

        JPanel formularios = new JPanel();
        formularios.setLayout(new BoxLayout(formularios, BoxLayout.Y_AXIS));
        formularios.add(FabricaComponentes.fila("Unidades moviles",
                new JLabel("Tipo:"), cmbTipoUnidad,
                new JLabel("Zona:"), txtZona, btnRegistrarUnidad,
                new JLabel("   Nuevo estado:"), cmbEstadoDestino, btnCambiarEstado));
        formularios.add(FabricaComponentes.fila("Personal tecnico",
                new JLabel("ID:"), txtTecId,
                new JLabel("Nombre:"), txtTecNombre,
                new JLabel("Especialidad:"), txtTecEspecialidad,
                new JLabel("Sector:"), txtTecSector, btnRegistrarTecnico));
        formularios.add(FabricaComponentes.fila("Consulta y filtros",
                new JLabel("UUID (parcial):"), txtBuscarUuid,
                new JLabel("Estado unidad:"), cmbFiltroUnidad,
                new JLabel("Estado tecnico:"), cmbFiltroTecnico, btnBuscar));
        add(formularios, BorderLayout.NORTH);

        JPanel tablas = new JPanel(new GridLayout(2, 1, 0, 4));
        tablas.add(FabricaComponentes.conTitulo(tablaUnidades, "Inventario de unidades moviles"));
        tablas.add(FabricaComponentes.conTitulo(tablaTecnicos, "Directorio de tecnicos"));
        add(tablas, BorderLayout.CENTER);
    }

    /** @return Tipo de unidad elegido en el formulario. */
    public TipoUnidad getTipoUnidad() {
        return (TipoUnidad) cmbTipoUnidad.getSelectedItem();
    }

    /** @return Zona de operacion escrita en el formulario. */
    public String getZona() {
        return txtZona.getText();
    }

    /** @return Estado destino elegido para la unidad seleccionada. */
    public EstadoUnidad getEstadoDestino() {
        return (EstadoUnidad) cmbEstadoDestino.getSelectedItem();
    }

    /** @return UUID de la unidad seleccionada en la tabla, o {@code null}. */
    public String getUuidSeleccionado() {
        return FabricaComponentes.valorSeleccionado(tablaUnidades, 0);
    }

    /** @return Identificacion escrita para el tecnico. */
    public String getIdTecnico() {
        return txtTecId.getText();
    }

    /** @return Nombre escrito para el tecnico. */
    public String getNombreTecnico() {
        return txtTecNombre.getText();
    }

    /** @return Especialidad escrita para el tecnico. */
    public String getEspecialidadTecnico() {
        return txtTecEspecialidad.getText();
    }

    /** @return Sector de patrullaje escrito para el tecnico. */
    public String getSectorTecnico() {
        return txtTecSector.getText();
    }

    /** @return Texto de busqueda por UUID (puede estar vacio). */
    public String getTextoBusquedaUuid() {
        return txtBuscarUuid.getText().trim();
    }

    /** @return Estado de unidad usado como filtro, o {@code null} si es "Todos". */
    public EstadoUnidad getFiltroEstadoUnidad() {
        Object o = cmbFiltroUnidad.getSelectedItem();
        return (o instanceof EstadoUnidad) ? (EstadoUnidad) o : null;
    }

    /** @return Estado de tecnico usado como filtro, o {@code null} si es "Todos". */
    public EstadoTecnico getFiltroEstadoTecnico() {
        Object o = cmbFiltroTecnico.getSelectedItem();
        return (o instanceof EstadoTecnico) ? (EstadoTecnico) o : null;
    }

    /** Limpia el formulario de registro de unidad. */
    public void limpiarFormularioUnidad() {
        txtZona.setText("");
    }

    /** Limpia el formulario de registro de tecnico. */
    public void limpiarFormularioTecnico() {
        txtTecId.setText("");
        txtTecNombre.setText("");
        txtTecEspecialidad.setText("");
        txtTecSector.setText("");
    }

    /**
     * Actualiza la tabla de unidades.
     *
     * @param filas Filas con UUID, tipo, estado, nivel y zona.
     */
    public void actualizarUnidades(Object[][] filas) {
        modeloUnidades.setDatos(filas);
    }

    /**
     * Actualiza la tabla de tecnicos.
     *
     * @param filas Filas con identificacion, nombre, especialidad, sector y estado.
     */
    public void actualizarTecnicos(Object[][] filas) {
        modeloTecnicos.setDatos(filas);
    }

    /** @param l Escuchador del boton "Registrar unidad". */
    public void addRegistrarUnidadListener(ActionListener l) {
        btnRegistrarUnidad.addActionListener(l);
    }

    /** @param l Escuchador del boton de cambio de estado. */
    public void addCambiarEstadoListener(ActionListener l) {
        btnCambiarEstado.addActionListener(l);
    }

    /** @param l Escuchador del boton "Registrar tecnico". */
    public void addRegistrarTecnicoListener(ActionListener l) {
        btnRegistrarTecnico.addActionListener(l);
    }

    /**
     * Registra el escuchador de busqueda y filtros (boton, Enter y combos).
     *
     * @param l Escuchador a ejecutar al cambiar la consulta.
     */
    public void addFiltroListener(ActionListener l) {
        btnBuscar.addActionListener(l);
        txtBuscarUuid.addActionListener(l);
        cmbFiltroUnidad.addActionListener(l);
        cmbFiltroTecnico.addActionListener(l);
    }
}