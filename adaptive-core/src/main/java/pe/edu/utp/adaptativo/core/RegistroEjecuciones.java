package pe.edu.utp.adaptativo.core;

import java.util.List;

/**
 * Historial de ejecuciones. El núcleo define la interfaz y otro módulo
 * (por ejemplo {@code persistence}) la implementa, así el núcleo no depende de JDBC.
 */
public interface RegistroEjecuciones {

    /**
     * Guarda una ejecución.
     *
     * @param ejecucion la ejecución a guardar
     * @throws RegistroException si falla el guardado
     */
    void guardar(Ejecucion ejecucion);

    /**
     * Lista todas las ejecuciones, de la más antigua a la más reciente.
     *
     * @return las ejecuciones guardadas
     * @throws RegistroException si falla la lectura
     */
    List<Ejecucion> listar();
}
