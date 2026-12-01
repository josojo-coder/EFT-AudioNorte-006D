package cl.duoc.audionorte.dao;

/** Error de acceso o integridad de datos en la capa de persistencia. */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
