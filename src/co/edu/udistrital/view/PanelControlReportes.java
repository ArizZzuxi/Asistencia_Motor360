package co.edu.udistrital.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.io.File;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Panel de panoramica operativa: resumen global, historial reciente de
 * acciones, incidencias solucionadas, deshacer y exportacion del CSV.
 */
public class PanelControlReportes extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JButton btnDeshacer = new JButton("Deshacer ultima accion");
    private final JButton btnExportar = new JButton("Exportar cierre de jornada (CSV)");
    private final JLabel lblMensaje = new JLabel(" ");

    private final ModeloTabla modeloResumen = new ModeloTabla(new String[] { "Indicador", "Valor" });
    private final ModeloTabla modeloAcciones = new ModeloTabla(new String[] {
            "Fecha y hora", "Accion", "Detalle" });
    private final ModeloTabla modeloSolucionadas = new ModeloTabla(new String[] {
            "Codigo", "Incidente", "Cliente", "Tecnico", "Cierre" });

    /**
     * Construye el panel con botones y tres tablas de consulta.
     */
    public PanelControlReportes() {
        setLayout(new BorderLayout());

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(FabricaComponentes.fila("Acciones", btnDeshacer, btnExportar), BorderLayout.NORTH);
        norte.add(lblMensaje, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        JPanel tablas = new JPanel(new GridLayout(1, 3, 6, 0));
        tablas.add(FabricaComponentes.conTitulo(
                FabricaComponentes.crearTabla(modeloResumen), "Panoramica operativa"));
        tablas.add(FabricaComponentes.conTitulo(
                FabricaComponentes.crearTabla(modeloAcciones), "Historial reciente (la mas reciente primero)"));
        tablas.add(FabricaComponentes.conTitulo(
                FabricaComponentes.crearTabla(modeloSolucionadas), "Incidencias solucionadas del dia"));
        add(tablas, BorderLayout.CENTER);
    }

    /** @param filas Filas indicador/valor del resumen global. */
    public void actualizarResumen(Object[][] filas) {
        modeloResumen.setDatos(filas);
    }

    /** @param filas Acciones recientes (la pila de Undo, cima primero). */
    public void actualizarAcciones(Object[][] filas) {
        modeloAcciones.setDatos(filas);
    }

    /** @param filas Incidencias solucionadas del dia. */
    public void actualizarSolucionadas(Object[][] filas) {
        modeloSolucionadas.setDatos(filas);
    }

    /**
     * Muestra un mensaje de estado (por ejemplo, el resultado de un Deshacer).
     *
     * @param mensaje Texto a mostrar.
     */
    public void setMensaje(String mensaje) {
        lblMensaje.setText(" " + mensaje);
    }

    /**
     * Abre el selector de archivos para elegir el destino del CSV.
     *
     * @return Archivo elegido (con extension .csv), o {@code null} si se cancela.
     */
    public File solicitarArchivoCSV() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar reporte de cierre de jornada");
        selector.setFileFilter(new FileNameExtensionFilter("Archivo CSV (*.csv)", "csv"));
        selector.setSelectedFile(new File("cierre_jornada.csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".csv")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".csv");
        }
        return archivo;
    }

    /** @param l Escuchador del boton "Deshacer". */
    public void addDeshacerListener(ActionListener l) {
        btnDeshacer.addActionListener(l);
    }

    /** @param l Escuchador del boton "Exportar CSV". */
    public void addExportarListener(ActionListener l) {
        btnExportar.addActionListener(l);
    }
}