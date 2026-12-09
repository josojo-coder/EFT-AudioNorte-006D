package cl.duoc.audionorte.model;

import cl.duoc.audionorte.exception.ValidacionException;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public abstract class OrdenAudio implements Resumible {

    public static final String PATRON_CODIGO = "^AUD-\\d{4}$";
    public static final int MIN_SESIONES = 1;
    public static final int MAX_SESIONES = 100;
    public static final int MAX_DESCRIPCION = 200;

    public static final String PENDIENTE = "Pendiente";
    public static final String EN_PROCESO = "En proceso";
    public static final String FINALIZADA = "Finalizada";

    private static final Pattern CODIGO = Pattern.compile(PATRON_CODIGO);

    private int id;
    private final String codigo;
    private String descripcion;
    private int cantidadSesiones;
    private String estado;
    private Artista artista;

    protected OrdenAudio(int id, String codigo, String descripcion,
                         int cantidadSesiones, Artista artista) {
        this(id, codigo, descripcion, cantidadSesiones, PENDIENTE, artista);
    }

    protected OrdenAudio(int id, String codigo, String descripcion,
                         int cantidadSesiones, String estado, Artista artista) {
        if (id < 0) {
            throw new ValidacionException("El identificador de la solicitud no puede ser negativo.");
        }
        if (!codigoValido(codigo)) {
            throw new ValidacionException(
                    "El código de la solicitud debe tener el formato AUD-0000.");
        }
        if (estado == null || estado.isBlank()) {
            throw new ValidacionException("El estado de la solicitud es obligatorio.");
        }
        if (artista == null) {
            throw new ValidacionException("La solicitud debe tener un artista asociado.");
        }
        this.id = id;
        this.codigo = codigo.trim();
        setDescripcion(descripcion);
        setCantidadSesiones(cantidadSesiones);
        this.estado = estadoDesde(estado);
        this.artista = artista;
        artista.agregarOrden(this);
    }

    public static boolean codigoValido(String codigo) {
        return codigo != null && CODIGO.matcher(codigo.trim()).matches();
    }

    public static String estadoDesde(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El estado es obligatorio.");
        }
        String normalizado = normalizar(valor);
        if (normalizado.equals(normalizar(PENDIENTE))) {
            return PENDIENTE;
        }
        if (normalizado.equals(normalizar(EN_PROCESO))) {
            return EN_PROCESO;
        }
        if (normalizado.equals(normalizar(FINALIZADA))) {
            return FINALIZADA;
        }
        throw new ValidacionException("Estado no reconocido: " + valor);
    }

    public static boolean estadoEsFinal(String estado) {
        return FINALIZADA.equals(estado);
    }

    public static String estadoSiguiente(String estado) {
        if (PENDIENTE.equals(estado)) {
            return EN_PROCESO;
        }
        if (EN_PROCESO.equals(estado)) {
            return FINALIZADA;
        }
        throw new ValidacionException(
                "La solicitud está finalizada y no puede avanzar de estado.");
    }

    protected static String normalizar(String valor) {
        if (valor == null) {
            return "";
        }
        return Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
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

    public String getEstado() {
        return estado;
    }

    public void avanzarEstado() {
        if (estadoEsFinal(estado)) {
            throw new ValidacionException(
                    "La solicitud " + codigo + " está finalizada y no puede cambiar de estado.");
        }
        this.estado = estadoSiguiente(estado);
    }

    public boolean esFinalizada() {
        return estadoEsFinal(estado);
    }

    public Artista getArtista() {
        return artista;
    }

    public void setArtista(Artista artista) {
        if (artista == null) {
            throw new ValidacionException("La solicitud debe tener un artista asociado.");
        }
        if (this.artista != null && this.artista != artista) {
            this.artista.eliminarOrden(this.codigo);
        }
        this.artista = artista;
        artista.agregarOrden(this);
    }

    public abstract String getTipo();

    public abstract double calcularValor();

    protected final String valorEnPesos() {
        return String.format(Locale.forLanguageTag("es-CL"), "$%,.0f", calcularValor());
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
                + " · " + estado;
    }
}
