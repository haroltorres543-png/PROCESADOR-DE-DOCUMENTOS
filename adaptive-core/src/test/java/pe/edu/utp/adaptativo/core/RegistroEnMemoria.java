package pe.edu.utp.adaptativo.core;

import java.util.ArrayList;
import java.util.List;

/** Historial en memoria para las pruebas. */
public class RegistroEnMemoria implements RegistroEjecuciones {

    private final List<Ejecucion> guardadas = new ArrayList<>();

    @Override
    public void guardar(Ejecucion ejecucion) {
        guardadas.add(ejecucion);
    }

    @Override
    public List<Ejecucion> listar() {
        return List.copyOf(guardadas);
    }
}
