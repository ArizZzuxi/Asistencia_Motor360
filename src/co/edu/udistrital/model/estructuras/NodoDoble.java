package co.edu.udistrital.model.estructuras;

/**
 * Representa un nodo generico con enlaces bidireccionales (anterior y siguiente).
 * Sirve como unidad estructural base para {@link ListaDoble}.
 *
 * @param <T> Tipo de dato almacenado en el nodo.
 */
public class NodoDoble<T> {

    private T dato;
    private NodoDoble<T> anterior;
    private NodoDoble<T> siguiente;

    /**
     * Crea un nuevo nodo doble con el dato especificado y ambos enlaces en {@code null}.
     *
     * @param dato Elemento que almacenara el nodo.
     */
    public NodoDoble(T dato) {
        this.dato = dato;
        this.anterior = null;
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
     * Actualiza el dato almacenado en el nodo.
     *
     * @param dato Nuevo dato a guardar.
     */
    public void setDato(T dato) {
        this.dato = dato;
    }

    /**
     * Obtiene la referencia al nodo anterior.
     *
     * @return Nodo anterior, o {@code null} si es el primero.
     */
    public NodoDoble<T> getAnterior() {
        return anterior;
    }

    /**
     * Establece la referencia al nodo anterior.
     *
     * @param anterior Nodo que precedera a este en la lista.
     */
    public void setAnterior(NodoDoble<T> anterior) {
        this.anterior = anterior;
    }

    /**
     * Obtiene la referencia al nodo siguiente.
     *
     * @return Nodo siguiente, o {@code null} si es el ultimo.
     */
    public NodoDoble<T> getSiguiente() {
        return siguiente;
    }

    /**
     * Establece la referencia al nodo siguiente.
     *
     * @param siguiente Nodo que seguira a este en la lista.
     */
    public void setSiguiente(NodoDoble<T> siguiente) {
        this.siguiente = siguiente;
    }
}