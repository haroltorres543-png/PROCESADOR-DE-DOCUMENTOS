package pe.edu.utp.adaptativo.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/** Monitor: mide la condición que usa la regla para decidir (el tamaño del archivo). */
public class MonitorTamano {

    /**
     * Mide el tamaño de un archivo.
     *
     * @param archivo ruta del archivo
     * @return tamaño en bytes
     * @throws IOException si el archivo no existe o no se puede leer
     */
    public long medir(Path archivo) throws IOException {
        Objects.requireNonNull(archivo, "archivo");
        return Files.size(archivo);
    }
}
