package co.edu.udistrital.model.estructuras;

/**
 * Implementacion propia de una lista doblemente enlazada generica con referencias
 * a cabeza y cola. Permite recorridos bidireccionales y acceso optimizado por indice
 * eligiendo el extremo mas cercano.
 *
 * @param <T> Tipo de elementos que gestiona la lista.
 */
public class ListaDoble<T> {

    private NodoDoble<T> cabeza;
    private NodoDoble<T> cola;
    private int tamanio;

    /**
     * Construye una lista doblemente enlazada vacia.
     */
    public ListaDoble() {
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
     * Inserta un elemento al inicio de la lista.
     * Complejidad temporal: {@code O(1)}.
     *
     * @param dato Elemento a insertar en la cabeza.
     */
    public void agregarAlInicio(T dato) {
        NodoDoble<T> nuevo = new NodoDoble<>(dato);
        if (estaVacia()) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            nuevo.setSiguiente(cabeza);
            cabeza.setAnterior(nuevo);
            cabeza = nuevo;
        }
        tamanio++;
    }

    /**
     * Inserta un elemento al final de la lista.
     * Complejidad temporal: {@code O(1)}.
     *
     * @param dato Elemento a insertar en la cola.
     */
    public void agregarAlFinal(T dato) {
        NodoDoble<T> nuevo = new NodoDoble<>(dato);
        if (estaVacia()) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            nuevo.setAnterior(cola);
            cola.setSiguiente(nuevo);
            cola = nuevo;
        }
        tamanio++;
    }

    /**
     * Elimina la primera ocurrencia del elemento indicado actualizando los enlaces
     * en ambos sentidos (anterior y siguiente).
     * Complejidad temporal: {@code O(n)}.
     *
     * @param dato Elemento a eliminar.
     * @return {@code true} si fue encontrado y eliminado; {@code false} en caso contrario.
     */
    public boolean eliminar(T dato) {
        if (estaVacia() || dato == null) {
            return false;
        }

        NodoDoble<T> actual = cabeza;
        while (actual != null) {
            if (actual.getDato().equals(dato)) {
                // Reenlazar el nodo anterior (o mover la cabeza si era el primero)
                if (actual.getAnterior() != null) {
                    actual.getAnterior().setSiguiente(actual.getSiguiente());
                } else {
                    cabeza = actual.getSiguiente();
                }

                // Reenlazar el nodo siguiente (o mover la cola si era el ultimo)
                if (actual.getSiguiente() != null) {
                    actual.getSiguiente().setAnterior(actual.getAnterior());
                } else {
                    cola = actual.getAnterior();
                }

                tamanio--;
                return true;
            }
            actual = actual.getSiguiente();
        }
        return false;
    }

    /**
     * Obtiene el elemento en la posicion indicada. Aprovecha la doble ligadura para
     * iniciar la busqueda desde la cabeza si el indice esta en la primera mitad,
     * o desde la cola si esta en la segunda mitad.
     * Complejidad temporal: {@code O(n)} (con maximo {@code n/2} pasos).
     *
     * @param indice Posicion base cero del elemento.
     * @return Elemento ubicado en dicha posicion.
     * @throws IndexOutOfBoundsException Si el indice esta fuera del rango valido.
     */
    public T obtener(int indice) {
        if (indice < 0 || indice >= tamanio) {
            throw new IndexOutOfBoundsException("Indice fuera de rango: " + indice);
        }

        NodoDoble<T> actual;
        if (indice < tamanio / 2) {
            actual = cabeza;
            for (int i = 0; i < indice; i++) {
                actual = actual.getSiguiente();
            }
        } else {
            actual = cola;
            for (int i = tamanio - 1; i > indice; i--) {
                actual = actual.getAnterior();
            }
        }
        return actual.getDato();
    }

    /**
     * Determina si un elemento existe dentro de la lista.
     * Complejidad temporal: {@code O(n)}.
     *
     * @param dato Elemento a buscar.
     * @return {@code true} si el elemento se encuentra almacenado; {@code false} en caso contrario.
     */
    public boolean contiene(T dato) {
        if (dato == null) {
            return false;
        }
        NodoDoble<T> actual = cabeza;
        while (actual != null) {
            if (actual.getDato().equals(dato)) {
                return true;
            }
            actual = actual.getSiguiente();
        }
        return false;
    }

    /**
     * Exporta los elementos a un arreglo nativo en orden directo (cabeza a cola).
     * Complejidad temporal: {@code O(n)}.
     *
     * @return Arreglo con los elementos desde el primero hasta el ultimo.
     */
    public Object[] toArreglo() {
        Object[] arreglo = new Object[tamanio];
        NodoDoble<T> actual = cabeza;
        int i = 0;
        while (actual != null) {
            arreglo[i++] = actual.getDato();
            actual = actual.getSiguiente();
        }
        return arreglo;
    }

    /**
     * Exporta los elementos a un arreglo nativo en orden inverso (cola a cabeza).
     * Complejidad temporal: {@code O(n)}.
     *
     * @return Arreglo con los elementos desde el ultimo hasta el primero.
     */
    public Object[] toArregloInverso() {
        Object[] arreglo = new Object[tamanio];
        NodoDoble<T> actual = cola;
        int i = 0;
        while (actual != null) {
            arreglo[i++] = actual.getDato();
            actual = actual.getAnterior();
        }
        return arreglo;
    }
}