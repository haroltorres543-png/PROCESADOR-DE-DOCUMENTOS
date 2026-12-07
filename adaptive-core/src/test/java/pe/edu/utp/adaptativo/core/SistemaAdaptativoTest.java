package pe.edu.utp.adaptativo.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Flujo completo con plugins falsos: el tamaño del archivo decide el plugin. */
class SistemaAdaptativoTest {

    @TempDir
    Path tmp;

    private final RegistroEnMemoria registro = new RegistroEnMemoria();
    private final SistemaAdaptativo sistema = new SistemaAdaptativo(
            new MonitorTamano(),
            new ReglaPorTamano(
                    PluginsDePrueba.A.class.getName(),
                    PluginsDePrueba.B.class.getName(),
                    PluginsDePrueba.C.class.getName()),
            new CargadorPlugins(),
            registro);

    private Path archivoDe(String nombre, int bytes) throws IOException {
        return Files.write(tmp.resolve(nombre), new byte[bytes]);
    }

    @Test
    void archivoPequenoUsaElPluginA() throws IOException {
        Ejecucion e = sistema.procesar(archivoDe("p.txt", 100));
        assertEquals("A", e.plugin());
        assertEquals(100L, e.tamanoBytes());
    }

    @Test
    void archivoMedianoUsaElPluginB() throws IOException {
        Ejecucion e = sistema.procesar(archivoDe("m.txt", 20 * 1024));
        assertEquals("B", e.plugin());
    }

    @Test
    void archivoGrandeUsaElPluginC() throws IOException {
        Ejecucion e = sistema.procesar(archivoDe("g.txt", 2 * 1024 * 1024));
        assertEquals("C", e.plugin());
        assertEquals("tres", e.palabraFrecuente());
    }

    @Test
    void cadaEjecucionQuedaRegistrada() throws IOException {
        sistema.procesar(archivoDe("1.txt", 10));
        sistema.procesar(archivoDe("2.txt", 20 * 1024));
        assertEquals(2, registro.listar().size());
        assertTrue(registro.listar().get(0).motivo().startsWith("Archivo pequeño"));
    }

    @Test
    void archivoInexistenteLanzaIOException() {
        assertThrows(IOException.class, () -> sistema.procesar(tmp.resolve("no-existe.txt")));
        assertEquals(0, registro.listar().size());
    }
}
