package co.edu.udistrital.view;

import java.awt.Component;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

/**
 * Utilidades estaticas para construir componentes Swing repetidos en los paneles.
 */
public final class FabricaComponentes {

    private FabricaComponentes() {
    }

    /**
     * Crea una tabla de seleccion simple asociada al modelo indicado.
     *
     * @param modelo Modelo de datos de la tabla.
     * @return Tabla configurada.
     */
    public static JTable crearTabla(ModeloTabla modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFillsViewportHeight(true);
        tabla.setRowHeight(22);
        return tabla;
    }

    /**
     * Envuelve un componente en un scroll con borde titulado.
     *
     * @param componente Componente a desplazar (normalmente una tabla).
     * @param titulo     Titulo del borde.
     * @return Panel con scroll.
     */
    public static JScrollPane conTitulo(JComponent componente, String titulo) {
        JScrollPane scroll = new JScrollPane(componente);
        scroll.setBorder(BorderFactory.createTitledBorder(titulo));
        return scroll;
    }

    /**
     * Crea una fila de componentes alineados a la izquierda con borde titulado.
     *
     * @param titulo       Titulo del borde.
     * @param componentes  Componentes que se agregan en orden.
     * @return Panel con los componentes.
     */
    public static JPanel fila(String titulo, Component... componentes) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        for (Component c : componentes) {
            panel.add(c);
        }
        return panel;
    }

    /**
     * Obtiene el valor de una columna de la fila seleccionada de una tabla.
     *
     * @param tabla   Tabla consultada.
     * @param columna Indice de la columna.
     * @return Valor como texto, o {@code null} si no hay fila seleccionada.
     */
    public static String valorSeleccionado(JTable tabla, int columna) {
        int fila = tabla.getSelectedRow();
        return (fila < 0) ? null : String.valueOf(tabla.getValueAt(fila, columna));
    }
}