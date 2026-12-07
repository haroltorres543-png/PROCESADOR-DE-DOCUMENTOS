package pe.edu.utp.adaptativo.pluginsjava;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import pe.edu.utp.adaptativo.api.AnalizadorTexto;
import pe.edu.utp.adaptativo.api.ResultadoAnalisis;

/**
 * Clase abstracta con lo común de los plugins Java (Plugin A y Plugin B).
 *
 * <p>Usa el patrón "método plantilla": {@link #analizar(Path)} valida el archivo y delega
 * en {@link #procesar(Path)}, que cada subclase implementa a su manera.</p>
 */
public abstract class AnalizadorBase implements AnalizadorTexto {

    /** Una palabra es una secuencia de letras o números. */
    private static final Pattern SEPARADOR = Pattern.compile("[^\\p{L}\\p{N}]+");

    @Override
    public final ResultadoAnalisis analizar(Path archivo) throws IOException {
        Objects.requireNonNull(archivo, "archivo");
        if (!Files.isRegularFile(archivo)) {
            throw new NoSuchFileException(archivo.toString());
        }
        return procesar(archivo);
    }

    /**
     * Lee y analiza el archivo (ya validado).
     *
     * @param archivo archivo existente
     * @return el resultado
     * @throws IOException si falla la lectura
     */
    protected abstract ResultadoAnalisis procesar(Path archivo) throws IOException;

    /**
     * Divide una línea en palabras en minúsculas.
     *
     * @param linea texto de una línea
     * @return flujo de palabras
     */
    protected static Stream<String> palabrasDe(String linea) {
        return SEPARADOR.splitAsStream(linea)
                .filter(palabra -> !palabra.isEmpty())
                .map(palabra -> palabra.toLowerCase(Locale.ROOT));
    }

    /**
     * Palabra con más apariciones; si hay empate, la primera en orden alfabético.
     *
     * @param frecuencias palabra → cantidad de apariciones
     * @return la palabra más frecuente, o vacío si no hay palabras
     */
    protected static Optional<String> masFrecuente(Map<String, Long> frecuencias) {
        Comparator<Map.Entry<String, Long>> porCantidad = Map.Entry.comparingByValue();
        Comparator<Map.Entry<String, Long>> orden =
                porCantidad.thenComparing(Map.Entry.comparingByKey(Comparator.reverseOrder()));
        return frecuencias.entrySet().stream().max(orden).map(Map.Entry::getKey);
    }

    /**
     * Arma el resultado final a partir de las frecuencias.
     *
     * @param lineas      cantidad de líneas leídas
     * @param frecuencias palabra → cantidad de apariciones
     * @return el resultado completo
     */
    protected static ResultadoAnalisis resultadoDe(long lineas, Map<String, Long> frecuencias) {
        long palabras = frecuencias.values().stream().mapToLong(Long::longValue).sum();
        return ResultadoAnalisis.completo(palabras, lineas, masFrecuente(frecuencias).orElse(null));
    }
}
