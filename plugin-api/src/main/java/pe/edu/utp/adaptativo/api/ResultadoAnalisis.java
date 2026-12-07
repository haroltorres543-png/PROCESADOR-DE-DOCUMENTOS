package pe.edu.utp.adaptativo.api;

import java.util.Objects;
import java.util.Optional;

/**
 * Resultado inmutable de analizar un archivo de texto.
 *
 * <p>Se crea con los métodos {@link #basico(long, long)} o
 * {@link #completo(long, long, String)}. La palabra más frecuente es opcional porque
 * los plugins más ligeros no la calculan.</p>
 */
public final class ResultadoAnalisis {

    private final long palabras;
    private final long lineas;
    private final String palabraFrecuente;

    private ResultadoAnalisis(long palabras, long lineas, String palabraFrecuente) {
        if (palabras < 0 || lineas < 0) {
            throw new IllegalArgumentException("Las cantidades no pueden ser negativas");
        }
        this.palabras = palabras;
        this.lineas = lineas;
        this.palabraFrecuente = palabraFrecuente;
    }

    /**
     * Resultado solo con conteos (sin palabra más frecuente).
     *
     * @param palabras cantidad de palabras
     * @param lineas   cantidad de líneas
     * @return el resultado
     */
    public static ResultadoAnalisis basico(long palabras, long lineas) {
        return new ResultadoAnalisis(palabras, lineas, null);
    }

    /**
     * Resultado con la palabra más frecuente.
     *
     * @param palabras         cantidad de palabras
     * @param lineas           cantidad de líneas
     * @param palabraFrecuente palabra más repetida; puede ser {@code null} si el archivo no tiene palabras
     * @return el resultado
     */
    public static ResultadoAnalisis completo(long palabras, long lineas, String palabraFrecuente) {
        return new ResultadoAnalisis(palabras, lineas, palabraFrecuente);
    }

    public long getPalabras() {
        return palabras;
    }

    public long getLineas() {
        return lineas;
    }

    public Optional<String> getPalabraFrecuente() {
        return Optional.ofNullable(palabraFrecuente);
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof ResultadoAnalisis r)) {
            return false;
        }
        return palabras == r.palabras && lineas == r.lineas
                && Objects.equals(palabraFrecuente, r.palabraFrecuente);
    }

    @Override
    public int hashCode() {
        return Objects.hash(palabras, lineas, palabraFrecuente);
    }

    @Override
    public String toString() {
        return "ResultadoAnalisis[palabras=" + palabras + ", lineas=" + lineas
                + ", palabraFrecuente=" + palabraFrecuente + "]";
    }
}
