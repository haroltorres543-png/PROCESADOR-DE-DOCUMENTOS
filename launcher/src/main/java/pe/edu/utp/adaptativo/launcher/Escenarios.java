package pe.edu.utp.adaptativo.launcher;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import pe.edu.utp.adaptativo.core.ConfiguracionSistema;
import pe.edu.utp.adaptativo.core.Ejecucion;
import pe.edu.utp.adaptativo.core.RegistroEjecuciones;
import pe.edu.utp.adaptativo.core.SistemaAdaptativo;

/**
 * Los tres escenarios de demostración del cambio automático de plugin.
 *
 * <ol>
 *   <li>Archivo pequeño → Plugin A (regla por tamaño).</li>
 *   <li>El archivo crece: pequeño, mediano y grande → Plugins A, B y C (regla por tamaño).</li>
 *   <li>Latencia alta simulada → el mismo archivo mediano pasa del Plugin B al C (regla por latencia).</li>
 * </ol>
 */
public final class Escenarios {

    private static final String PARRAFO = "El sistema mide el tamaño del archivo y elige el analizador adecuado. "
            + "Los plugins cumplen el mismo contrato, por eso son intercambiables.\n";

    private final RegistroEjecuciones registro;
    private final ConfiguracionSistema configuracion;
    private final PrintStream salida;

    public Escenarios(RegistroEjecuciones registro, ConfiguracionSistema configuracion, PrintStream salida) {
        this.registro = registro;
        this.configuracion = configuracion;
        this.salida = salida;
    }

    /**
     * Ejecuta un escenario.
     *
     * @param cual {@code 1}, {@code 2}, {@code 3} o {@code todos}
     * @throws IOException              si falla la lectura o creación de los archivos de ejemplo
     * @throws IllegalArgumentException si el escenario no existe
     */
    public void ejecutar(String cual) throws IOException {
        switch (cual.toLowerCase(Locale.ROOT)) {
            case "1" -> escenario1();
            case "2" -> escenario2();
            case "3" -> escenario3();
            case "todos" -> {
                escenario1();
                salida.println();
                escenario2();
                salida.println();
                escenario3();
            }
            default -> throw new IllegalArgumentException(
                    "El escenario \"" + cual + "\" no existe. Usa 1, 2, 3 o todos.");
        }
    }

    private void escenario1() throws IOException {
        titulo("Escenario 1: archivo pequeño",
                "Regla por tamaño: menos del primer límite usa el Plugin A (Java, en memoria).");
        SistemaAdaptativo sistema = Ensamblador.crear(registro, configuracion);
        paso(sistema, "pequeno-", 2 * 1024);
    }

    private void escenario2() throws IOException {
        titulo("Escenario 2: el archivo crece",
                "Regla por tamaño: pequeño → A (Java), mediano → B (Java), grande → C (Scala).");
        SistemaAdaptativo sistema = Ensamblador.crear(registro, configuracion);
        paso(sistema, "pequeno-", 2 * 1024);
        paso(sistema, "mediano-", 200 * 1024);
        paso(sistema, "grande-", 1_300_000);
    }

    private void escenario3() throws IOException {
        long pasoMs = configuracion.limiteLatenciaMs() + 300;
        titulo("Escenario 3: latencia alta (simulada)",
                "Simulamos un equipo lento: cada análisis \"tarda\" " + pasoMs + " ms y el límite es "
                        + configuracion.limiteLatenciaMs() + " ms.\n"
                        + "El mismo archivo mediano se analiza dos veces: la regla de latencia cambia el plugin.");
        SistemaAdaptativo sistema = Ensamblador.crear(registro, configuracion, new RelojSimulado(pasoMs));
        Path archivo = crearArchivo("mediano-", 200 * 1024);
        salida.println("Análisis 1 (todavía no hay latencia medida):");
        Informe.detalle(salida, sistema.procesar(archivo));
        salida.println();
        salida.println("Análisis 2 (el anterior tardó " + pasoMs + " ms):");
        Informe.detalle(salida, sistema.procesar(archivo));
    }

    private void paso(SistemaAdaptativo sistema, String prefijo, int bytesAprox) throws IOException {
        Ejecucion ejecucion = sistema.procesar(crearArchivo(prefijo, bytesAprox));
        Informe.detalle(salida, ejecucion);
        salida.println();
    }

    private void titulo(String titulo, String descripcion) {
        salida.println("=== " + titulo + " ===");
        salida.println(descripcion);
        salida.println();
    }

    private static Path crearArchivo(String prefijo, int bytesAprox) throws IOException {
        Path archivo = Files.createTempFile(prefijo, ".txt");
        Files.writeString(archivo, PARRAFO.repeat(bytesAprox / PARRAFO.length() + 1));
        archivo.toFile().deleteOnExit();
        return archivo;
    }
}
