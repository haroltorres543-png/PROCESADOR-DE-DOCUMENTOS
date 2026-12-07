package pe.edu.utp.adaptativo.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Límites de la regla: 10 KB y 1 MB (1 KB = 1024 bytes). */
class ReglaPorTamanoTest {

    private final ReglaPorTamano regla = new ReglaPorTamano("A", "B", "C");
    private static final long DIEZ_KB = 10 * 1024L;
    private static final long UN_MB = 1024L * 1024L;

    @Test
    void archivoVacioUsaElPluginPequeno() {
        assertEquals("A", regla.elegir(0).clasePlugin());
    }

    @Test
    void justoDebajoDeDiezKbUsaElPequeno() {
        assertEquals("A", regla.elegir(DIEZ_KB - 1).clasePlugin());
    }

    @Test
    void exactamenteDiezKbUsaElMediano() {
        assertEquals("B", regla.elegir(DIEZ_KB).clasePlugin());
    }

    @Test
    void exactamenteUnMbUsaElMediano() {
        assertEquals("B", regla.elegir(UN_MB).clasePlugin());
    }

    @Test
    void justoSobreUnMbUsaElGrande() {
        assertEquals("C", regla.elegir(UN_MB + 1).clasePlugin());
    }

    @Test
    void elMotivoExplicaLaDecision() {
        String motivo = regla.elegir(UN_MB + 1).motivo();
        assertTrue(motivo.startsWith("Archivo grande"));
    }

    @Test
    void tamanoNegativoEsInvalido() {
        assertThrows(IllegalArgumentException.class, () -> regla.elegir(-1));
    }

    @Test
    void limitesIncoherentesSonInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> new ReglaPorTamano(100, 100, "A", "B", "C"));
        assertThrows(IllegalArgumentException.class, () -> new ReglaPorTamano(0, 100, "A", "B", "C"));
    }

    @Test
    void nombresVaciosSonInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> new ReglaPorTamano("A", " ", "C"));
        assertThrows(IllegalArgumentException.class, () -> new ReglaPorTamano(null, "B", "C"));
    }
}
