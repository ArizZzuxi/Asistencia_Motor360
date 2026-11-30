package co.edu.udistrital.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Panel con los controles LIFO: estacion de auditoria de maletines y
 * acopio/despacho de repuestos de alta rotacion.
 */
public class PanelInsumosAuditoria extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JTextField txtObservacion = new JTextField(22);
    private final JButton btnAuditar = new JButton("Auditar ultimo maletin apilado");

    private final JTextField txtNombreRepuesto = new JTextField(14);
    private final JTextField txtCategoriaRepuesto = new JTextField(10);
    private final JTextField txtLoteRepuesto = new JTextField(8);
    private final JButton btnApilar = new JButton("Apilar repuesto");
    private final JButton btnDespacharRepuesto = new JButton("Despachar ultimo repuesto");

    private final ModeloTabla modeloPendientes = new ModeloTabla(new String[] {
            "Codigo", "Descripcion", "Estado", "Observacion" });
    private final ModeloTabla modeloAuditados = new ModeloTabla(new String[] {
            "Codigo", "Descripcion", "Estado", "Observacion" });
    private final ModeloTabla modeloRepuestos = new ModeloTabla(new String[] {
            "Codigo", "Nombre", "Categoria", "Lote" });

    /**
     * Construye el panel con la estacion de auditoria y la pila de repuestos.
     */
    public PanelInsumosAuditoria() {
        setLayout(new GridLayout(1, 2, 8, 0));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        JPanel auditoria = new JPanel(new BorderLayout());
        auditoria.setBorder(BorderFactory.createTitledBorder("Estacion de auditoria de maletines (LIFO)"));
        auditoria.add(FabricaComponentes.fila("Auditoria",
                new JLabel("Observacion:"), txtObservacion, btnAuditar), BorderLayout.NORTH);
        JPanel tablasAuditoria = new JPanel(new GridLayout(2, 1, 0, 4));
        tablasAuditoria.add(FabricaComponentes.conTitulo(
                FabricaComponentes.crearTabla(modeloPendientes), "Pila pendiente (cima arriba)"));
        tablasAuditoria.add(FabricaComponentes.conTitulo(
                FabricaComponentes.crearTabla(modeloAuditados), "Maletines auditados (listos para el siguiente despacho)"));
        auditoria.add(tablasAuditoria, BorderLayout.CENTER);

        JPanel repuestos = new JPanel(new BorderLayout());
        repuestos.setBorder(BorderFactory.createTitledBorder("Repuestos de alta rotacion (LIFO)"));
        JPanel controles = new JPanel(new GridLayout(2, 1));
        controles.add(FabricaComponentes.fila("Acopio",
                new JLabel("Nombre:"), txtNombreRepuesto,
                new JLabel("Categoria:"), txtCategoriaRepuesto,
                new JLabel("Lote:"), txtLoteRepuesto, btnApilar));
        controles.add(FabricaComponentes.fila("Despacho", btnDespacharRepuesto));
        repuestos.add(controles, BorderLayout.NORTH);
        repuestos.add(FabricaComponentes.conTitulo(
                FabricaComponentes.crearTabla(modeloRepuestos), "Pila de repuestos (cima arriba)"),
                BorderLayout.CENTER);

        add(auditoria);
        add(repuestos);
    }

    /** @return Observacion escrita por el encargado del almacen. */
    public String getObservacionAuditoria() {
        return txtObservacion.getText();
    }

    /** Limpia el campo de observacion de auditoria. */
    public void limpiarObservacion() {
        txtObservacion.setText("");
    }

    /** @return Nombre del repuesto escrito. */
    public String getNombreRepuesto() {
        return txtNombreRepuesto.getText();
    }

    /** @return Categoria del repuesto escrita. */
    public String getCategoriaRepuesto() {
        return txtCategoriaRepuesto.getText();
    }

    /** @return Lote del repuesto escrito (puede estar vacio). */
    public String getLoteRepuesto() {
        return txtLoteRepuesto.getText();
    }

    /** Limpia el formulario de acopio de repuestos. */
    public void limpiarFormularioRepuesto() {
        txtNombreRepuesto.setText("");
        txtCategoriaRepuesto.setText("");
        txtLoteRepuesto.setText("");
    }

    /** @param filas Maletines pendientes de auditoria (cima primero). */
    public void actualizarPendientes(Object[][] filas) {
        modeloPendientes.setDatos(filas);
    }

    /** @param filas Maletines ya auditados. */
    public void actualizarAuditados(Object[][] filas) {
        modeloAuditados.setDatos(filas);
    }

    /** @param filas Repuestos apilados (cima primero). */
    public void actualizarRepuestos(Object[][] filas) {
        modeloRepuestos.setDatos(filas);
    }

    /** @param l Escuchador del boton "Auditar". */
    public void addAuditarListener(ActionListener l) {
        btnAuditar.addActionListener(l);
    }

    /** @param l Escuchador del boton "Apilar repuesto". */
    public void addApilarRepuestoListener(ActionListener l) {
        btnApilar.addActionListener(l);
    }

    /** @param l Escuchador del boton "Despachar ultimo repuesto". */
    public void addDespacharRepuestoListener(ActionListener l) {
        btnDespacharRepuesto.addActionListener(l);
    }
}
