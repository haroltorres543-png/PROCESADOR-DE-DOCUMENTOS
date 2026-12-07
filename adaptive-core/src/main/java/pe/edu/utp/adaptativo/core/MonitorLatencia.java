package pe.edu.utp.adaptativo.core;

/** Monitor de la métrica 2: recuerda cuánto tardó el último análisis. */
public class MonitorLatencia {

    private long ultimaMs;

    /** @return milisegundos del último análisis (0 si todavía no hubo ninguno) */
    public long ultimaMs() {
        return ultimaMs;
    }

    /**
     * Registra la latencia de un análisis recién terminado.
     *
     * @param milisegundos duración en milisegundos (no negativa)
     */
    public void registrar(long milisegundos) {
        if (milisegundos < 0) {
            throw new IllegalArgumentException("La latencia no puede ser negativa");
        }
        this.ultimaMs = milisegundos;
    }
}
