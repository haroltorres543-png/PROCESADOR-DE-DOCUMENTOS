package pe.edu.utp.adaptativo.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Datos de conexión a la base de datos. Nunca están escritos en el código:
 * se leen de variables de entorno o del archivo {@code .env} (que no se sube a GitHub).
 *
 * <p>Variables: {@code DB_URL}, {@code DB_USER} y {@code DB_PASSWORD}. Si no existen se usa
 * una base H2 local en {@code ./data/historial}.</p>
 *
 * @param url      URL JDBC
 * @param usuario  usuario
 * @param clave    contraseña (puede estar vacía)
 */
public record ConfiguracionBd(String url, String usuario, String clave) {

    static final String URL_POR_DEFECTO = "jdbc:h2:file:./data/historial";
    static final String USUARIO_POR_DEFECTO = "sa";

    /**
     * Carga la configuración desde el entorno del sistema y el archivo {@code .env} del directorio actual.
     *
     * @return la configuración
     */
    public static ConfiguracionBd cargar() {
        return cargar(System.getenv(), Path.of(".env"));
    }

    /**
     * Carga la configuración. Las variables de entorno tienen prioridad sobre el archivo.
     *
     * @param entorno    variables de entorno
     * @param archivoEnv archivo {@code .env} (puede no existir)
     * @return la configuración
     */
    public static ConfiguracionBd cargar(Map<String, String> entorno, Path archivoEnv) {
        Map<String, String> valores = new HashMap<>(leerArchivo(archivoEnv));
        for (String clave : new String[] {"DB_URL", "DB_USER", "DB_PASSWORD"}) {
            String valor = entorno.get(clave);
            if (valor != null) {
                valores.put(clave, valor);
            }
        }
        return new ConfiguracionBd(
                valores.getOrDefault("DB_URL", URL_POR_DEFECTO),
                valores.getOrDefault("DB_USER", USUARIO_POR_DEFECTO),
                valores.getOrDefault("DB_PASSWORD", ""));
    }

    private static Map<String, String> leerArchivo(Path archivo) {
        Map<String, String> valores = new HashMap<>();
        if (archivo == null || !Files.isRegularFile(archivo)) {
            return valores;
        }
        try {
            for (String linea : Files.readAllLines(archivo)) {
                String texto = linea.strip();
                int igual = texto.indexOf('=');
                if (texto.isEmpty() || texto.startsWith("#") || igual <= 0) {
                    continue;
                }
                valores.put(texto.substring(0, igual).strip(), texto.substring(igual + 1).strip());
            }
        } catch (IOException e) {
            // Si no se puede leer el archivo se usan los valores por defecto.
        }
        return valores;
    }
}
