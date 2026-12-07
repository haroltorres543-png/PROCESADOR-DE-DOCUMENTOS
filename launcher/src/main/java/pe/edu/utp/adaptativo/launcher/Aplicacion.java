package pe.edu.utp.adaptativo.launcher;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

import pe.edu.utp.adaptativo.core.ConfiguracionSistema;
import pe.edu.utp.adaptativo.core.Ejecucion;
import pe.edu.utp.adaptativo.core.PluginInvalidoException;
import pe.edu.utp.adaptativo.core.RegistroEjecuciones;
import pe.edu.utp.adaptativo.core.RegistroException;

/**
 * Interpreta los argumentos de consola y ejecuta la orden pedida.
 *
 * <pre>
 * (sin argumentos)                    escenario 1
 * escenario 1|2|3|todos               escenarios de demostración
 * analizar ARCHIVO                    analiza un archivo (también basta con poner solo la ruta)
 * historial listar                    lista el historial               (Read)
 * historial ver ID                    muestra una ejecución            (Read)
 * historial actualizar ID MOTIVO...   cambia el motivo de una ejecución (Update)
 * historial eliminar ID               borra una ejecución              (Delete)
 * historial limpiar                   borra todo el historial          (Delete)
 * ayuda                               muestra esta ayuda
 * </pre>
 */
public final class Aplicacion {

    private final RegistroEjecuciones registro;
    private final ConfiguracionSistema configuracion;
    private final PrintStream salida;

    public Aplicacion(RegistroEjecuciones registro, ConfiguracionSistema configuracion, PrintStream salida) {
        this.registro = registro;
        this.configuracion = configuracion;
        this.salida = salida;
    }

    /**
     * Ejecuta una orden.
     *
     * @param args argumentos de la línea de comandos
     * @return 0 si salió bien, 1 si hubo un error del usuario o de lectura
     */
    public int ejecutar(String... args) {
        try {
            return despachar(args);
        } catch (NoSuchFileException e) {
            salida.println("No existe el archivo: " + e.getFile());
            return 1;
        } catch (IOException e) {
            salida.println("No se pudo leer el archivo: " + e.getMessage());
            return 1;
        } catch (PluginInvalidoException | RegistroException | IllegalArgumentException e) {
            salida.println("Error: " + e.getMessage());
            return 1;
        }
    }

    private int despachar(String[] args) throws IOException {
        if (args.length == 0) {
            new Escenarios(registro, configuracion, salida).ejecutar("1");
            return 0;
        }
        String orden = args[0].toLowerCase(Locale.ROOT);
        switch (orden) {
            case "ayuda", "--help", "-h" -> {
                ayuda();
                return 0;
            }
            case "escenario" -> {
                if (args.length != 2) {
                    return uso("escenario 1|2|3|todos");
                }
                new Escenarios(registro, configuracion, salida).ejecutar(args[1]);
                return 0;
            }
            case "analizar" -> {
                if (args.length != 2) {
                    return uso("analizar ARCHIVO");
                }
                return analizar(Path.of(args[1]));
            }
            case "historial" -> {
                return historial(Arrays.copyOfRange(args, 1, args.length));
            }
            default -> {
                if (args.length == 1) {
                    return analizar(Path.of(args[0]));
                }
                ayuda();
                return 1;
            }
        }
    }

    private int analizar(Path archivo) throws IOException {
        Ejecucion ejecucion = Ensamblador.crear(registro, configuracion).procesar(archivo);
        salida.println("=== Analizador adaptativo de texto ===");
        Informe.detalle(salida, ejecucion);
        return 0;
    }

    private int historial(String[] args) {
        String accion = args.length == 0 ? "listar" : args[0].toLowerCase(Locale.ROOT);
        switch (accion) {
            case "listar" -> {
                Informe.tabla(salida, registro.listar());
                return 0;
            }
            case "ver" -> {
                if (args.length != 2) {
                    return uso("historial ver ID");
                }
                Optional<Ejecucion> ejecucion = registro.buscar(leerId(args[1]));
                if (ejecucion.isEmpty()) {
                    return noExiste(args[1]);
                }
                Informe.detalle(salida, ejecucion.get());
                return 0;
            }
            case "actualizar" -> {
                if (args.length < 3) {
                    return uso("historial actualizar ID NUEVO MOTIVO");
                }
                return actualizarMotivo(leerId(args[1]),
                        String.join(" ", Arrays.copyOfRange(args, 2, args.length)));
            }
            case "eliminar" -> {
                if (args.length != 2) {
                    return uso("historial eliminar ID");
                }
                if (!registro.eliminar(leerId(args[1]))) {
                    return noExiste(args[1]);
                }
                salida.println("Se eliminó la ejecución #" + args[1] + ".");
                return 0;
            }
            case "limpiar" -> {
                salida.println("Se eliminaron " + registro.eliminarTodo() + " ejecuciones.");
                return 0;
            }
            default -> {
                return uso("historial listar|ver|actualizar|eliminar|limpiar");
            }
        }
    }

    private int actualizarMotivo(long id, String motivo) {
        if (motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo no puede estar vacío");
        }
        Optional<Ejecucion> actual = registro.buscar(id);
        if (actual.isEmpty() || !registro.actualizar(actual.get().conMotivo(motivo))) {
            return noExiste(String.valueOf(id));
        }
        salida.println("Se actualizó el motivo de la ejecución #" + id + ".");
        return 0;
    }

    private static long leerId(String texto) {
        try {
            return Long.parseLong(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El ID debe ser un número (se recibió \"" + texto + "\")");
        }
    }

    private int noExiste(String id) {
        salida.println("No existe la ejecución #" + id + ".");
        return 1;
    }

    private int uso(String uso) {
        salida.println("Uso: " + uso);
        return 1;
    }

    private void ayuda() {
        salida.println("Analizador adaptativo de texto");
        salida.println();
        salida.println("  (sin argumentos)                   escenario 1");
        salida.println("  escenario 1|2|3|todos              escenarios de demostración");
        salida.println("  analizar ARCHIVO                   analiza un archivo (o solo la ruta)");
        salida.println("  historial listar                   lista el historial");
        salida.println("  historial ver ID                   muestra una ejecución");
        salida.println("  historial actualizar ID MOTIVO     cambia el motivo de una ejecución");
        salida.println("  historial eliminar ID              borra una ejecución");
        salida.println("  historial limpiar                  borra todo el historial");
        salida.println("  ayuda                              muestra esta ayuda");
    }
}
