package pe.edu.utp.adaptativo.core;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.LongSupplier;

import pe.edu.utp.adaptativo.api.AnalizadorTexto;
import pe.edu.utp.adaptativo.api.ResultadoAnalisis;

/**
 * Sistema adaptativo: Monitor (2 métricas) → Reglas (2) → Reflection → Plugin → Resultado → Registro.
 *
 * <p>Solo la pieza intercambiable (el plugin) cambia según las métricas; el resto del flujo es siempre igual.</p>
 */
public class SistemaAdaptativo {

    private static final long NANOS_POR_MS = 1_000_000L;

    private final MonitorTamano monitorTamano;
    private final MonitorLatencia monitorLatencia;
    private final List<Regla> reglas;
    private final CargadorPlugins cargador;
    private final RegistroEjecuciones registro;
    private final LongSupplier relojNanos;

    /**
     * Versión simple: una sola regla (por tamaño) y reloj real.
     *
     * @param monitor  monitor de tamaño
     * @param regla    regla por tamaño
     * @param cargador cargador de plugins (Reflection)
     * @param registro historial
     */
    public SistemaAdaptativo(MonitorTamano monitor, ReglaPorTamano regla,
                             CargadorPlugins cargador, RegistroEjecuciones registro) {
        this(monitor, new MonitorLatencia(), List.of(regla), cargador, registro, System::nanoTime);
    }

    /**
     * Versión completa: dos métricas, varias reglas y un reloj (que se puede simular).
     *
     * @param monitorTamano   monitor de la métrica 1
     * @param monitorLatencia monitor de la métrica 2
     * @param reglas          reglas en orden de consulta; la primera que decide gana
     * @param cargador        cargador de plugins (Reflection)
     * @param registro        historial
     * @param relojNanos      fuente de tiempo en nanosegundos
     */
    public SistemaAdaptativo(MonitorTamano monitorTamano, MonitorLatencia monitorLatencia,
                             List<Regla> reglas, CargadorPlugins cargador,
                             RegistroEjecuciones registro, LongSupplier relojNanos) {
        this.monitorTamano = Objects.requireNonNull(monitorTamano, "monitorTamano");
        this.monitorLatencia = Objects.requireNonNull(monitorLatencia, "monitorLatencia");
        this.reglas = List.copyOf(Objects.requireNonNull(reglas, "reglas"));
        if (this.reglas.isEmpty()) {
            throw new IllegalArgumentException("Se necesita al menos una regla");
        }
        this.cargador = Objects.requireNonNull(cargador, "cargador");
        this.registro = Objects.requireNonNull(registro, "registro");
        this.relojNanos = Objects.requireNonNull(relojNanos, "relojNanos");
    }

    /**
     * Procesa un archivo: mide, decide, carga el plugin, analiza y guarda el historial.
     *
     * @param archivo archivo de texto a analizar
     * @return la ejecución registrada (con su id)
     * @throws IOException             si el archivo no se puede leer
     * @throws PluginInvalidoException si el plugin elegido no se puede cargar
     */
    public Ejecucion procesar(Path archivo) throws IOException {
        long bytes = monitorTamano.medir(archivo);
        Metricas metricas = new Metricas(bytes, monitorLatencia.ultimaMs());
        Decision decision = decidir(metricas);
        AnalizadorTexto plugin = cargador.cargar(decision.clasePlugin());

        long inicio = relojNanos.getAsLong();
        ResultadoAnalisis resultado = plugin.analizar(archivo);
        long latenciaMs = Math.max(0, (relojNanos.getAsLong() - inicio) / NANOS_POR_MS);
        monitorLatencia.registrar(latenciaMs);

        Ejecucion ejecucion = Ejecucion.nueva(
                archivo.toAbsolutePath().toString(),
                bytes,
                plugin.nombre(),
                decision.motivo(),
                resultado.getPalabras(),
                resultado.getLineas(),
                resultado.getPalabraFrecuente().orElse(null),
                latenciaMs);
        long id = registro.guardar(ejecucion);
        return ejecucion.conId(id);
    }

    private Decision decidir(Metricas metricas) {
        for (Regla regla : reglas) {
            Optional<Decision> decision = regla.evaluar(metricas);
            if (decision.isPresent()) {
                return decision.get();
            }
        }
        throw new IllegalStateException("Ninguna regla pudo decidir el plugin");
    }
}
