package pe.edu.utp.adaptativo.core;

import java.util.Locale;

/** Utilidad para mostrar tamaños en bytes de forma legible (1 KB = 1024 bytes). */
public final class Tamanos {

    public static final long KB = 1024L;
    public static final long MB = 1024L * KB;

    private Tamanos() {
    }

    /**
     * Convierte bytes a texto legible, por ejemplo {@code 512 B}, {@code 10 KB} o {@code 1.5 MB}.
     *
     * @param bytes cantidad de bytes (no negativa)
     * @return el texto
     */
    public static String legible(long bytes) {
        if (bytes < KB) {
            return bytes + " B";
        }
        if (bytes < MB) {
            return numero(bytes / (double) KB) + " KB";
        }
        return numero(bytes / (double) MB) + " MB";
    }

    private static String numero(double valor) {
        if (valor == Math.floor(valor)) {
            return String.format(Locale.ROOT, "%d", (long) valor);
        }
        return String.format(Locale.ROOT, "%.1f", valor);
    }
}
