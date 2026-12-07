package pe.edu.utp.adaptativo.pluginsjava;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import pe.edu.utp.adaptativo.api.ResultadoAnalisis;

/**
 * Plugin A: analiza archivos pequeños leyendo todo el contenido en memoria.
 *
 * <p>Calcula palabras, líneas y la palabra más frecuente.</p>
 */
public class AnalizadorCompleto extends AnalizadorBase {

    @Override
    protected ResultadoAnalisis procesar(Path archivo) throws IOException {
        String texto = new String(Files.readAllBytes(archivo), StandardCharsets.UTF_8);
        List<String> lineas = texto.lines().toList();
        Map<String, Long> frecuencias = lineas.stream()
                .flatMap(AnalizadorBase::palabrasDe)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return resultadoDe(lineas.size(), frecuencias);
    }
}
