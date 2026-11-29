package co.edu.udistrital.model;

/**
 * Generador propio de identificadores universales unicos (UUID version 4)
 * sin dependencias del paquete {@code java.util}.
 * Garantiza el formato estandar {@code xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx}.
 */
public final class GeneradorUUID {

    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static final char[] VARIANTE = {'8', '9', 'a', 'b'};

    /**
     * Constructor privado para impedir la instanciacion de esta clase utilitaria.
     */
    private GeneradorUUID() {
    }

    /**
     * Genera una nueva cadena con formato UUID v4.
     * Complejidad temporal: {@code O(1)} (36 caracteres fijos).
     *
     * @return Identificador universal unico generado aleatoriamente.
     */
    public static String generar() {
        StringBuilder sb = new StringBuilder(36);
        for (int i = 0; i < 36; i++) {
            if (i == 8 || i == 13 || i == 18 || i == 23) {
                sb.append('-');
            } else if (i == 14) {
                sb.append('4'); // Indicador de version 4
            } else if (i == 19) {
                int idx = (int) (Math.random() * VARIANTE.length);
                sb.append(VARIANTE[idx]); // Indicador de variante RFC 4122
            } else {
                int idx = (int) (Math.random() * HEX.length);
                sb.append(HEX[idx]);
            }
        }
        return sb.toString();
    }
}