package pe.edu.utp.adaptativo.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import pe.edu.utp.adaptativo.core.Ejecucion;

/** Guardar y listar el historial con JDBC (H2 en memoria). */
class RegistroJdbcTest {

    private RegistroJdbc nuevoRegistro() {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        return new RegistroJdbc(new ConfiguracionBd(url, "sa", ""));
    }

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
}
