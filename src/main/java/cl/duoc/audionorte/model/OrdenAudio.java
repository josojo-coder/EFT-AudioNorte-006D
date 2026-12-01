package cl.duoc.audionorte.model;

import cl.duoc.audionorte.exception.ValidacionException;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Elemento principal del negocio. Clase abstracta con los datos comunes de una
 * solicitud de producción sonora. El valor se calcula de forma polimórfica.
 */
public abstract class OrdenAudio implements Resumible {

    public static final String PATRON_CODIGO = "^AUD-\\d{4}$";
    public static final int MIN_SESIONES = 1;
    public static final int MAX_SESIONES = 100;
    public static final int MAX_DESCRIPCION = 200;

    private static final Pattern CODIGO = Pattern.compile(PATRON_CODIGO);

    private int id;
    private final String codigo;
    private String descripcion;
    private int cantidadSesiones;
    private Estado estado;
    private Artista artista;

    /** Constructor para solicitudes nuevas: siempre inician en Pendiente. */
    protected OrdenAudio(int id, String codigo, String descripcion,
                         int cantidadSesiones, Artista artista) {
        this(id, codigo, descripcion, cantidadSesiones, Estado.PENDIENTE, artista);
    }

    /** Constructor completo, utilizado al reconstruir registros desde la base de datos. */
    protected OrdenAudio(int id, String codigo, String descripcion,
                         int cantidadSesiones, Estado estado, Artista artista) {
        if (id < 0) {
            throw new ValidacionException("El identificador de la solicitud no puede ser negativo.");
        }
        if (!codigoValido(codigo)) {
            throw new ValidacionException(
                    "El código de la solicitud debe tener el formato AUD-0000.");
        }
        if (estado == null) {
            throw new ValidacionException("El estado de la solicitud es obligatorio.");
        }
        if (artista == null) {
            throw new ValidacionException("La solicitud debe tener un artista asociado.");
        }
        this.id = id;
        this.codigo = codigo.trim();
        setDescripcion(descripcion);
        setCantidadSesiones(cantidadSesiones);
        this.estado = estado;
        this.artista = artista;
    }

    public static boolean codigoValido(String codigo) {
        return codigo != null && CODIGO.matcher(codigo.trim()).matches();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new ValidacionException("El identificador de la solicitud no puede ser negativo.");
        }
        this.id = id;
    }

    /** El código es inmutable después del registro: no existe setter. */
    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new ValidacionException("La descripción de la solicitud es obligatoria.");
        }
        String limpia = descripcion.trim();
        if (limpia.length() > MAX_DESCRIPCION) {
            throw new ValidacionException(
                    "La descripción no puede superar " + MAX_DESCRIPCION + " caracteres.");
        }
        this.descripcion = limpia;
    }

    public int getCantidadSesiones() {
        return cantidadSesiones;
    }

    public void setCantidadSesiones(int cantidadSesiones) {
        if (cantidadSesiones < MIN_SESIONES || cantidadSesiones > MAX_SESIONES) {
            throw new ValidacionException(
                    "La cantidad de sesiones debe estar entre " + MIN_SESIONES
                            + " y " + MAX_SESIONES + ".");
        }
        this.cantidadSesiones = cantidadSesiones;
    }

    public Estado getEstado() {
        return estado;
    }

    /** Aplica R1: solo permite avanzar al estado siguiente y bloquea las finalizadas. */
    public void avanzarEstado() {
        if (estado.esFinal()) {
            throw new ValidacionException(
                    "La solicitud " + codigo + " está finalizada y no puede cambiar de estado.");
        }
        this.estado = estado.siguiente();
    }

    public boolean esFinalizada() {
        return estado.esFinal();
    }

    public Artista getArtista() {
        return artista;
    }

    public void setArtista(Artista artista) {
        if (artista == null) {
            throw new ValidacionException("La solicitud debe tener un artista asociado.");
        }
        this.artista = artista;
    }

    /** Nombre del subtipo: Grabacion o Mezcla. */
    public abstract String getTipo();

    /** Calcula el costo total en pesos chilenos según las reglas del subtipo. */
    public abstract double calcularValor();

    /** Formato monetario chileno reutilizado por los resúmenes de los subtipos. */
    protected final String valorEnPesos() {
        return String.format(Locale.of("es", "CL"), "$%,.0f", calcularValor());
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof OrdenAudio orden)) {
            return false;
        }
        return codigo.equalsIgnoreCase(orden.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo.toLowerCase());
    }

    @Override
    public String toString() {
        return getTipo() + " " + codigo + " · " + descripcion
                + " · " + estado.getEtiqueta();
    }
}
