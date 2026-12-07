package pe.edu.utp.adaptativo.core;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Registro de una ejecución: qué archivo se analizó, qué plugin se usó, por qué y con qué resultado.
 *
 * @param id               identificador en la base de datos ({@code null} si aún no se guardó)
 * @param fechaHora        momento de la ejecución
 * @param archivo          ruta del archivo analizado
 * @param tamanoBytes      tamaño del archivo (métrica 1)
 * @param plugin           nombre del plugin usado
 * @param motivo           motivo de la decisión de la regla
 * @param palabras         palabras contadas
 * @param lineas           líneas contadas
 * @param palabraFrecuente palabra más frecuente ({@code null} si el plugin no la calcula)
 * @param latenciaMs       milisegundos que tardó el análisis (métrica 2)
 */
public record Ejecucion(Long id, LocalDateTime fechaHora, String archivo, long tamanoBytes,
                        String plugin, String motivo, long palabras, long lineas,
                        String palabraFrecuente, long latenciaMs) {

    public Ejecucion {
        Objects.requireNonNull(fechaHora, "fechaHora");
        Objects.requireNonNull(archivo, "archivo");
        Objects.requireNonNull(plugin, "plugin");
        Objects.requireNonNull(motivo, "motivo");
        if (latenciaMs < 0) {
            throw new IllegalArgumentException("La latencia no puede ser negativa");
        }
    }

    /** Constructor sin latencia (queda en 0). */
    public Ejecucion(Long id, LocalDateTime fechaHora, String archivo, long tamanoBytes,
                     String plugin, String motivo, long palabras, long lineas,
                     String palabraFrecuente) {
        this(id, fechaHora, archivo, tamanoBytes, plugin, motivo, palabras, lineas, palabraFrecuente, 0);
    }

    /**
     * Crea una ejecución nueva (sin id) con la fecha y hora actuales.
     *
     * @param archivo          ruta del archivo
     * @param tamanoBytes      tamaño en bytes
     * @param plugin           nombre del plugin
     * @param motivo           motivo de la decisión
     * @param palabras         palabras contadas
     * @param lineas           líneas contadas
     * @param palabraFrecuente palabra más frecuente o {@code null}
     * @param latenciaMs       duración del análisis en milisegundos
     * @return la ejecución
     */
    public static Ejecucion nueva(String archivo, long tamanoBytes, String plugin, String motivo,
                                  long palabras, long lineas, String palabraFrecuente, long latenciaMs) {
        return new Ejecucion(null, LocalDateTime.now(), archivo, tamanoBytes, plugin, motivo,
                palabras, lineas, palabraFrecuente, latenciaMs);
    }

    /** Igual que {@link #nueva(String, long, String, String, long, long, String, long)} con latencia 0. */
    public static Ejecucion nueva(String archivo, long tamanoBytes, String plugin, String motivo,
                                  long palabras, long lineas, String palabraFrecuente) {
        return nueva(archivo, tamanoBytes, plugin, motivo, palabras, lineas, palabraFrecuente, 0);
    }

    /**
     * Copia de esta ejecución con otro id.
     *
     * @param nuevoId identificador asignado por la base de datos
     * @return la copia
     */
    public Ejecucion conId(long nuevoId) {
        return new Ejecucion(nuevoId, fechaHora, archivo, tamanoBytes, plugin, motivo,
                palabras, lineas, palabraFrecuente, latenciaMs);
    }

    /**
     * Copia de esta ejecución con otro motivo.
     *
     * @param nuevoMotivo el motivo nuevo
     * @return la copia
     */
    public Ejecucion conMotivo(String nuevoMotivo) {
        return new Ejecucion(id, fechaHora, archivo, tamanoBytes, plugin, nuevoMotivo,
                palabras, lineas, palabraFrecuente, latenciaMs);
    }

    /** @return la palabra más frecuente, si el plugin la calculó */
    public Optional<String> frecuente() {
        return Optional.ofNullable(palabraFrecuente);
    }
}
