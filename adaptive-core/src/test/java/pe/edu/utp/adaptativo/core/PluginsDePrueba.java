package pe.edu.utp.adaptativo.core;

import java.nio.file.Path;

import pe.edu.utp.adaptativo.api.AnalizadorTexto;
import pe.edu.utp.adaptativo.api.ResultadoAnalisis;

/** Plugins falsos para probar el núcleo sin depender de ningún plugin real. */
public final class PluginsDePrueba {

    private PluginsDePrueba() {
    }

    public static class A implements AnalizadorTexto {
        @Override
        public ResultadoAnalisis analizar(Path archivo) {
            return ResultadoAnalisis.basico(1, 1);
        }
    }

    public static class B implements AnalizadorTexto {
        @Override
        public ResultadoAnalisis analizar(Path archivo) {
            return ResultadoAnalisis.basico(2, 2);
        }
    }

    public static class C implements AnalizadorTexto {
        @Override
        public ResultadoAnalisis analizar(Path archivo) {
            return ResultadoAnalisis.completo(3, 3, "tres");
        }
    }

    /** Tiene constructor sin parámetros pero NO implementa el contrato. */
    public static class SinContrato {
    }

    /** Implementa el contrato pero es abstracta. */
    public abstract static class Abstracta implements AnalizadorTexto {
    }

    /** Implementa el contrato pero no tiene constructor sin parámetros. */
    public static class SinConstructorVacio implements AnalizadorTexto {
        public SinConstructorVacio(String dato) {
        }

        @Override
        public ResultadoAnalisis analizar(Path archivo) {
            return ResultadoAnalisis.basico(0, 0);
        }
    }
}
