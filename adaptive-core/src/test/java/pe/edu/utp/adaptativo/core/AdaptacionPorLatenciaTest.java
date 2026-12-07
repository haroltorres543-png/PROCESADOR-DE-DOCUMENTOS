package pe.edu.utp.adaptativo.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.LongSupplier;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Dos métricas y dos reglas funcionando juntas (con un reloj falso, sin esperar). */
class AdaptacionPorLatenciaTest {

    @TempDir
    Path tmp;

    private final RegistroEnMemoria registro = new RegistroEnMemoria();

    private static LongSupplier relojQueAvanza(long pasoMs) {
        long[] ahora = {0};
        return () -> {
            long actual = ahora[0];
            ahora[0] += pasoMs * 1_000_000L;
            return actual;
        };
    }

    private SistemaAdaptativo sistema(long pasoMs) {
        ConfiguracionSistema config = new ConfiguracionSistema(
                PluginsDePrueba.A.class.getName(), PluginsDePrueba.B.class.getName(),
                PluginsDePrueba.C.class.getName(), 10 * 1024, 1024 * 1024, 500);
        return new SistemaAdaptativo(new MonitorTamano(), new MonitorLatencia(), config.reglas(),
                new CargadorPlugins(), registro, relojQueAvanza(pasoMs));
    }

    private Path archivo(String nombre, int bytes) throws IOException {
        return Files.write(tmp.resolve(nombre), new byte[bytes]);
    }

    @Test
    void conLatenciaBajaDecideSoloElTamano() throws IOException {
        SistemaAdaptativo sistema = sistema(100);
        Path mediano = archivo("m.txt", 20 * 1024);
        assertEquals("B", sistema.procesar(mediano).plugin());
        assertEquals("B", sistema.procesar(mediano).plugin());
    }

    @Test
    void conLatenciaAltaElMismoArchivoCambiaDePlugin() throws IOException {
        SistemaAdaptativo sistema = sistema(800);
        Path mediano = archivo("m.txt", 20 * 1024);

        Ejecucion primera = sistema.procesar(mediano);
        assertEquals("B", primera.plugin());
        assertEquals(800L, primera.latenciaMs());

        Ejecucion segunda = sistema.procesar(mediano);
        assertEquals("C", segunda.plugin());
        assertTrue(segunda.motivo().startsWith("Latencia alta"));
    }

    @Test
    void laReglaDeLatenciaTienePrioridadSobreElTamano() throws IOException {
        SistemaAdaptativo sistema = sistema(800);
        sistema.procesar(archivo("grande.txt", 20 * 1024));
        assertEquals("C", sistema.procesar(archivo("pequeno.txt", 100)).plugin());
    }

    @Test
    void laLatenciaQuedaEnElHistorial() throws IOException {
        sistema(800).procesar(archivo("m.txt", 20 * 1024));
        assertEquals(800L, registro.listar().get(0).latenciaMs());
    }

    @Test
    void laEjecucionDevueltaTieneElIdDelHistorial() throws IOException {
        Ejecucion e = sistema(10).procesar(archivo("m.txt", 100));
        assertEquals(1L, e.id());
        assertEquals(e, registro.buscar(1).orElseThrow());
    }

    @Test
    void sinReglasEsInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new SistemaAdaptativo(
                new MonitorTamano(), new MonitorLatencia(), List.of(), new CargadorPlugins(),
                registro, System::nanoTime));
    }

    @Test
    void siNingunaReglaDecideLanzaExcepcion() throws IOException {
        SistemaAdaptativo sistema = new SistemaAdaptativo(new MonitorTamano(), new MonitorLatencia(),
                List.of(metricas -> java.util.Optional.empty()), new CargadorPlugins(), registro, System::nanoTime);
        assertThrows(IllegalStateException.class, () -> sistema.procesar(archivo("x.txt", 1)));
    }
}
