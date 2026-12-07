package pe.edu.utp.adaptativo.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** La configuración sale de un JSON, no del código. */
class ConfiguracionSistemaTest {

    private static final String JSON = """
            {
              "plugins": { "pequeno": "p.A", "mediano": "p.B", "grande": "p.C" },
              "reglas": {
                "tamano":   { "limitePequenoKB": 10, "limiteMedianoKB": 1024 },
                "latencia": { "limiteMs": 500 }
              }
            }""";

    @TempDir
    Path tmp;

    @Test
    void leeLosValoresDelJson() {
        ConfiguracionSistema c = ConfiguracionSistema.desdeTexto(JSON);
        assertEquals("p.A", c.pluginPequeno());
        assertEquals("p.B", c.pluginMediano());
        assertEquals("p.C", c.pluginGrande());
        assertEquals(10L * 1024, c.limitePequenoBytes());
        assertEquals(1024L * 1024, c.limiteMedianoBytes());
        assertEquals(500L, c.limiteLatenciaMs());
    }

    @Test
    void armaLasDosReglasEnOrden() {
        List<Regla> reglas = ConfiguracionSistema.desdeTexto(JSON).reglas();
        assertEquals(2, reglas.size());
        assertInstanceOf(ReglaPorLatencia.class, reglas.get(0));
        assertInstanceOf(ReglaPorTamano.class, reglas.get(1));
    }

    @Test
    void laReglaPorTamanoUsaLosLimitesDelJson() {
        ReglaPorTamano regla = ConfiguracionSistema.desdeTexto(JSON).reglaPorTamano();
        assertEquals("p.A", regla.elegir(10 * 1024 - 1).clasePlugin());
        assertEquals("p.B", regla.elegir(10 * 1024).clasePlugin());
        assertEquals("p.C", regla.elegir(1024 * 1024 + 1).clasePlugin());
    }

    @Test
    void aceptaLimitesDecimalesEnKb() {
        String json = JSON.replace("\"limitePequenoKB\": 10", "\"limitePequenoKB\": 0.5");
        assertEquals(512L, ConfiguracionSistema.desdeTexto(json).limitePequenoBytes());
    }

    @Test
    void leeUnArchivo() throws IOException {
        Path archivo = Files.writeString(tmp.resolve("c.json"), JSON);
        assertEquals("p.B", ConfiguracionSistema.cargar(archivo).pluginMediano());
    }

    @Test
    void archivoInexistenteLanzaExcepcion() {
        assertThrows(ConfiguracionInvalidaException.class,
                () -> ConfiguracionSistema.cargar(tmp.resolve("no-existe.json")));
    }

    @Test
    void jsonMalFormadoLanzaExcepcion() {
        assertThrows(ConfiguracionInvalidaException.class, () -> ConfiguracionSistema.desdeTexto("{ no es json"));
    }

    @Test
    void faltaUnCampoLanzaExcepcion() {
        String sinGrande = JSON.replace(", \"grande\": \"p.C\"", "");
        ConfiguracionInvalidaException e = assertThrows(ConfiguracionInvalidaException.class,
                () -> ConfiguracionSistema.desdeTexto(sinGrande));
        assertEquals(true, e.getMessage().contains("grande"));
        assertThrows(ConfiguracionInvalidaException.class, () -> ConfiguracionSistema.desdeTexto("[]"));
        assertThrows(ConfiguracionInvalidaException.class, () -> ConfiguracionSistema.desdeTexto("{}"));
    }

    @Test
    void limitesIncoherentesLanzanExcepcion() {
        String invertidos = JSON.replace("\"limitePequenoKB\": 10", "\"limitePequenoKB\": 2000");
        assertThrows(ConfiguracionInvalidaException.class, () -> ConfiguracionSistema.desdeTexto(invertidos));
        String latenciaCero = JSON.replace("\"limiteMs\": 500", "\"limiteMs\": 0");
        assertThrows(ConfiguracionInvalidaException.class, () -> ConfiguracionSistema.desdeTexto(latenciaCero));
    }
}
