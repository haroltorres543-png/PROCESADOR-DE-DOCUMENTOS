package pe.edu.utp.adaptativo.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import pe.edu.utp.adaptativo.core.Ejecucion;

/** CRUD del historial con JDBC (H2 en memoria). */
class RegistroJdbcTest {

    private static ConfiguracionBd base() {
        return new ConfiguracionBd("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
    }

    private RegistroJdbc nuevoRegistro() {
        return new RegistroJdbc(base());
    }

    private static Ejecucion ejemplo(String archivo) {
        return Ejecucion.nueva(archivo, 100, "AnalizadorCompleto", "pequeño", 10, 2, "hola", 12);
    }

    // ---- Create y Read ----

    @Test
    void unaBaseNuevaNoTieneEjecuciones() {
        assertTrue(nuevoRegistro().listar().isEmpty());
    }

    @Test
    void guardaYListaEnOrden() {
        RegistroJdbc registro = nuevoRegistro();
        registro.guardar(Ejecucion.nueva("a.txt", 100, "AnalizadorCompleto", "pequeño", 10, 2, "hola"));
        registro.guardar(Ejecucion.nueva("b.txt", 5_000_000, "AnalizadorRapido", "grande", 900, 50, null));

        List<Ejecucion> lista = registro.listar();
        assertEquals(2, lista.size());

        Ejecucion primera = lista.get(0);
        assertNotNull(primera.id());
        assertEquals("a.txt", primera.archivo());
        assertEquals("AnalizadorCompleto", primera.plugin());
        assertEquals(10L, primera.palabras());
        assertEquals("hola", primera.palabraFrecuente());

        Ejecucion segunda = lista.get(1);
        assertEquals(5_000_000L, segunda.tamanoBytes());
        assertTrue(segunda.frecuente().isEmpty());
        assertTrue(segunda.id() > primera.id());
    }

    @Test
    void conservaLaFechaYHora() {
        RegistroJdbc registro = nuevoRegistro();
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 6, 10, 30, 15);
        registro.guardar(new Ejecucion(null, fecha, "c.txt", 1, "P", "m", 1, 1, null));
        assertEquals(fecha, registro.listar().get(0).fechaHora());
    }

    @Test
    void guardarDevuelveElIdAsignado() {
        RegistroJdbc registro = nuevoRegistro();
        long id1 = registro.guardar(ejemplo("a.txt"));
        long id2 = registro.guardar(ejemplo("b.txt"));
        assertTrue(id2 > id1);
        assertEquals(id1, registro.listar().get(0).id());
    }

    @Test
    void laLatenciaSePersiste() {
        RegistroJdbc registro = nuevoRegistro();
        long id = registro.guardar(ejemplo("a.txt"));
        assertEquals(12L, registro.buscar(id).orElseThrow().latenciaMs());
    }

    @Test
    void buscaPorId() {
        RegistroJdbc registro = nuevoRegistro();
        long id = registro.guardar(ejemplo("a.txt"));
        Ejecucion e = registro.buscar(id).orElseThrow();
        assertEquals("a.txt", e.archivo());
        assertEquals(id, e.id());
    }

    @Test
    void buscarUnIdInexistenteDevuelveVacio() {
        assertTrue(nuevoRegistro().buscar(999).isEmpty());
    }

    // ---- Update ----

    @Test
    void actualizaLosDatosDeUnRegistro() {
        RegistroJdbc registro = nuevoRegistro();
        long id = registro.guardar(ejemplo("a.txt"));

        Ejecucion cambiada = registro.buscar(id).orElseThrow().conMotivo("motivo corregido");
        assertTrue(registro.actualizar(cambiada));

        assertEquals("motivo corregido", registro.buscar(id).orElseThrow().motivo());
        assertEquals(1, registro.listar().size());
    }

    @Test
    void actualizarUnIdInexistenteDevuelveFalse() {
        assertFalse(nuevoRegistro().actualizar(ejemplo("a.txt").conId(999)));
    }

    @Test
    void actualizarSinIdLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> nuevoRegistro().actualizar(ejemplo("a.txt")));
    }

    // ---- Delete ----

    @Test
    void eliminaUnRegistro() {
        RegistroJdbc registro = nuevoRegistro();
        long id = registro.guardar(ejemplo("a.txt"));
        long otro = registro.guardar(ejemplo("b.txt"));

        assertTrue(registro.eliminar(id));
        assertTrue(registro.buscar(id).isEmpty());
        assertTrue(registro.buscar(otro).isPresent());
        assertFalse(registro.eliminar(id));
    }

    @Test
    void eliminaTodoElHistorial() {
        RegistroJdbc registro = nuevoRegistro();
        registro.guardar(ejemplo("a.txt"));
        registro.guardar(ejemplo("b.txt"));
        registro.guardar(ejemplo("c.txt"));

        assertEquals(3, registro.eliminarTodo());
        assertTrue(registro.listar().isEmpty());
        assertEquals(0, registro.eliminarTodo());
    }

    // ---- Bases creadas con la versión anterior ----

    @Test
    void unaBaseAntiguaSinLatenciaSeActualizaSola() throws SQLException {
        ConfiguracionBd config = base();
        try (Connection c = DriverManager.getConnection(config.url(), config.usuario(), config.clave());
             Statement s = c.createStatement()) {
            s.execute("""
                    CREATE TABLE ejecuciones (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        archivo VARCHAR(500) NOT NULL, tamano_bytes BIGINT NOT NULL,
                        plugin VARCHAR(200) NOT NULL, motivo VARCHAR(500),
                        palabras INT NOT NULL, lineas INT NOT NULL, palabra_frecuente VARCHAR(200))""");
            s.execute("INSERT INTO ejecuciones (archivo, tamano_bytes, plugin, motivo, palabras, lineas) "
                    + "VALUES ('vieja.txt', 5, 'P', 'm', 1, 1)");
        }

        RegistroJdbc registro = new RegistroJdbc(config);
        assertEquals(0L, registro.listar().get(0).latenciaMs());
        long id = registro.guardar(ejemplo("nueva.txt"));
        assertEquals(12L, registro.buscar(id).orElseThrow().latenciaMs());
    }
}
