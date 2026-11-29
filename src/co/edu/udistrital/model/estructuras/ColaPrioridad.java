package co.edu.udistrital.model.estructuras;

/**
 * Implementacion propia de una cola de prioridad generica basada en lista enlazada ordenada.
 * Un mayor valor entero representa una mayor prioridad de atencion; ante empates de
 * prioridad se preserva estrictamente el orden de llegada (FIFO).
 *
 * @param <T> Tipo de elementos gestionados por la cola de prioridad.
 */
public class ColaPrioridad<T> {

    private NodoPrioridad<T> frente;
    private int tamanio;

    /**
     * Construye una cola de prioridad vacia.
     */
    public ColaPrioridad() {
        this.frente = null;
        this.tamanio = 0;
    }

    /**
     * Verifica si la cola de prioridad no contiene elementos.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return {@code true} si esta vacia; {@code false} en caso contrario.
     */
    public boolean estaVacia() {
        return frente == null;
    }

    /**
     * Retorna la cantidad de elementos pendientes en la cola de prioridad.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return Numero de nodos almacenados.
     */
    public int getTamanio() {
        return tamanio;
    }

    /**
     * Inserta un elemento en la posicion correspondiente a su puntaje de prioridad.
     * Los puntajes mas altos se ubican mas cerca del frente; si dos elementos tienen
     * el mismo puntaje, el nuevo se ubica detras del existente (criterio FIFO en empates).
     * Complejidad temporal: {@code O(n)} en el peor caso; {@code O(1)} si supera al frente.
     *
     * @param dato      Elemento a encolar.
     * @param prioridad Puntaje entero de urgencia (mayor valor implica atencion primero).
     */
    public void encolar(T dato, int prioridad) {
        NodoPrioridad<T> nuevo = new NodoPrioridad<>(dato, prioridad);

        // Caso 1: Cola vacia o el nuevo elemento supera estrictamente la prioridad del frente
        if (estaVacia() || prioridad > frente.getPrioridad()) {
            nuevo.setSiguiente(frente);
            frente = nuevo;
        } else {
            // Caso 2: Avanzar mientras el siguiente tenga prioridad mayor o igual (respeta FIFO en empate)
            NodoPrioridad<T> actual = frente;
            while (actual.getSiguiente() != null && actual.getSiguiente().getPrioridad() >= prioridad) {
                actual = actual.getSiguiente();
            }
            nuevo.setSiguiente(actual.getSiguiente());
            actual.setSiguiente(nuevo);
        }
        tamanio++;
    }

    /**
     * Extrae y devuelve el elemento con mayor prioridad (ubicado en el frente).
     * Complejidad temporal: {@code O(1)}.
     *
     * @return Elemento mas prioritario, o {@code null} si la cola esta vacia.
     */
    public T desencolar() {
        if (estaVacia()) {
            return null;
        }
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        tamanio--;
        return dato;
    }

    /**
     * Consulta el elemento mas prioritario sin retirarlo de la cola.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return Elemento en el frente, o {@code null} si la cola esta vacia.
     */
    public T verFrente() {
        return estaVacia() ? null : frente.getDato();
    }

    /**
     * Consulta el puntaje de prioridad del elemento ubicado al frente.
     * Complejidad temporal: {@code O(1)}.
     *
     * @return Prioridad del frente, o {@code -1} si la cola esta vacia.
     */
    public int verPrioridadFrente() {
        return estaVacia() ? -1 : frente.getPrioridad();
    }

    /**
     * Genera un arreglo nativo con los elementos ordenados por prioridad sin modificar la cola.
     * Complejidad temporal: {@code O(n)}.
     *
     * @return Arreglo con los elementos en su orden actual de atencion.
     */
    public Object[] toArreglo() {
        Object[] arreglo = new Object[tamanio];
        NodoPrioridad<T> actual = frente;
        int i = 0;
        while (actual != null) {
            arreglo[i++] = actual.getDato();
            actual = actual.getSiguiente();
        }
        return arreglo;
    }
}