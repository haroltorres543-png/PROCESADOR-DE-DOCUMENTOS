package pe.edu.utp.adaptativo.launcher;

import java.util.function.LongSupplier;

import pe.edu.utp.adaptativo.core.CargadorPlugins;
import pe.edu.utp.adaptativo.core.ConfiguracionSistema;
import pe.edu.utp.adaptativo.core.MonitorLatencia;
import pe.edu.utp.adaptativo.core.MonitorTamano;
import pe.edu.utp.adaptativo.core.RegistroEjecuciones;
import pe.edu.utp.adaptativo.core.SistemaAdaptativo;
import pe.edu.utp.adaptativo.core.Tamanos;

/**
 * Junta todas las piezas. El launcher es el único módulo que conoce los plugins concretos:
 * aquí se indican sus nombres por defecto (el archivo {@code config/adaptativo.json} puede
 * reemplazarlos), y el núcleo los crea por Reflection.
 */
public final class Ensamblador {

    /** Plugin A (Java): archivos de menos de 10 KB. */
    public static final String PLUGIN_A = "pe.edu.utp.adaptativo.pluginsjava.AnalizadorCompleto";
    /** Plugin B (Java): archivos de 10 KB a 1 MB. */
    public static final String PLUGIN_B = "pe.edu.utp.adaptativo.pluginsjava.AnalizadorPorLineas";
    /** Plugin C (Scala): archivos de más de 1 MB, o cuando la latencia es alta. */
    public static final String PLUGIN_C = "pe.edu.utp.adaptativo.pluginscala.AnalizadorRapido";

    /** Límite de latencia por defecto, en milisegundos. */
    public static final long LIMITE_LATENCIA_MS = 500;

    private Ensamblador() {
    }

    /** @return la configuración que se usa si no existe {@code config/adaptativo.json} */
    public static ConfiguracionSistema configuracionPorDefecto() {
        return new ConfiguracionSistema(PLUGIN_A, PLUGIN_B, PLUGIN_C,
                10 * Tamanos.KB, Tamanos.MB, LIMITE_LATENCIA_MS);
    }

    /**
     * Crea el sistema con la configuración por defecto y el reloj real.
     *
     * @param registro dónde guardar el historial
     * @return el sistema listo para usar
     */
    public static SistemaAdaptativo crear(RegistroEjecuciones registro) {
        return crear(registro, configuracionPorDefecto());
    }

    /**
     * Crea el sistema con una configuración y el reloj real.
     *
     * @param registro      dónde guardar el historial
     * @param configuracion plugins y límites
     * @return el sistema listo para usar
     */
    public static SistemaAdaptativo crear(RegistroEjecuciones registro, ConfiguracionSistema configuracion) {
        return crear(registro, configuracion, System::nanoTime);
    }

    /**
     * Crea el sistema con una configuración y un reloj (que se puede simular).
     *
     * @param registro      dónde guardar el historial
     * @param configuracion plugins y límites
     * @param reloj         fuente de tiempo en nanosegundos
     * @return el sistema listo para usar
     */
    public static SistemaAdaptativo crear(RegistroEjecuciones registro, ConfiguracionSistema configuracion,
                                          LongSupplier reloj) {
        return new SistemaAdaptativo(new MonitorTamano(), new MonitorLatencia(),
                configuracion.reglas(), new CargadorPlugins(), registro, reloj);
    }
}
