package pe.edu.utp.adaptativo.core;

/** Se lanza cuando falla el guardado o la lectura del historial. */
public class RegistroException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegistroException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
