package pe.edu.utp.adaptativo.pluginsjava;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pe.edu.utp.adaptativo.api.AnalizadorTexto;
import pe.edu.utp.adaptativo.api.ResultadoAnalisis;

/** Los plugins A y B se usan solo por el contrato y dan el mismo resultado. */
class PolimorfismoTest {

    @TempDir
    Path tmp;

    private Path escribir(String nombre, String contenido) throws IOException {
        return Files.writeString(tmp.resolve(nombre), contenido, StandardCharsets.UTF_8);
    }

    @Test
    void ambosPluginsDanElMismoResultado() throws IOException {
        Path archivo = escribir("a.txt", "Hola mundo hola\nEl MUNDO es grande\n");
        List<AnalizadorTexto> plugins = List.of(new AnalizadorCompleto(), new AnalizadorPorLineas());

        for (AnalizadorTexto plugin : plugins) {
            ResultadoAnalisis r = plugin.analizar(archivo);
            assertEquals(7L, r.getPalabras());
            assertEquals(2L, r.getLineas());
            assertEquals("hola", r.getPalabraFrecuente().orElseThrow());
        }
        assertEquals(plugins.get(0).analizar(archivo), plugins.get(1).analizar(archivo));
    }

    @Test
    void archivoVacioNoTienePalabras() throws IOException {
        Path vacio = escribir("vacio.txt", "");
        for (AnalizadorTexto plugin : List.of(new AnalizadorCompleto(), new AnalizadorPorLineas())) {
            ResultadoAnalisis r = plugin.analizar(vacio);
            assertEquals(0L, r.getPalabras());
            assertEquals(0L, r.getLineas());
            assertTrue(r.getPalabraFrecuente().isEmpty());
        }
    }

    @Test
    void cuentaAcentosYNumeros() throws IOException {
        Path archivo = escribir("acentos.txt", "Canción número 7, canción!\n");
        ResultadoAnalisis r = new AnalizadorPorLineas().analizar(archivo);
        assertEquals(4L, r.getPalabras());
        assertEquals("canción", r.getPalabraFrecuente().orElseThrow());
    }

    @Test
    void archivoInexistenteLanzaExcepcion() {
        Path noExiste = tmp.resolve("no-existe.txt");
        assertThrows(NoSuchFileException.class, () -> new AnalizadorCompleto().analizar(noExiste));
        assertThrows(NoSuchFileException.class, () -> new AnalizadorPorLineas().analizar(noExiste));
    }

    @Test
    void elNombreDelPluginEsElDeLaClase() {
        assertEquals("AnalizadorCompleto", new AnalizadorCompleto().nombre());
        assertEquals("AnalizadorPorLineas", new AnalizadorPorLineas().nombre());
    }
}
