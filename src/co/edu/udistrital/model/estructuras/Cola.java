package co.edu.udistrital.model.estructuras;

/**
 * Implementacion propia de una cola generica bajo politica FIFO (First In, First Out).
 * Se utiliza para procesar solicitudes ordinarias en estricto orden de llegada.
 *
 * @param <T> Tipo de elementos almacenados en la cola.
 */
public class Cola<T> {

    private NodoSimple<T> frente;
    private NodoSimple<T> fondo;
    private int tamanio;

    /**
     * Construye una cola vacia.
     */
    public Cola() {
        this.frente = null;
        this.fondo = null;
        this.tamanio = 0;
    }

    /**
     * Verifica si la cola no tiene elementos pendientes.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return {@code true} si esta vacia; {@code false} en caso contrario.
     */
    public boolean estaVacia() {
        return frente == null;
    }

    /**
     * Retorna el numero de elementos actualmente encolados.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return Cantidad de nodos en la cola.
     */
    public int getTamanio() {
        return tamanio;
    }

    /**
     * Agrega un elemento al final (fondo) de la cola.
     * Complejidad temporal: {@code O(1)}.
     *
     * @param dato Elemento a encolar.
     */
    public void encolar(T dato) {
        NodoSimple<T> nuevo = new NodoSimple<>(dato);
        if (estaVacia()) {
            frente = nuevo;
            fondo = nuevo;
        } else {
            fondo.setSiguiente(nuevo);
            fondo = nuevo;
        }
        tamanio++;
    }

    /**
     * Retira y devuelve el elemento ubicado al frente de la cola.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return Primer elemento ingresado, o {@code null} si la cola esta vacia.
     */
    public T desencolar() {
        if (estaVacia()) {
            return null;
        }
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) {
            fondo = null;
        }
        tamanio--;
        return dato;
    }

    /**
     * Consulta el elemento del frente sin retirarlo de la cola.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return Elemento en el frente, o {@code null} si la cola esta vacia.
     */
    public T verFrente() {
        return estaVacia() ? null : frente.getDato();
    }

    /**
     * Genera una copia instantanea de los elementos en orden de atencion (frente a fondo)
     * sin alterar el estado de la cola.
     * Complejidad temporal: {@code O(n)}.
     *
     * @return Arreglo nativo con los elementos de la cola.
     */
    public Object[] toArreglo() {
        Object[] arreglo = new Object[tamanio];
        NodoSimple<T> actual = frente;
        int i = 0;
        while (actual != null) {
            arreglo[i++] = actual.getDato();
            actual = actual.getSiguiente();
        }
        return arreglo;
    }
}