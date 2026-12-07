package pe.edu.utp.adaptativo.core;

import java.util.Optional;

/**
 * Regla de adaptación: elige el plugin según el tamaño del archivo.
 *
 * <ul>
 *   <li>menos del primer límite (10 KB por defecto) → plugin pequeño</li>
 *   <li>desde el primer límite hasta el segundo inclusive (1 MB) → plugin mediano</li>
 *   <li>más del segundo límite → plugin grande</li>
 * </ul>
 *
 * <p>La regla no conoce clases concretas: recibe los nombres de los plugins por el constructor.</p>
 */
public final class ReglaPorTamano implements Regla {

    private final long limitePequeno;
    private final long limiteMediano;
    private final String pluginPequeno;
    private final String pluginMediano;
    private final String pluginGrande;

    /**
     * Regla con los límites por defecto (10 KB y 1 MB).
     *
     * @param pluginPequeno clase del plugin para archivos pequeños
     * @param pluginMediano clase del plugin para archivos medianos
     * @param pluginGrande  clase del plugin para archivos grandes
     */
    public ReglaPorTamano(String pluginPequeno, String pluginMediano, String pluginGrande) {
        this(10 * Tamanos.KB, Tamanos.MB, pluginPequeno, pluginMediano, pluginGrande);
    }

    /**
     * Regla con límites propios.
     *
     * @param limitePequeno limite en bytes entre pequeño y mediano (exclusivo para el pequeño)
     * @param limiteMediano límite en bytes entre mediano y grande (inclusivo para el mediano)
     * @param pluginPequeno clase del plugin para archivos pequeños
     * @param pluginMediano clase del plugin para archivos medianos
     * @param pluginGrande  clase del plugin para archivos grandes
     */
    public ReglaPorTamano(long limitePequeno, long limiteMediano,
                          String pluginPequeno, String pluginMediano, String pluginGrande) {
        if (limitePequeno <= 0 || limitePequeno >= limiteMediano) {
            throw new IllegalArgumentException("Se exige 0 < limitePequeno < limiteMediano");
        }
        this.limitePequeno = limitePequeno;
        this.limiteMediano = limiteMediano;
        this.pluginPequeno = nombreValido(pluginPequeno);
        this.pluginMediano = nombreValido(pluginMediano);
        this.pluginGrande = nombreValido(pluginGrande);
    }

    private static String nombreValido(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del plugin no puede estar vacío");
        }
        return nombre;
    }

    /** Regla 1: siempre decide, según la métrica de tamaño. */
    @Override
    public Optional<Decision> evaluar(Metricas metricas) {
        return Optional.of(elegir(metricas.tamanoBytes()));
    }

    /**
     * Elige el plugin para un tamaño.
     *
     * @param bytes tamaño del archivo en bytes
     * @return la decisión (clase del plugin y motivo)
     */
    public Decision elegir(long bytes) {
        if (bytes < 0) {
            throw new IllegalArgumentException("El tamaño no puede ser negativo: " + bytes);
        }
        String tamano = Tamanos.legible(bytes);
        if (bytes < limitePequeno) {
            return new Decision(pluginPequeno,
                    "Archivo pequeño (" + tamano + " < " + Tamanos.legible(limitePequeno) + ")");
        }
        if (bytes <= limiteMediano) {
            return new Decision(pluginMediano,
                    "Archivo mediano (" + tamano + ", entre " + Tamanos.legible(limitePequeno)
                            + " y " + Tamanos.legible(limiteMediano) + ")");
        }
        return new Decision(pluginGrande,
                "Archivo grande (" + tamano + " > " + Tamanos.legible(limiteMediano) + ")");
    }
}
