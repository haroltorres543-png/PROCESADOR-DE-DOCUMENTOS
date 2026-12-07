package pe.edu.utp.adaptativo.core;

import java.util.List;
import java.util.Optional;

/**
 * Historial de ejecuciones con las cuatro operaciones CRUD. El núcleo define la interfaz y otro
 * módulo (por ejemplo {@code persistence}) la implementa, así el núcleo no depende de JDBC.
 */
public interface RegistroEjecuciones {

    /**
     * Crea un registro (Create).
     *
     * @param ejecucion la ejecución a guardar
     * @return el id asignado
     * @throws RegistroException si falla el guardado
     */
    long guardar(Ejecucion ejecucion);

    /**
     * Lista todos los registros, del más antiguo al más reciente (Read).
     *
     * @return las ejecuciones guardadas
     * @throws RegistroException si falla la lectura
     */
    List<Ejecucion> listar();

    /**
     * Busca un registro por su id (Read).
     *
     * @param id identificador
     * @return el registro, o vacío si no existe
     * @throws RegistroException si falla la lectura
     */
    Optional<Ejecucion> buscar(long id);

    /**
     * Actualiza un registro existente, identificado por el id de la ejecución (Update).
     *
     * @param ejecucion ejecución con id y los datos nuevos
     * @return {@code true} si existía y se actualizó
     * @throws IllegalArgumentException si la ejecución no tiene id
     * @throws RegistroException        si falla la actualización
     */
    boolean actualizar(Ejecucion ejecucion);

    /**
     * Elimina un registro (Delete).
     *
     * @param id identificador
     * @return {@code true} si existía y se eliminó
     * @throws RegistroException si falla la eliminación
     */
    boolean eliminar(long id);

    /**
     * Elimina todo el historial.
     *
     * @return cuántos registros se eliminaron
     * @throws RegistroException si falla la eliminación
     */
    int eliminarTodo();
}
