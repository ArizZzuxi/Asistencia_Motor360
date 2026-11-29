package co.edu.udistrital.model.entidades;

/**
 * Modela un repuesto de alta rotacion acopiado anticipadamente para picos de trabajo.
 * Se administra en una pila LIFO donde la ultima pieza acomodada es la primera en despacharse.
 */
public class Repuesto {

    private final String codigo;
    private String nombre;
    private String categoria;
    private String lote;

    /**
     * Crea un repuesto de alta rotacion listo para apilarse en almacen.
     *
     * @param codigo    Codigo interno del repuesto.
     * @param nombre    Nombre comercial o tecnico de la pieza.
     * @param categoria Tipo de componente (electrico, mecanico, llantas, etc.).
     * @param lote      Identificador del lote de preparacion.
     */
    public Repuesto(String codigo, String nombre, String categoria, String lote) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.lote = lote;
    }

    /**
     * Obtiene el codigo del repuesto.
     *
     * @return Codigo de la pieza.
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Obtiene el nombre del repuesto.
     *
     * @return Nombre de la pieza.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Obtiene la categoria tecnica del repuesto.
     *
     * @return Categoria de la pieza.
     */
    public String getCategoria() {
        return categoria;
    }

    /**
     * Obtiene el lote de acopio del repuesto.
     *
     * @return Identificador del lote.
     */
    public String getLote() {
        return lote;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Repuesto otro = (Repuesto) obj;
        return codigo != null && codigo.equals(otro.codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " [" + categoria + "]";
    }
}