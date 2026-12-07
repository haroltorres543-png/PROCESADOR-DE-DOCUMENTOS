package pe.edu.utp.adaptativo.core;

import java.util.Optional;

/**
 * Regla 2: si el análisis anterior tardó más del límite, se pasa al plugin ligero
 * (el sistema está lento o sobrecargado). Si no, no opina y decide la regla por tamaño.
 */
public final class ReglaPorLatencia implements Regla {

    private final long limiteMs;
    private final String pluginLigero;

    /**
     * @param limiteMs     latencia máxima tolerada, en milisegundos (mayor que 0)
     * @param pluginLigero clase del plugin que se usa cuando se supera el límite
     */
    public ReglaPorLatencia(long limiteMs, String pluginLigero) {
        if (limiteMs <= 0) {
            throw new IllegalArgumentException("El límite de latencia debe ser mayor que 0");
        }
        if (pluginLigero == null || pluginLigero.isBlank()) {
            throw new IllegalArgumentException("El nombre del plugin no puede estar vacío");
        }
        this.limiteMs = limiteMs;
        this.pluginLigero = pluginLigero;
    }

    @Override
    public Optional<Decision> evaluar(Metricas metricas) {
        if (metricas.latenciaUltimaMs() > limiteMs) {
            return Optional.of(new Decision(pluginLigero,
                    "Latencia alta (" + metricas.latenciaUltimaMs() + " ms > " + limiteMs
                            + " ms): se usa el plugin ligero"));
        }
        return Optional.empty();
    }
}
