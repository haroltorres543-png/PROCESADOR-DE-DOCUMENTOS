package pe.edu.utp.adaptativo.core;

/** Se lanza cuando un texto JSON está mal formado. */
public class JsonInvalidoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public JsonInvalidoException(String mensaje) {
        super(mensaje);
    }
}
