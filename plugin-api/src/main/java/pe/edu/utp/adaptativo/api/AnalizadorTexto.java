package pe.edu.utp.adaptativo.api;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Contrato que cumplen todos los plugins de análisis de texto.
 *
 * <p>El núcleo adaptativo solo conoce esta interfaz: no sabe si el plugin está escrito
 * en Java o en Scala. Cualquier clase pública, con constructor sin parámetros, que
 * implemente este contrato puede ser cargada por Reflection.</p>
 */
public interface AnalizadorTexto {

    /**
     * Nombre corto del plugin, usado en el historial.
     *
     * @return por defecto, el nombre simple de la clase
     */
    default String nombre() {
        return getClass().getSimpleName();
    }

    /**
     * Analiza un archivo de texto (codificación UTF-8).
     *
     * @param archivo ruta del archivo a analizar
     * @return el resultado del análisis
     * @throws IOException si el archivo no existe o no se puede leer
     */
    ResultadoAnalisis analizar(Path archivo) throws IOException;
}
