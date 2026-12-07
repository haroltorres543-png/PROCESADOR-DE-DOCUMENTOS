package pe.edu.utp.adaptativo.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

/** Regla 2: la latencia alta lleva al plugin ligero. */
class ReglaPorLatenciaTest {

    private final ReglaPorLatencia regla = new ReglaPorLatencia(500, "ligero");

    @Test
    void sinLatenciaNoOpina() {
        assertTrue(regla.evaluar(new Metricas(1_000_000, 0)).isEmpty());
    }

    @Test
    void enElLimiteExactoNoOpina() {
        assertTrue(regla.evaluar(new Metricas(10, 500)).isEmpty());
    }

    @Test
    void sobreElLimiteElegiElPluginLigero() {
        Optional<Decision> decision = regla.evaluar(new Metricas(10, 501));
        assertEquals("ligero", decision.orElseThrow().clasePlugin());
        assertTrue(decision.orElseThrow().motivo().startsWith("Latencia alta"));
    }

    @Test
    void datosInvalidosLanzanExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new ReglaPorLatencia(0, "x"));
        assertThrows(IllegalArgumentException.class, () -> new ReglaPorLatencia(10, " "));
        assertThrows(IllegalArgumentException.class, () -> new Metricas(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Metricas(0, -1));
        assertThrows(IllegalArgumentException.class, () -> new MonitorLatencia().registrar(-5));
    }

    @Test
    void laReglaPorTamanoSiempreDecide() {
        ReglaPorTamano porTamano = new ReglaPorTamano("A", "B", "C");
        assertEquals("A", porTamano.evaluar(new Metricas(5, 999_999)).orElseThrow().clasePlugin());
    }
}
