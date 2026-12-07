package pe.edu.utp.adaptativo.core;

/**
 * Las dos métricas que mide el monitor antes de decidir.
 *
 * @param tamanoBytes       métrica 1: tamaño del archivo en bytes
 * @param latenciaUltimaMs  métrica 2: milisegundos que tardó el análisis anterior (0 si aún no hubo)
 */
public record Metricas(long tamanoBytes, long latenciaUltimaMs) {

    public Metricas {
        if (tamanoBytes < 0 || latenciaUltimaMs < 0) {
            throw new IllegalArgumentException("Las métricas no pueden ser negativas");
        }
    }
}
