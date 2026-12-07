package pe.edu.utp.adaptativo.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** El lector de JSON propio. */
class MiniJsonTest {

    @Test
    void leeObjetosAnidados() {
        Object valor = MiniJson.parsear(" { \"a\": { \"b\": \"x\" }, \"c\": [1, 2, 3] } ");
        assertEquals(Map.of("a", Map.of("b", "x"), "c", List.of(1L, 2L, 3L)), valor);
    }

    @Test
    void leeNumerosBooleanosYNull() {
        assertEquals(42L, MiniJson.parsear("42"));
        assertEquals(-7L, MiniJson.parsear("-7"));
        assertEquals(2.5, MiniJson.parsear("2.5"));
        assertEquals(1000.0, MiniJson.parsear("1e3"));
        assertEquals(Boolean.TRUE, MiniJson.parsear("true"));
        assertEquals(Boolean.FALSE, MiniJson.parsear("false"));
        assertEquals(null, MiniJson.parsear("null"));
    }

    @Test
    void leeCadenasConEscapes() {
        assertEquals("línea\n\"cita\"\tñ", MiniJson.parsear("\"línea\\n\\\"cita\\\"\\t\\u00f1\""));
    }

    @Test
    void leeObjetoYListaVacios() {
        assertEquals(Map.of(), MiniJson.parsear("{}"));
        assertEquals(List.of(), MiniJson.parsear("[ ]"));
    }

    @Test
    void textoMalFormadoLanzaExcepcion() {
        for (String malo : new String[] {"", "{", "{\"a\":}", "{a: 1}", "[1,", "\"abierta", "{\"a\":1} basura",
                "tru", "01x", "{\"a\" 1}", "[1 2]", "\"\\q\""}) {
            assertThrows(JsonInvalidoException.class, () -> MiniJson.parsear(malo));
        }
    }

    @Test
    void elErrorIndicaLaPosicion() {
        JsonInvalidoException e = assertThrows(JsonInvalidoException.class, () -> MiniJson.parsear("{\"a\": ?}"));
        assertTrue(e.getMessage().contains("posición"));
    }
}
