package pe.edu.utp.adaptativo.core;

import java.util.Optional;

/**
 * Regla de adaptación: mira las métricas y decide qué plugin usar, o no opina.
 *
 * <p>El sistema consulta las reglas en orden y usa la primera que devuelve una decisión.</p>
 */
@FunctionalInterface
public interface Regla {

    /**
     * Evalúa las métricas.
     *
     * @param metricas valores medidos por el monitor
     * @return la decisión, o vacío si esta regla no aplica
     */
    Optional<Decision> evaluar(Metricas metricas);
}
