package pe.edu.utp.adaptativo.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Configuración del sistema adaptativo: qué plugins usar y con qué límites.
 *
 * <p>Se lee de un archivo JSON (por ejemplo {@code config/adaptativo.json}), así se cambian los
 * plugins y los límites sin tocar el código:</p>
 *
 * <pre>{@code
 * {
 *   "plugins": { "pequeno": "clase.A", "mediano": "clase.B", "grande": "clase.C" },
 *   "reglas": {
 *     "tamano":   { "limitePequenoKB": 10, "limiteMedianoKB": 1024 },
 *     "latencia": { "limiteMs": 500 }
 *   }
 * }
 * }</pre>
 *
 * @param pluginPequeno      clase del plugin para archivos pequeños
 * @param pluginMediano      clase del plugin para archivos medianos
 * @param pluginGrande       clase del plugin para archivos grandes (y el ligero de la regla de latencia)
 * @param limitePequenoBytes límite entre pequeño y mediano, en bytes
 * @param limiteMedianoBytes límite entre mediano y grande, en bytes
 * @param limiteLatenciaMs   latencia máxima tolerada, en milisegundos
 */
public record ConfiguracionSistema(String pluginPequeno, String pluginMediano, String pluginGrande,
                                   long limitePequenoBytes, long limiteMedianoBytes,
                                   long limiteLatenciaMs) {

    public ConfiguracionSistema {
        exigirNombre(pluginPequeno, "plugins.pequeno");
        exigirNombre(pluginMediano, "plugins.mediano");
        exigirNombre(pluginGrande, "plugins.grande");
        if (limitePequenoBytes <= 0 || limitePequenoBytes >= limiteMedianoBytes) {
            throw new ConfiguracionInvalidaException(
                    "Se exige 0 < limitePequenoKB < limiteMedianoKB en reglas.tamano");
        }
        if (limiteLatenciaMs <= 0) {
            throw new ConfiguracionInvalidaException("reglas.latencia.limiteMs debe ser mayor que 0");
        }
    }

    /**
     * Lee la configuración de un archivo JSON (UTF-8).
     *
     * @param archivo ruta del archivo
     * @return la configuración
     * @throws ConfiguracionInvalidaException si no se puede leer o tiene datos incorrectos
     */
    public static ConfiguracionSistema cargar(Path archivo) {
        try {
            return desdeTexto(Files.readString(archivo, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ConfiguracionInvalidaException("No se pudo leer " + archivo + ": " + e.getMessage(), e);
        }
    }

    /**
     * Lee la configuración de un texto JSON.
     *
     * @param json el texto
     * @return la configuración
     * @throws ConfiguracionInvalidaException si el JSON está mal formado o faltan datos
     */
    public static ConfiguracionSistema desdeTexto(String json) {
        Object raiz;
        try {
            raiz = MiniJson.parsear(json);
        } catch (JsonInvalidoException e) {
            throw new ConfiguracionInvalidaException("JSON inválido: " + e.getMessage(), e);
        }
        Map<String, Object> principal = objeto(raiz, "la raíz");
        Map<String, Object> plugins = objeto(principal.get("plugins"), "plugins");
        Map<String, Object> reglas = objeto(principal.get("reglas"), "reglas");
        Map<String, Object> tamano = objeto(reglas.get("tamano"), "reglas.tamano");
        Map<String, Object> latencia = objeto(reglas.get("latencia"), "reglas.latencia");

        return new ConfiguracionSistema(
                texto(plugins, "pequeno", "plugins"),
                texto(plugins, "mediano", "plugins"),
                texto(plugins, "grande", "plugins"),
                kbABytes(numero(tamano, "limitePequenoKB", "reglas.tamano")),
                kbABytes(numero(tamano, "limiteMedianoKB", "reglas.tamano")),
                Math.round(numero(latencia, "limiteMs", "reglas.latencia")));
    }

    /** @return la regla 1 (por tamaño) con los límites de esta configuración */
    public ReglaPorTamano reglaPorTamano() {
        return new ReglaPorTamano(limitePequenoBytes, limiteMedianoBytes,
                pluginPequeno, pluginMediano, pluginGrande);
    }

    /** @return la regla 2 (por latencia) con el límite de esta configuración */
    public ReglaPorLatencia reglaPorLatencia() {
        return new ReglaPorLatencia(limiteLatenciaMs, pluginGrande);
    }

    /** @return las reglas en orden de consulta: primero latencia, luego tamaño */
    public List<Regla> reglas() {
        return List.of(reglaPorLatencia(), reglaPorTamano());
    }

    private static long kbABytes(double kb) {
        return Math.round(kb * Tamanos.KB);
    }

    private static void exigirNombre(String nombre, String campo) {
        if (nombre == null || nombre.isBlank()) {
            throw new ConfiguracionInvalidaException("Falta el nombre de la clase en " + campo);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> objeto(Object valor, String donde) {
        if (valor instanceof Map<?, ?> mapa) {
            return (Map<String, Object>) mapa;
        }
        throw new ConfiguracionInvalidaException("Se esperaba un objeto JSON en " + donde);
    }

    private static String texto(Map<String, Object> mapa, String campo, String donde) {
        if (mapa.get(campo) instanceof String s) {
            return s;
        }
        throw new ConfiguracionInvalidaException("Falta el texto \"" + campo + "\" en " + donde);
    }

    private static double numero(Map<String, Object> mapa, String campo, String donde) {
        if (mapa.get(campo) instanceof Number n) {
            return n.doubleValue();
        }
        throw new ConfiguracionInvalidaException("Falta el número \"" + campo + "\" en " + donde);
    }
}
