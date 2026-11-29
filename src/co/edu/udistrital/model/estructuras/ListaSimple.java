package co.edu.udistrital.model.estructuras;

/**
 * Implementacion propia de una lista simplemente enlazada generica con referencias
 * a cabeza y cola para garantizar inserciones al final en tiempo constante {@code O(1)}.
 *
 * @param <T> Tipo de elementos que gestiona la lista.
 */
public class ListaSimple<T> {

    private NodoSimple<T> cabeza;
    private NodoSimple<T> cola;
    private int tamanio;

    /**
     * Construye una lista simplemente enlazada vacia.
     */
    public ListaSimple() {
        this.cabeza = null;
        this.cola = null;
        this.tamanio = 0;
    }

    /**
     * Verifica si la lista no contiene elementos.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return {@code true} si la lista esta vacia; {@code false} en caso contrario.
     */
    public boolean estaVacia() {
        return cabeza == null;
    }

    /**
     * Retorna la cantidad actual de elementos en la lista.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return Numero de nodos almacenados.
     */
    public int getTamanio() {
        return tamanio;
    }

    /**
     * Inserta un elemento al final de la lista.
     * Complejidad temporal: {@code O(1)} gracias al puntero {@code cola}.
     *
     * @param dato Elemento a agregar.
     */
    public void agregarAlFinal(T dato) {
        NodoSimple<T> nuevo = new NodoSimple<>(dato);
        if (estaVacia()) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            cola.setSiguiente(nuevo);
            cola = nuevo;
        }
        tamanio++;
    }

    /**
     * Elimina la primera ocurrencia del elemento indicado comparando con {@code equals}.
     * Complejidad temporal: {@code O(n)}.
     *
     * @param dato Elemento que se desea retirar de la lista.
     * @return {@code true} si el elemento fue encontrado y eliminado; {@code false} en caso contrario.
     */
    public boolean eliminar(T dato) {
        if (estaVacia() || dato == null) {
            return false;
        }

        // Caso 1: El elemento a eliminar esta en la cabeza
        if (cabeza.getDato().equals(dato)) {
            cabeza = cabeza.getSiguiente();
            if (cabeza == null) {
                cola = null;
            }
            tamanio--;
            return true;
        }

        // Caso 2: El elemento esta en una posicion intermedia o al final
        NodoSimple<T> actual = cabeza;
        while (actual.getSiguiente() != null) {
            if (actual.getSiguiente().getDato().equals(dato)) {
                if (actual.getSiguiente() == cola) {
                    cola = actual;
                }
                actual.setSiguiente(actual.getSiguiente().getSiguiente());
                tamanio--;
                return true;
            }
            actual = actual.getSiguiente();
        }
        return false;
    }

    /**
     * Obtiene el elemento ubicado en el indice especificado.
     * Complejidad temporal: {@code O(n)}.
     *
     * @param indice Posicion base cero del elemento a consultar.
     * @return Elemento ubicado en dicha posicion.
     * @throws IndexOutOfBoundsException Si el indice esta fuera del rango valido.
     */
    public T obtener(int indice) {
        if (indice < 0 || indice >= tamanio) {
            throw new IndexOutOfBoundsException("Indice fuera de rango: " + indice);
        }
        NodoSimple<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.getSiguiente();
        }
        return actual.getDato();
    }

    /**
     * Determina si un elemento existe dentro de la lista.
     * Complejidad temporal: {@code O(n)}.
     *
     * @param dato Elemento a buscar.
     * @return {@code true} si existe una coincidencia; {@code false} en caso contrario.
     */
    public boolean contiene(T dato) {
        if (dato == null) {
            return false;
        }
        NodoSimple<T> actual = cabeza;
        while (actual != null) {
            if (actual.getDato().equals(dato)) {
                return true;
            }
            actual = actual.getSiguiente();
        }
        return false;
    }

    /**
     * Convierte el contenido actual de la lista en un arreglo nativo de objetos
     * para facilitar su visualizacion en componentes de interfaz grafica.
     * Complejidad temporal: {@code O(n)}.
     *
     * @return Arreglo con todos los elementos en orden desde la cabeza hasta la cola.
     */
    public Object[] toArreglo() {
        Object[] arreglo = new Object[tamanio];
        NodoSimple<T> actual = cabeza;
        int i = 0;
        while (actual != null) {
            arreglo[i++] = actual.getDato();
            actual = actual.getSiguiente();
        }
        return arreglo;
    }
}