package pe.edu.utp.adaptativo.core;

/** Se lanza cuando un plugin no se puede encontrar, validar o crear. */
public class PluginInvalidoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PluginInvalidoException(String mensaje) {
        super(mensaje);
    }

    public PluginInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
