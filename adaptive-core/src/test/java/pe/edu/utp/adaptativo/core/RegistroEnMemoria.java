package pe.edu.utp.adaptativo.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Historial en memoria para las pruebas (CRUD completo). */
public class RegistroEnMemoria implements RegistroEjecuciones {

    private final Map<Long, Ejecucion> datos = new TreeMap<>();
    private long siguienteId = 1;

    @Override
    public long guardar(Ejecucion ejecucion) {
        long id = siguienteId++;
        datos.put(id, ejecucion.conId(id));
        return id;
    }

    @Override
    public List<Ejecucion> listar() {
        return new ArrayList<>(datos.values());
    }

    @Override
    public Optional<Ejecucion> buscar(long id) {
        return Optional.ofNullable(datos.get(id));
    }

    @Override
    public boolean actualizar(Ejecucion ejecucion) {
        if (ejecucion.id() == null) {
            throw new IllegalArgumentException("Falta el id");
        }
        if (!datos.containsKey(ejecucion.id())) {
            return false;
        }
        datos.put(ejecucion.id(), ejecucion);
        return true;
    }

    @Override
    public boolean eliminar(long id) {
        return datos.remove(id) != null;
    }

    @Override
    public int eliminarTodo() {
        int cantidad = datos.size();
        datos.clear();
        return cantidad;
    }
}
