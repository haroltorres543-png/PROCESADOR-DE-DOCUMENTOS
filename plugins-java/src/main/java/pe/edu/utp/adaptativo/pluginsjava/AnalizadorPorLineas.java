package pe.edu.utp.adaptativo.pluginsjava;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import pe.edu.utp.adaptativo.api.ResultadoAnalisis;

/**
 * Plugin B: analiza archivos medianos leyendo línea por línea (no carga todo el texto).
 *
 * <p>Da el mismo resultado que {@link AnalizadorCompleto}, con menos memoria.</p>
 */
public class AnalizadorPorLineas extends AnalizadorBase {

    @Override
    protected ResultadoAnalisis procesar(Path archivo) throws IOException {
        Map<String, Long> frecuencias = new HashMap<>();
        long lineas = 0;
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(Files.newInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                lineas++;
                palabrasDe(linea).forEach(palabra -> frecuencias.merge(palabra, 1L, Long::sum));
            }
        }
        return resultadoDe(lineas, frecuencias);
    }
}
