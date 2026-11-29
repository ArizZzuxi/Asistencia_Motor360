package co.edu.udistrital.model.entidades;

/**
 * Modela un maletin de respuesta rapida utilizado durante la atencion de un siniestro.
 * Al finalizar el servicio, el maletin ingresa a la pila de auditoria bajo politica LIFO.
 */
public class Maletin {

    private final String codigo;
    private String descripcion;
    private boolean auditado;
    private String ultimaObservacion;

    /**
     * Crea un maletin de respuesta rapida.
     *
     * @param codigo      Codigo identificador del maletin.
     * @param descripcion Contenido principal o especialidad del maletin.
     */
    public Maletin(String codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.auditado = false;
        this.ultimaObservacion = "Pendiente de revision en estacion de auditoria";
    }

    /**
     * Obtiene el codigo identificador del maletin.
     *
     * @return Codigo del maletin.
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Obtiene la descripcion del contenido del maletin.
     *
     * @return Descripcion del maletin.
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Indica si el maletin ya aprobo la verificacion de contenido.
     *
     * @return {@code true} si fue auditado; {@code false} si requiere revision.
     */
    public boolean isAuditado() {
        return auditado;
    }

    /**
     * Actualiza el estado de auditoria del maletin.
     *
     * @param auditado {@code true} cuando el maletin queda listo para reincorporarse.
     */
    public void setAuditado(boolean auditado) {
        this.auditado = auditado;
    }

    /**
     * Obtiene la ultima observacion registrada durante la auditoria.
     *
     * @return Texto de observacion.
     */
    public String getUltimaObservacion() {
        return ultimaObservacion;
    }

    /**
     * Registra una observacion de verificacion o reposicion de piezas.
     *
     * @param ultimaObservacion Nota del encargado de almacen.
     */
    public void setUltimaObservacion(String ultimaObservacion) {
        this.ultimaObservacion = ultimaObservacion;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Maletin otro = (Maletin) obj;
        return codigo != null && codigo.equals(otro.codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + descripcion;
    }
}