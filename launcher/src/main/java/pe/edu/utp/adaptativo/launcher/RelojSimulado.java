package pe.edu.utp.adaptativo.launcher;

import java.util.function.LongSupplier;

/**
 * Reloj falso para el escenario 3: cada vez que se consulta, avanza un paso fijo.
 * Así dos lecturas seguidas (inicio y fin de un análisis) miden siempre la misma duración.
 */
final class RelojSimulado implements LongSupplier {

    private static final long NANOS_POR_MS = 1_000_000L;

    private final long pasoNanos;
    private long ahoraNanos;

    /** @param pasoMs milisegundos que "tarda" cada análisis */
    RelojSimulado(long pasoMs) {
        this.pasoNanos = pasoMs * NANOS_POR_MS;
    }

    @Override
    public long getAsLong() {
        long actual = ahoraNanos;
        ahoraNanos += pasoNanos;
        return actual;
    }
}
