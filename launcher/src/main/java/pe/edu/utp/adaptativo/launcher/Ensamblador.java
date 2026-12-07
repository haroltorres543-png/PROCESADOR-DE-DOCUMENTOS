package pe.edu.utp.adaptativo.launcher;

import pe.edu.utp.adaptativo.core.CargadorPlugins;
import pe.edu.utp.adaptativo.core.MonitorTamano;
import pe.edu.utp.adaptativo.core.RegistroEjecuciones;
import pe.edu.utp.adaptativo.core.ReglaPorTamano;
import pe.edu.utp.adaptativo.core.SistemaAdaptativo;

/**
 * Junta todas las piezas. El launcher es el único módulo que conoce los plugins concretos:
 * aquí se indican sus nombres, y el núcleo los crea por Reflection.
 */
public final class Ensamblador {

    /** Plugin A (Java): archivos de menos de 10 KB. */
    public static final String PLUGIN_A = "pe.edu.utp.adaptativo.pluginsjava.AnalizadorCompleto";
    /** Plugin B (Java): archivos de 10 KB a 1 MB. */
    public static final String PLUGIN_B = "pe.edu.utp.adaptativo.pluginsjava.AnalizadorPorLineas";
    /** Plugin C (Scala): archivos de más de 1 MB. */
    public static final String PLUGIN_C = "pe.edu.utp.adaptativo.pluginscala.AnalizadorRapido";

    private Ensamblador() {
    }

    /**
     * Crea el sistema adaptativo con la regla por tamaño y el historial indicado.
     *
     * @param registro dónde guardar el historial
     * @return el sistema listo para usar
     */
    public static SistemaAdaptativo crear(RegistroEjecuciones registro) {
        return new SistemaAdaptativo(
                new MonitorTamano(),
                new ReglaPorTamano(PLUGIN_A, PLUGIN_B, PLUGIN_C),
                new CargadorPlugins(),
                registro);
    }
}
