package pe.edu.utp.adaptativo.launcher;

import java.io.PrintStream;
import java.util.List;

import pe.edu.utp.adaptativo.core.Ejecucion;
import pe.edu.utp.adaptativo.core.Tamanos;

/** Formato de salida por consola. */
final class Informe {

    private Informe() {
    }

    /** Muestra el detalle de una ejecución. */
    static void detalle(PrintStream salida, Ejecucion e) {
        if (e.id() != null) {
            salida.println("Registro  : #" + e.id());
        }
        salida.println("Archivo   : " + e.archivo());
        salida.println("Tamaño    : " + Tamanos.legible(e.tamanoBytes()) + " (" + e.tamanoBytes() + " bytes)");
        salida.println("Decisión  : " + e.motivo());
        salida.println("Plugin    : " + e.plugin());
        salida.println("Latencia  : " + e.latenciaMs() + " ms");
        salida.println("Resultado : " + e.palabras() + " palabras, " + e.lineas() + " líneas"
                + e.frecuente().map(p -> ", palabra más frecuente: \"" + p + "\"").orElse(""));
    }

    /** Muestra el historial como tabla. */
    static void tabla(PrintStream salida, List<Ejecucion> ejecuciones) {
        if (ejecuciones.isEmpty()) {
            salida.println("El historial está vacío.");
            return;
        }
        salida.printf("%-4s %-19s %-21s %-9s %-8s %s%n",
                "ID", "FECHA", "PLUGIN", "TAMAÑO", "LATENC.", "MOTIVO");
        for (Ejecucion e : ejecuciones) {
            salida.printf("%-4d %-19s %-21s %-9s %-8s %s%n",
                    e.id(), e.fechaHora().withNano(0).toString().replace('T', ' '), e.plugin(),
                    Tamanos.legible(e.tamanoBytes()), e.latenciaMs() + " ms", e.motivo());
        }
    }
}
