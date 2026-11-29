package co.edu.udistrital.model;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

import co.edu.udistrital.model.entidades.Solicitud;
import co.edu.udistrital.model.estructuras.ListaSimple;

/**
 * Encargado de exportar el reporte estructurado de cierre de jornada
 * en formato de archivo plano CSV con todas las incidencias solucionadas del dia.
 */
public class ExportadorCSV {

    private static final String ENCABEZADO =
            "Codigo,TipoFlujo,PuntajePrioridad,Incidente,Ubicacion,"
            + "ClienteID,ClienteNombre,TipoCliente,UnidadUUID,TipoUnidad,"
            + "TecnicoID,TecnicoNombre,MaletinCodigo,FechaRegistro,FechaCierre";

    /**
     * Exporta la lista de incidencias solucionadas a un archivo CSV codificado en UTF-8.
     * Complejidad temporal: {@code O(n)} respecto al numero de incidencias cerradas.
     *
     * @param solucionadas Lista simplemente enlazada con las solicitudes finalizadas.
     * @param archivo      Archivo destino donde se escribira el reporte.
     * @return Cantidad de registros exportados.
     * @throws IOException Si ocurre un error de escritura en disco.
     */
    public int exportar(ListaSimple<Solicitud> solucionadas, File archivo) throws IOException {
        int total = solucionadas.getTamanio();

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {

            // Marca BOM UTF-8 para que Microsoft Excel reconozca correctamente los caracteres
            writer.write('\uFEFF');
            writer.write(ENCABEZADO);
            writer.newLine();

            Object[] registros = solucionadas.toArreglo();
            for (int i = 0; i < registros.length; i++) {
                Solicitud s = (Solicitud) registros[i];
                writer.write(formatearFila(s));
                writer.newLine();
            }
        }
        return total;
    }

    /**
     * Convierte una solicitud solucionada en una fila delimitada por comas.
     *
     * @param s Solicitud finalizada a serializar.
     * @return Cadena en formato CSV.
     */
    private String formatearFila(Solicitud s) {
        String flujo = s.isPrioritaria() ? "Prioritaria" : "Ordinaria";
        String unidadUuid = s.getUnidadAsignada() != null ? s.getUnidadAsignada().getUuid() : "N/A";
        String tipoUnidad = s.getUnidadAsignada() != null
                ? s.getUnidadAsignada().getTipo().getDescripcion() : "N/A";
        String tecId = s.getTecnicoAsignado() != null ? s.getTecnicoAsignado().getIdentificacion() : "N/A";
        String tecNombre = s.getTecnicoAsignado() != null ? s.getTecnicoAsignado().getNombre() : "N/A";
        String maletin = s.getMaletinAsignado() != null ? s.getMaletinAsignado().getCodigo() : "N/A";

        return escapar(s.getCodigo()) + ","
                + escapar(flujo) + ","
                + s.getPuntajePrioridad() + ","
                + escapar(s.getTipoIncidente().getDescripcion()) + ","
                + escapar(s.getUbicacion()) + ","
                + escapar(s.getCliente().getIdentificacion()) + ","
                + escapar(s.getCliente().getNombre()) + ","
                + escapar(s.getCliente().getTipoCliente().getDescripcion()) + ","
                + escapar(unidadUuid) + ","
                + escapar(tipoUnidad) + ","
                + escapar(tecId) + ","
                + escapar(tecNombre) + ","
                + escapar(maletin) + ","
                + escapar(s.getFechaRegistro()) + ","
                + escapar(s.getFechaCierre());
    }

    /**
     * Protege valores que contengan comas, comillas o saltos de linea segun RFC 4180.
     *
     * @param valor Texto original del campo.
     * @return Campo seguro para escritura en CSV.
     */
    private String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}