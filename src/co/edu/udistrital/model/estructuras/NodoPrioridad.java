package co.edu.udistrital.model.estructuras;

/**
 * Representa un nodo generico que asocia un dato con un puntaje numerico de prioridad.
 * Sirve como unidad estructural base para {@link ColaPrioridad}.
 *
 * @param <T> Tipo de dato almacenado en el nodo.
 */
public class NodoPrioridad<T> {

    private T dato;
    private int prioridad;
    private NodoPrioridad<T> siguiente;

    /**
     * Crea un nuevo nodo con dato y nivel de prioridad asignado.
     *
     * @param dato      Elemento a almacenar.
     * @param prioridad Valor entero de criticidad (a mayor valor, mayor prioridad).
     */
    public NodoPrioridad(T dato, int prioridad) {
        this.dato = dato;
        this.prioridad = prioridad;
        this.siguiente = null;
    }

    /**
     * Obtiene el dato almacenado en el nodo.
     *
     * @return Dato contenido en el nodo.
     */
    public T getDato() {
        return dato;
    }

    /**
     * Obtiene el nivel de prioridad del nodo.
     *
     * @return Valor entero de prioridad.
     */
    public int getPrioridad() {
        return prioridad;
    }

    /**
     * Obtiene la referencia al nodo siguiente.
     *
     * @return Nodo siguiente, o {@code null} si es el ultimo.
     */
    public NodoPrioridad<T> getSiguiente() {
        return siguiente;
    }

    /**
     * Establece la referencia al nodo siguiente.
     *
     * @param siguiente Nodo que seguira a este en la cola de prioridad.
     */
    public void setSiguiente(NodoPrioridad<T> siguiente) {
        this.siguiente = siguiente;
    }
}