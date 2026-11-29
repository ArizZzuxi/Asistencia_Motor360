package co.edu.udistrital.model.entidades;

import co.edu.udistrital.model.enums.EstadoUnidad;
import co.edu.udistrital.model.enums.TipoUnidad;

/**
 * Modela una unidad movil perteneciente a la flota de rescate.
 * Cumple con las reglas de negocio sobre identificador unico (UUID),
 * exclusion entre estados y bloqueo por mantenimiento.
 */
public class UnidadMovil {

    private final String uuid;
    private TipoUnidad tipo;
    private EstadoUnidad estado;
    private String zonaOperacion;
    private String nivelDisponibilidad;

    /**
     * Crea una nueva unidad movil en estado {@link EstadoUnidad#DISPONIBLE}.
     *
     * @param uuid          Identificador universal unico asignado a la unidad.
     * @param tipo          Categoria del vehiculo de rescate.
     * @param zonaOperacion Sector o zona geografica asignada.
     */
    public UnidadMovil(String uuid, TipoUnidad tipo, String zonaOperacion) {
        this.uuid = uuid;
        this.tipo = tipo;
        this.zonaOperacion = zonaOperacion;
        setEstado(EstadoUnidad.DISPONIBLE);
    }

    /**
     * Obtiene el identificador universal unico de la unidad.
     *
     * @return Cadena UUID de la unidad.
     */
    public String getUuid() {
        return uuid;
    }

    /**
     * Obtiene la categoria o tipo de la unidad movil.
     *
     * @return Tipo de unidad.
     */
    public TipoUnidad getTipo() {
        return tipo;
    }

    /**
     * Actualiza la categoria de la unidad movil.
     *
     * @param tipo Nuevo tipo de unidad.
     */
    public void setTipo(TipoUnidad tipo) {
        this.tipo = tipo;
    }

    /**
     * Obtiene el estatus operativo actual de la unidad.
     *
     * @return Estado vigente.
     */
    public EstadoUnidad getEstado() {
        return estado;
    }

    /**
     * Actualiza el estatus de la unidad sincronizando automaticamente su nivel
     * de disponibilidad para evitar inconsistencias entre estados.
     *
     * @param estado Nuevo estado operativo.
     */
    public void setEstado(EstadoUnidad estado) {
        this.estado = estado;
        if (estado == EstadoUnidad.DISPONIBLE) {
            this.nivelDisponibilidad = "Alta (Lista para despacho)";
        } else if (estado == EstadoUnidad.ASIGNADA) {
            this.nivelDisponibilidad = "Nula (En servicio activo)";
        } else {
            this.nivelDisponibilidad = "Bloqueada (En taller)";
        }
    }

    /**
     * Obtiene la zona de operacion de la unidad.
     *
     * @return Nombre de la zona de cobertura.
     */
    public String getZonaOperacion() {
        return zonaOperacion;
    }

    /**
     * Actualiza la zona de operacion asignada a la unidad.
     *
     * @param zonaOperacion Nueva zona de operacion.
     */
    public void setZonaOperacion(String zonaOperacion) {
        this.zonaOperacion = zonaOperacion;
    }

    /**
     * Obtiene el nivel de disponibilidad derivado del estado actual.
     *
     * @return Descripcion del nivel de disponibilidad.
     */
    public String getNivelDisponibilidad() {
        return nivelDisponibilidad;
    }

    /**
     * Indica si la unidad puede ser despachada inmediatamente a un siniestro.
     *
     * @return {@code true} si esta disponible; {@code false} si esta asignada o en mantenimiento.
     */
    public boolean estaDisponible() {
        return estado == EstadoUnidad.DISPONIBLE;
    }

    /**
     * Indica si la unidad se encuentra bloqueada por mantenimiento en taller.
     *
     * @return {@code true} si esta en mantenimiento; {@code false} en caso contrario.
     */
    public boolean estaEnMantenimiento() {
        return estado == EstadoUnidad.EN_MANTENIMIENTO;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        UnidadMovil otra = (UnidadMovil) obj;
        return uuid != null && uuid.equals(otra.uuid);
    }

    @Override
    public String toString() {
        return uuid + " | " + tipo.getDescripcion() + " (" + zonaOperacion + ")";
    }
}