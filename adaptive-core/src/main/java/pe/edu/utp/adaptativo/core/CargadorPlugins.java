package pe.edu.utp.adaptativo.core;

import java.lang.reflect.Modifier;

import pe.edu.utp.adaptativo.api.AnalizadorTexto;

/**
 * Crea plugins por su nombre usando Reflection de Java.
 *
 * <p>Pasos: (1) busca la clase por su nombre, (2) valida que cumple el contrato
 * {@link AnalizadorTexto}, (3) crea la instancia con su constructor sin parámetros.
 * Por eso se puede agregar un plugin nuevo sin tocar el núcleo.</p>
 */
public class CargadorPlugins {

    /**
     * Busca, valida y crea un plugin.
     *
     * @param nombreClase nombre completo de la clase (por ejemplo {@code pe.edu.Mi})
     * @return una instancia nueva del plugin
     * @throws PluginInvalidoException si la clase no existe, no cumple el contrato o no se puede crear
     */
    public AnalizadorTexto cargar(String nombreClase) {
        if (nombreClase == null || nombreClase.isBlank()) {
            throw new PluginInvalidoException("El nombre del plugin está vacío");
        }

        Class<?> clase;
        try {
            clase = Class.forName(nombreClase);
        } catch (ClassNotFoundException e) {
            throw new PluginInvalidoException("No existe la clase del plugin: " + nombreClase, e);
        }

        Class<? extends AnalizadorTexto> tipo;
        try {
            tipo = clase.asSubclass(AnalizadorTexto.class);
        } catch (ClassCastException e) {
            throw new PluginInvalidoException(
                    nombreClase + " no implementa el contrato " + AnalizadorTexto.class.getName(), e);
        }

        if (tipo.isInterface() || Modifier.isAbstract(tipo.getModifiers())) {
            throw new PluginInvalidoException(nombreClase + " es abstracta: no se puede crear");
        }

        try {
            return tipo.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new PluginInvalidoException(
                    "No se pudo crear " + nombreClase + " (¿es pública y tiene constructor sin parámetros?)", e);
        }
    }
}
