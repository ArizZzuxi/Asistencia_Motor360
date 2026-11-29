package co.edu.udistrital.view;

import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;

/**
 * Ventana principal del sistema. Aloja una pestana por modulo y expone
 * los paneles al controlador.
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final PanelFlotaTecnicos panelFlota = new PanelFlotaTecnicos();
    private final PanelSolicitudesDespacho panelSolicitudes = new PanelSolicitudesDespacho();
    private final PanelInsumosAuditoria panelInsumos = new PanelInsumosAuditoria();
    private final PanelControlReportes panelControl = new PanelControlReportes();

    /**
     * Construye la ventana con sus pestanas.
     */
    public VentanaPrincipal() {
        super("Asistencia Motor 360 - Centro de Control");
        JTabbedPane pestanias = new JTabbedPane();
        pestanias.addTab("Flota y Tecnicos", panelFlota);
        pestanias.addTab("Solicitudes y Despacho", panelSolicitudes);
        pestanias.addTab("Insumos y Auditoria", panelInsumos);
        pestanias.addTab("Control y Reportes", panelControl);
        add(pestanias);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 720);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
    }

    /** @return Panel de flota y tecnicos. */
    public PanelFlotaTecnicos getPanelFlota() {
        return panelFlota;
    }

    /** @return Panel de solicitudes y despacho. */
    public PanelSolicitudesDespacho getPanelSolicitudes() {
        return panelSolicitudes;
    }

    /** @return Panel de insumos y auditoria. */
    public PanelInsumosAuditoria getPanelInsumos() {
        return panelInsumos;
    }

    /** @return Panel de control y reportes. */
    public PanelControlReportes getPanelControl() {
        return panelControl;
    }

    /**
     * Muestra un mensaje informativo al usuario.
     *
     * @param mensaje Texto a mostrar.
     */
    public void mostrarInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Informacion", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Muestra un mensaje de operacion rechazada al usuario.
     *
     * @param mensaje Texto a mostrar.
     */
    public void mostrarAdvertencia(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Operacion rechazada", JOptionPane.WARNING_MESSAGE);
    }
}