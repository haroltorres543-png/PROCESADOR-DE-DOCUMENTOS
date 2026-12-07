package pe.edu.utp.adaptativo.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EjecucionTest {

    private final Ejecucion base = Ejecucion.nueva("a.txt", 10, "P", "motivo", 3, 1, "x", 7);

    @Test
    void laCopiaConIdConservaElResto() {
        Ejecucion copia = base.conId(5);
        assertEquals(5L, copia.id());
        assertEquals(base.latenciaMs(), copia.latenciaMs());
        assertEquals(base.archivo(), copia.archivo());
    }

    @Test
    void laCopiaConMotivoCambiaSoloElMotivo() {
        Ejecucion copia = base.conMotivo("otro");
        assertEquals("otro", copia.motivo());
        assertEquals(base.plugin(), copia.plugin());
    }

    @Test
    void sinLatenciaQuedaEnCero() {
        assertEquals(0L, Ejecucion.nueva("a.txt", 1, "P", "m", 1, 1, null).latenciaMs());
        assertTrue(Ejecucion.nueva("a.txt", 1, "P", "m", 1, 1, null).frecuente().isEmpty());
    }

    @Test
    void datosInvalidosLanzanExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> Ejecucion.nueva("a", 1, "P", "m", 1, 1, null, -1));
        assertThrows(NullPointerException.class, () -> Ejecucion.nueva(null, 1, "P", "m", 1, 1, null));
    }
}
