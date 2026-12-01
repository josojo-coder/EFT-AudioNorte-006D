package cl.duoc.audionorte.exception;

/** Se lanza cuando una regla de negocio o una validación de datos no se cumple. */
public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }

    public ValidacionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
