package co.edu.udistrital.model.estructuras;

/**
 * Representa un nodo generico con un unico enlace hacia el elemento siguiente.
 * Sirve como unidad estructural base para {@link ListaSimple}, {@link Cola} y {@link Pila}.
 *
 * @param <T> Tipo de dato almacenado en el nodo.
 */
public class NodoSimple<T> {

    private T dato;
    private NodoSimple<T> siguiente;

    /**
     * Crea un nuevo nodo con el dato especificado y referencia siguiente en {@code null}.
     *
     * @param dato Elemento que almacenara el nodo.
     */
    public NodoSimple(T dato) {
        this.dato = dato;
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
     * Obtiene la referencia al nodo siguiente.
     *
     * @return Nodo siguiente, o {@code null} si es el ultimo.
     */
    public NodoSimple<T> getSiguiente() {
        return siguiente;
    }

    /**
     * Establece la referencia al nodo siguiente.
     *
     * @param siguiente Nodo que seguira a este en la estructura.
     */
    public void setSiguiente(NodoSimple<T> siguiente) {
        this.siguiente = siguiente;
    }
}