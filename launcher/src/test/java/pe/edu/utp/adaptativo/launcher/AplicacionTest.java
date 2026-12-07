package pe.edu.utp.adaptativo.launcher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pe.edu.utp.adaptativo.core.ConfiguracionSistema;
import pe.edu.utp.adaptativo.core.Ejecucion;
import pe.edu.utp.adaptativo.persistence.ConfiguracionBd;
import pe.edu.utp.adaptativo.persistence.RegistroJdbc;

/** Escenarios y órdenes de consola, con todos los módulos reales (incluido Scala) y H2 en memoria. */
class AplicacionTest {

    @TempDir
    Path tmp;

    private final RegistroJdbc registro = new RegistroJdbc(
            new ConfiguracionBd("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", ""));
    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private final Aplicacion app = new Aplicacion(registro, Ensamblador.configuracionPorDefecto(),
            new PrintStream(bytes, true, StandardCharsets.UTF_8));

    private String salida() {
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private List<String> pluginsGuardados() {
        return registro.listar().stream().map(Ejecucion::plugin).toList();
    }

    // ---- Escenarios ----

    @Test
    void sinArgumentosEjecutaElEscenario1() {
        assertEquals(0, app.ejecutar());
        assertTrue(salida().contains("Escenario 1"));
        assertEquals(List.of("AnalizadorCompleto"), pluginsGuardados());
    }

    @Test
    void elEscenario2UsaLosTresPlugins() {
        assertEquals(0, app.ejecutar("escenario", "2"));
        assertEquals(List.of("AnalizadorCompleto", "AnalizadorPorLineas", "AnalizadorRapido"), pluginsGuardados());
    }

    @Test
    void elEscenario3CambiaDePluginPorLatencia() {
        assertEquals(0, app.ejecutar("escenario", "3"));
        assertEquals(List.of("AnalizadorPorLineas", "AnalizadorRapido"), pluginsGuardados());
        assertTrue(registro.listar().get(1).motivo().startsWith("Latencia alta"));
        assertEquals(800L, registro.listar().get(0).latenciaMs());
        assertTrue(salida().contains("Escenario 3"));
    }

    @Test
    void todosEjecutaLosTresEscenarios() {
        assertEquals(0, app.ejecutar("escenario", "todos"));
        assertEquals(6, registro.listar().size());
    }

    @Test
    void unEscenarioInexistenteDaError() {
        assertEquals(1, app.ejecutar("escenario", "9"));
        assertTrue(salida().contains("no existe"));
        assertEquals(1, app.ejecutar("escenario"));
    }

    // ---- Analizar archivos ----

    @Test
    void analizaUnArchivoConLaOrdenAnalizar() throws IOException {
        Path archivo = Files.writeString(tmp.resolve("a.txt"), "hola mundo hola\n");
        assertEquals(0, app.ejecutar("analizar", archivo.toString()));
        assertTrue(salida().contains("3 palabras, 1 líneas"));
        assertEquals(List.of("AnalizadorCompleto"), pluginsGuardados());
    }

    @Test
    void tambienBastaConLaRuta() throws IOException {
        Path archivo = Files.writeString(tmp.resolve("b.txt"), "uno dos\n");
        assertEquals(0, app.ejecutar(archivo.toString()));
        assertEquals(1, registro.listar().size());
    }

    @Test
    void unArchivoInexistenteMuestraUnMensajeClaro() {
        assertEquals(1, app.ejecutar("analizar", tmp.resolve("no-existe.txt").toString()));
        assertTrue(salida().contains("No existe el archivo"));
        assertTrue(registro.listar().isEmpty());
    }

    // ---- CRUD por consola ----

    @Test
    void listaElHistorial() {
        app.ejecutar("escenario", "2");
        bytes.reset();
        assertEquals(0, app.ejecutar("historial", "listar"));
        assertTrue(salida().contains("PLUGIN"));
        assertTrue(salida().contains("AnalizadorRapido"));
        bytes.reset();
        assertEquals(0, app.ejecutar("historial"));
        assertTrue(salida().contains("AnalizadorCompleto"));
    }

    @Test
    void unHistorialVacioLoDice() {
        assertEquals(0, app.ejecutar("historial", "listar"));
        assertTrue(salida().contains("vacío"));
    }

    @Test
    void muestraUnaEjecucion() {
        app.ejecutar("escenario", "1");
        long id = registro.listar().get(0).id();
        bytes.reset();
        assertEquals(0, app.ejecutar("historial", "ver", String.valueOf(id)));
        assertTrue(salida().contains("Registro  : #" + id));
        assertEquals(1, app.ejecutar("historial", "ver", "999"));
    }

    @Test
    void actualizaElMotivo() {
        app.ejecutar("escenario", "1");
        long id = registro.listar().get(0).id();
        assertEquals(0, app.ejecutar("historial", "actualizar", String.valueOf(id), "motivo", "nuevo", "claro"));
        assertEquals("motivo nuevo claro", registro.buscar(id).orElseThrow().motivo());
        assertEquals(1, app.ejecutar("historial", "actualizar", "999", "algo"));
        assertEquals(1, app.ejecutar("historial", "actualizar", String.valueOf(id)));
    }

    @Test
    void eliminaUnaEjecucion() {
        app.ejecutar("escenario", "2");
        long id = registro.listar().get(1).id();
        assertEquals(0, app.ejecutar("historial", "eliminar", String.valueOf(id)));
        assertEquals(2, registro.listar().size());
        assertTrue(registro.buscar(id).isEmpty());
        assertEquals(1, app.ejecutar("historial", "eliminar", String.valueOf(id)));
    }

    @Test
    void limpiaTodoElHistorial() {
        app.ejecutar("escenario", "2");
        bytes.reset();
        assertEquals(0, app.ejecutar("historial", "limpiar"));
        assertTrue(salida().contains("Se eliminaron 3"));
        assertTrue(registro.listar().isEmpty());
    }

    @Test
    void unIdQueNoEsNumeroDaUnMensajeClaro() {
        assertEquals(1, app.ejecutar("historial", "ver", "abc"));
        assertTrue(salida().contains("debe ser un número"));
    }

    @Test
    void unaAccionDeHistorialDesconocidaMuestraElUso() {
        assertEquals(1, app.ejecutar("historial", "inventada"));
        assertTrue(salida().contains("Uso:"));
    }

    // ---- Ayuda y configuración ----

    @Test
    void laAyudaListaLasOrdenes() {
        assertEquals(0, app.ejecutar("ayuda"));
        assertTrue(salida().contains("historial eliminar"));
        bytes.reset();
        assertEquals(1, app.ejecutar("una", "orden", "rara"));
        assertFalse(salida().isEmpty());
    }

    @Test
    void elJsonDelProyectoCoincideConLaConfiguracionPorDefecto() {
        ConfiguracionSistema deArchivo = ConfiguracionSistema.cargar(Path.of("..", "config", "adaptativo.json"));
        assertEquals(Ensamblador.configuracionPorDefecto(), deArchivo);
    }
}
