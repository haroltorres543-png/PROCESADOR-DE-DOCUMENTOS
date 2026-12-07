package pe.edu.utp.adaptativo.launcher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pe.edu.utp.adaptativo.api.AnalizadorTexto;
import pe.edu.utp.adaptativo.api.ResultadoAnalisis;
import pe.edu.utp.adaptativo.core.CargadorPlugins;
import pe.edu.utp.adaptativo.core.Ejecucion;
import pe.edu.utp.adaptativo.core.SistemaAdaptativo;
import pe.edu.utp.adaptativo.persistence.ConfiguracionBd;
import pe.edu.utp.adaptativo.persistence.RegistroJdbc;

/** Prueba de integración: todos los módulos juntos, incluido el plugin Scala. */
class IntegracionTest {

    private static final String LINEA = "palabra ejemplo texto adaptativo\n";

    @TempDir
    Path tmp;

    private final RegistroJdbc registro = new RegistroJdbc(
            new ConfiguracionBd("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", ""));
    private final SistemaAdaptativo sistema = Ensamblador.crear(registro);

    private Path archivoDeAprox(String nombre, int bytes) throws IOException {
        return Files.writeString(tmp.resolve(nombre), LINEA.repeat(bytes / LINEA.length() + 1));
    }

    @Test
    void archivoPequenoUsaElPluginAJava() throws IOException {
        Ejecucion e = sistema.procesar(archivoDeAprox("pequeno.txt", 2 * 1024));
        assertEquals("AnalizadorCompleto", e.plugin());
        assertTrue(e.frecuente().isPresent());
    }

    @Test
    void archivoMedianoUsaElPluginBJava() throws IOException {
        Ejecucion e = sistema.procesar(archivoDeAprox("mediano.txt", 200 * 1024));
        assertEquals("AnalizadorPorLineas", e.plugin());
    }

    @Test
    void archivoGrandeUsaElPluginCScala() throws IOException {
        Ejecucion e = sistema.procesar(archivoDeAprox("grande.txt", 1_300_000));
        assertEquals("AnalizadorRapido", e.plugin());
        assertTrue(e.frecuente().isEmpty());
    }

    @Test
    void javaInvocaAScalaPorElMismoContrato() throws IOException {
        AnalizadorTexto scala = new CargadorPlugins().cargar(Ensamblador.PLUGIN_C);
        AnalizadorTexto java = new CargadorPlugins().cargar(Ensamblador.PLUGIN_A);
        assertInstanceOf(AnalizadorTexto.class, scala);

        Path archivo = archivoDeAprox("comun.txt", 50 * 1024);
        ResultadoAnalisis deScala = scala.analizar(archivo);
        ResultadoAnalisis deJava = java.analizar(archivo);

        assertEquals(deJava.getPalabras(), deScala.getPalabras());
        assertEquals(deJava.getLineas(), deScala.getLineas());
    }

    @Test
    void todasLasEjecucionesQuedanEnElHistorial() throws IOException {
        sistema.procesar(archivoDeAprox("a.txt", 1024));
        sistema.procesar(archivoDeAprox("b.txt", 100 * 1024));
        sistema.procesar(archivoDeAprox("c.txt", 1_200_000));
        assertEquals(3, registro.listar().size());
    }
}
