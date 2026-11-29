package co.edu.udistrital.view;

import javax.swing.table.AbstractTableModel;

/**
 * Modelo de tabla de solo lectura basado unicamente en arreglos nativos,
 * sin usar el framework de Collections de Java.
 */
public class ModeloTabla extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final String[] columnas;
    private Object[][] datos = new Object[0][0];

    /**
     * Crea el modelo con los encabezados indicados.
     *
     * @param columnas Nombres de las columnas de la tabla.
     */
    public ModeloTabla(String[] columnas) {
        this.columnas = columnas;
    }

    /**
     * Reemplaza todas las filas de la tabla y la refresca.
     *
     * @param datos Matriz de filas y columnas a mostrar.
     */
    public void setDatos(Object[][] datos) {
        this.datos = (datos == null) ? new Object[0][0] : datos;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return datos.length;
    }

    @Override
    public int getColumnCount() {
        return columnas.length;
    }

    @Override
    public String getColumnName(int columna) {
        return columnas[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        return datos[fila][columna];
    }
}