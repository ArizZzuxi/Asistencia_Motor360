package co.edu.udistrital.model.estructuras;

/**
 * Implementacion propia de una pila generica bajo politica LIFO (Last In, First Out).
 * Se utiliza para la auditoria de maletines, el acopio de repuestos de alta rotacion
 * y el historial de reversion de operaciones (Deshacer / Undo).
 *
 * @param <T> Tipo de elementos almacenados en la pila.
 */
public class Pila<T> {

    private NodoSimple<T> cima;
    private int tamanio;

    /**
     * Construye una pila vacia.
     */
    public Pila() {
        this.cima = null;
        this.tamanio = 0;
    }

    /**
     * Verifica si la pila no contiene elementos.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return {@code true} si esta vacia; {@code false} en caso contrario.
     */
    public boolean estaVacia() {
        return cima == null;
    }

    /**
     * Retorna la cantidad de elementos apilados actualmente.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return Numero de nodos en la pila.
     */
    public int getTamanio() {
        return tamanio;
    }

    /**
     * Inserta un elemento en la parte superior (cima) de la pila.
     * Complejidad temporal: {@code O(1)}.
     *
     * @param dato Elemento a apilar.
     */
    public void apilar(T dato) {
        NodoSimple<T> nuevo = new NodoSimple<>(dato);
        nuevo.setSiguiente(cima);
        cima = nuevo;
        tamanio++;
    }

    /**
     * Retira y devuelve el elemento ubicado en la cima de la pila.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return Ultimo elemento apilado, o {@code null} si la pila esta vacia.
     */
    public T desapilar() {
        if (estaVacia()) {
            return null;
        }
        T dato = cima.getDato();
        cima = cima.getSiguiente();
        tamanio--;
        return dato;
    }

    /**
     * Consulta el elemento ubicado en la cima sin retirarlo de la pila.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return Elemento superior de la pila, o {@code null} si esta vacia.
     */
    public T verCima() {
        return estaVacia() ? null : cima.getDato();
    }

    /**
     * Exporta los elementos de la pila en un arreglo nativo desde la cima hasta la base
     * sin alterar la estructura.
     * Complejidad temporal: {@code O(n)}.
     *
     * @return Arreglo nativo con los elementos desde el mas reciente hasta el mas antiguo.
     */
    public Object[] toArreglo() {
        Object[] arreglo = new Object[tamanio];
        NodoSimple<T> actual = cima;
        int i = 0;
        while (actual != null) {
            arreglo[i++] = actual.getDato();
            actual = actual.getSiguiente();
        }
        return arreglo;
    }
}