package pe.edu.utp.adaptativo.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import pe.edu.utp.adaptativo.api.AnalizadorTexto;

/** Reflection: encontrar, validar y crear. */
class CargadorPluginsTest {

    private final CargadorPlugins cargador = new CargadorPlugins();

    @Test
    void creaUnPluginValidoPorSuNombre() {
        AnalizadorTexto plugin = cargador.cargar(PluginsDePrueba.A.class.getName());
        assertInstanceOf(PluginsDePrueba.A.class, plugin);
    }

    @Test
    void claseInexistenteLanzaExcepcion() {
        PluginInvalidoException e = assertThrows(PluginInvalidoException.class,
                () -> cargador.cargar("pe.edu.no.Existe"));
        assertEquals(true, e.getMessage().contains("No existe"));
    }

    @Test
    void claseSinContratoLanzaExcepcion() {
        PluginInvalidoException e = assertThrows(PluginInvalidoException.class,
                () -> cargador.cargar(PluginsDePrueba.SinContrato.class.getName()));
        assertEquals(true, e.getMessage().contains("no implementa el contrato"));
    }

    @Test
    void claseAbstractaLanzaExcepcion() {
        assertThrows(PluginInvalidoException.class,
                () -> cargador.cargar(PluginsDePrueba.Abstracta.class.getName()));
    }

    @Test
    void claseSinConstructorVacioLanzaExcepcion() {
        assertThrows(PluginInvalidoException.class,
                () -> cargador.cargar(PluginsDePrueba.SinConstructorVacio.class.getName()));
    }

    @Test
    void nombreVacioLanzaExcepcion() {
        assertThrows(PluginInvalidoException.class, () -> cargador.cargar(""));
        assertThrows(PluginInvalidoException.class, () -> cargador.cargar(null));
    }
}
