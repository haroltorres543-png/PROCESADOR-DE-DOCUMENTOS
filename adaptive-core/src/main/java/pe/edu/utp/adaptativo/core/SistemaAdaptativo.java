package pe.edu.utp.adaptativo.core;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

import pe.edu.utp.adaptativo.api.AnalizadorTexto;
import pe.edu.utp.adaptativo.api.ResultadoAnalisis;

/**
 * Sistema adaptativo: Monitor → Regla → Reflection → Plugin → Resultado → Registro.
 *
 * <p>Solo la pieza intercambiable (el plugin) cambia según el archivo; el resto del flujo es siempre igual.</p>
 */
public class SistemaAdaptativo {

    private final MonitorTamano monitor;
    private final ReglaPorTamano regla;
    private final CargadorPlugins cargador;
    private final RegistroEjecuciones registro;

    public SistemaAdaptativo(MonitorTamano monitor, ReglaPorTamano regla,
                             CargadorPlugins cargador, RegistroEjecuciones registro) {
        this.monitor = Objects.requireNonNull(monitor, "monitor");
        this.regla = Objects.requireNonNull(regla, "regla");
        this.cargador = Objects.requireNonNull(cargador, "cargador");
        this.registro = Objects.requireNonNull(registro, "registro");
    }

    /**
     * Procesa un archivo: mide, decide, carga el plugin, analiza y guarda el historial.
     *
     * @param archivo archivo de texto a analizar
     * @return la ejecución registrada
     * @throws IOException             si el archivo no se puede leer
     * @throws PluginInvalidoException si el plugin elegido no se puede cargar
     */
    public Ejecucion procesar(Path archivo) throws IOException {
        long bytes = monitor.medir(archivo);
        Decision decision = regla.elegir(bytes);
        AnalizadorTexto plugin = cargador.cargar(decision.clasePlugin());
        ResultadoAnalisis resultado = plugin.analizar(archivo);

        Ejecucion ejecucion = Ejecucion.nueva(
                archivo.toAbsolutePath().toString(),
                bytes,
                plugin.nombre(),
                decision.motivo(),
                resultado.getPalabras(),
                resultado.getLineas(),
                resultado.getPalabraFrecuente().orElse(null));
        registro.guardar(ejecucion);
        return ejecucion;
    }
}
