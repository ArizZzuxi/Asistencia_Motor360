package co.edu.udistrital.model.entidades;

import co.edu.udistrital.model.enums.EstadoTecnico;

/**
 * Modela a un miembro del personal tecnico encargado de atender los incidentes viales.
 */
public class Tecnico {

    private final String identificacion;
    private String nombre;
    private String especialidad;
    private String sectorPatrullaje;
    private EstadoTecnico estado;

    /**
     * Crea un nuevo tecnico en estado {@link EstadoTecnico#LIBRE}.
     *
     * @param identificacion   Documento o codigo unico del tecnico.
     * @param nombre           Nombre completo del tecnico.
     * @param especialidad     Area tecnica de especializacion.
     * @param sectorPatrullaje Zona o sector de patrullaje asignado.
     */
    public Tecnico(String identificacion, String nombre, String especialidad, String sectorPatrullaje) {
        this.identificacion = identificacion;
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.sectorPatrullaje = sectorPatrullaje;
        this.estado = EstadoTecnico.LIBRE;
    }

    /**
     * Obtiene la identificacion unica del tecnico.
     *
     * @return Identificacion del tecnico.
     */
    public String getIdentificacion() {
        return identificacion;
    }

    /**
     * Obtiene el nombre completo del tecnico.
     *
     * @return Nombre del tecnico.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Actualiza el nombre del tecnico.
     *
     * @param nombre Nuevo nombre completo.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene el area de especializacion del tecnico.
     *
     * @return Area de especialidad.
     */
    public String getEspecialidad() {
        return especialidad;
    }

    /**
     * Actualiza el area de especializacion del tecnico.
     *
     * @param especialidad Nueva especialidad.
     */
    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    /**
     * Obtiene el sector de patrullaje asignado.
     *
     * @return Sector de patrullaje.
     */
    public String getSectorPatrullaje() {
        return sectorPatrullaje;
    }

    /**
     * Actualiza el sector de patrullaje del tecnico.
     *
     * @param sectorPatrullaje Nuevo sector de patrullaje.
     */
    public void setSectorPatrullaje(String sectorPatrullaje) {
        this.sectorPatrullaje = sectorPatrullaje;
    }

    /**
     * Obtiene el estado actual de ocupacion del tecnico.
     *
     * @return Estado vigente.
     */
    public EstadoTecnico getEstado() {
        return estado;
    }

    /**
     * Actualiza el estado de ocupacion del tecnico.
     *
     * @param estado Nuevo estado del tecnico.
     */
    public void setEstado(EstadoTecnico estado) {
        this.estado = estado;
    }

    /**
     * Verifica si el tecnico no tiene ningun servicio activo asignado.
     *
     * @return {@code true} si esta libre; {@code false} si esta en atencion.
     */
    public boolean estaLibre() {
        return estado == EstadoTecnico.LIBRE;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Tecnico otro = (Tecnico) obj;
        return identificacion != null && identificacion.equals(otro.identificacion);
    }

    @Override
    public String toString() {
        return identificacion + " - " + nombre + " (" + especialidad + ")";
    }
}