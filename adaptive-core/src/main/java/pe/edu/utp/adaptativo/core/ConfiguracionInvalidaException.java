package pe.edu.utp.adaptativo.core;

/** Se lanza cuando el archivo de configuración no existe, no se puede leer o tiene datos incorrectos. */
public class ConfiguracionInvalidaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ConfiguracionInvalidaException(String mensaje) {
        super(mensaje);
    }

    public ConfiguracionInvalidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
