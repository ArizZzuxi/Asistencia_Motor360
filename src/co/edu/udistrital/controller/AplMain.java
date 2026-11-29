package co.edu.udistrital.controller;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de la aplicacion Asistencia Motor 360.
 */
public class AplMain {

    /**
     * Inicia la interfaz grafica en el hilo de eventos de Swing.
     *
     * @param args Argumentos de linea de comandos (no se usan).
     */
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Se conserva el aspecto por defecto de Swing.
        }
        SwingUtilities.invokeLater(() -> new Controller().iniciar());
    }
}