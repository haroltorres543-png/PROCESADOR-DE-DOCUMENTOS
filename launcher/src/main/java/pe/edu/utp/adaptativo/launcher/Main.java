package pe.edu.utp.adaptativo.launcher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import pe.edu.utp.adaptativo.core.Ejecucion;
import pe.edu.utp.adaptativo.core.SistemaAdaptativo;
import pe.edu.utp.adaptativo.core.Tamanos;
import pe.edu.utp.adaptativo.persistence.ConfiguracionBd;
import pe.edu.utp.adaptativo.persistence.RegistroJdbc;

/**
 * Programa principal (escenario 1).
 *
 * <p>Sin argumentos analiza un texto de ejemplo pequeño. Con un argumento analiza ese archivo:
 * {@code mvnw -pl launcher exec:java -Dexec.args="C:\ruta\archivo.txt"}.</p>
 */
public final class Main {

    private static final int HISTORIAL_A_MOSTRAR = 5;

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        Path archivo = args.length > 0 ? Path.of(args[0]) : crearTextoDeEjemplo();

        RegistroJdbc registro = new RegistroJdbc(ConfiguracionBd.cargar());
        SistemaAdaptativo sistema = Ensamblador.crear(registro);

        Ejecucion ejecucion = sistema.procesar(archivo);
        mostrar(ejecucion);
        mostrarHistorial(registro.listar());
    }

    private static void mostrar(Ejecucion e) {
        System.out.println("=== Analizador adaptativo de texto ===");
        System.out.println("Archivo   : " + e.archivo());
        System.out.println("Tamaño    : " + Tamanos.legible(e.tamanoBytes()) + " (" + e.tamanoBytes() + " bytes)");
        System.out.println("Decisión  : " + e.motivo());
        System.out.println("Plugin    : " + e.plugin());
        System.out.println("Resultado : " + e.palabras() + " palabras, " + e.lineas() + " líneas"
                + e.frecuente().map(p -> ", palabra más frecuente: \"" + p + "\"").orElse(""));
    }

    private static void mostrarHistorial(List<Ejecucion> todas) {
        System.out.println();
        System.out.println("--- Historial (últimas " + HISTORIAL_A_MOSTRAR + " de " + todas.size() + ") ---");
        int desde = Math.max(0, todas.size() - HISTORIAL_A_MOSTRAR);
        for (Ejecucion e : todas.subList(desde, todas.size())) {
            System.out.printf("#%d  %s  %-20s  %s%n",
                    e.id(), e.fechaHora().withNano(0), e.plugin(), Tamanos.legible(e.tamanoBytes()));
        }
    }

    /** Escenario 1: un archivo pequeño (menos de 10 KB) → Plugin A. */
    private static Path crearTextoDeEjemplo() throws IOException {
        String parrafo = "El sistema mide el tamaño del archivo y elige el analizador adecuado. "
                + "Los plugins cumplen el mismo contrato, por eso son intercambiables.\n";
        Path archivo = Files.createTempFile("escenario1-", ".txt");
        Files.writeString(archivo, parrafo.repeat(10));
        archivo.toFile().deleteOnExit();
        return archivo;
    }
}
