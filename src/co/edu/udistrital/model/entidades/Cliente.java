package co.edu.udistrital.model.entidades;

import co.edu.udistrital.model.enums.TipoCliente;

/**
 * Representa al usuario o entidad solicitante del servicio de asistencia vial.
 * Toda solicitud debe estar obligatoriamente vinculada a un cliente.
 */
public class Cliente {

    private final String identificacion;
    private String nombre;
    private String telefono;
    private TipoCliente tipoCliente;

    /**
     * Crea una instancia de cliente con sus datos de contacto y perfil.
     *
     * @param identificacion Documento o NIT del cliente.
     * @param nombre         Nombre completo o razon social.
     * @param telefono       Numero de contacto.
     * @param tipoCliente    Perfil del cliente (particular, flota, aseguradora o emergencia).
     */
    public Cliente(String identificacion, String nombre, String telefono, TipoCliente tipoCliente) {
        this.identificacion = identificacion;
        this.nombre = nombre;
        this.telefono = telefono;
        this.tipoCliente = tipoCliente;
    }

    /**
     * Obtiene la identificacion del cliente.
     *
     * @return Identificacion del cliente.
     */
    public String getIdentificacion() {
        return identificacion;
    }

    /**
     * Obtiene el nombre del cliente.
     *
     * @return Nombre o razon social.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Obtiene el telefono de contacto del cliente.
     *
     * @return Numero telefonico.
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Obtiene el perfil del cliente.
     *
     * @return Tipo de cliente.
     */
    public TipoCliente getTipoCliente() {
        return tipoCliente;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Cliente otro = (Cliente) obj;
        return identificacion != null && identificacion.equals(otro.identificacion);
    }

    @Override
    public String toString() {
        return nombre + " [" + tipoCliente.getDescripcion() + "]";
    }
}