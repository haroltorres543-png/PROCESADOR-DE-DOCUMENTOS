package pe.edu.utp.adaptativo.launcher;

import java.nio.file.Files;
import java.nio.file.Path;

import pe.edu.utp.adaptativo.core.ConfiguracionInvalidaException;
import pe.edu.utp.adaptativo.core.ConfiguracionSistema;
import pe.edu.utp.adaptativo.core.RegistroException;
import pe.edu.utp.adaptativo.persistence.ConfiguracionBd;
import pe.edu.utp.adaptativo.persistence.RegistroJdbc;

/**
 * Programa principal. Ejecuta con:
 * {@code mvnw -pl launcher exec:java} (escenario 1) o agrega argumentos con
 * {@code -Dexec.args="escenario 3"}. Escribe {@code ayuda} para ver todas las órdenes.
 *
 * <p>Los plugins y los límites se leen de {@code config/adaptativo.json}; si no existe, se usan los
 * valores por defecto.</p>
 */
public final class Main {

    private static final Path ARCHIVO_CONFIGURACION = Path.of("config", "adaptativo.json");

    private Main() {
    }

    public static void main(String[] args) {
        ConfiguracionSistema configuracion;
        try {
            configuracion = cargarConfiguracion();
        } catch (ConfiguracionInvalidaException e) {
            System.out.println("Configuración inválida: " + e.getMessage());
            System.exit(2);
            return;
        }

        RegistroJdbc registro;
        try {
            registro = new RegistroJdbc(ConfiguracionBd.cargar());
        } catch (RegistroException e) {
            System.out.println("Error con la base de datos: " + e.getMessage());
            System.exit(3);
            return;
        }

        int codigo = new Aplicacion(registro, configuracion, System.out).ejecutar(args);
        if (codigo != 0) {
            System.exit(codigo);
        }
    }

    static ConfiguracionSistema cargarConfiguracion() {
        return Files.isRegularFile(ARCHIVO_CONFIGURACION)
                ? ConfiguracionSistema.cargar(ARCHIVO_CONFIGURACION)
                : Ensamblador.configuracionPorDefecto();
    }
}
