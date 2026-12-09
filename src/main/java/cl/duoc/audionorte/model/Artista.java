package cl.duoc.audionorte.model;

import cl.duoc.audionorte.exception.ValidacionException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public class Artista {

    public static final String PATRON_CODIGO = "^ENT-\\d{4}$";
    public static final String PATRON_CORREO = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    private static final Pattern CODIGO = Pattern.compile(PATRON_CODIGO);
    private static final Pattern CORREO = Pattern.compile(PATRON_CORREO);

    private int id;
    private final String codigo;
    private String nombre;
    private String correo;
    private final List<OrdenAudio> ordenes = new ArrayList<>();

    public Artista(int id, String codigo, String nombre, String correo) {
        if (id < 0) {
            throw new ValidacionException("El identificador del artista no puede ser negativo.");
        }
        if (!codigoValido(codigo)) {
            throw new ValidacionException(
                    "El código del artista debe tener el formato ENT-0000.");
        }
        this.id = id;
        this.codigo = codigo.trim();
        setNombre(nombre);
        setCorreo(correo);
    }

    public static boolean codigoValido(String codigo) {
        return codigo != null && CODIGO.matcher(codigo.trim()).matches();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new ValidacionException("El identificador del artista no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("El nombre del artista es obligatorio.");
        }
        String limpio = nombre.trim();
        if (limpio.length() > 100) {
            throw new ValidacionException("El nombre del artista no puede superar 100 caracteres.");
        }
        this.nombre = limpio;
    }

    public String getCorreo() {
        return correo;
    }

    public final void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new ValidacionException("El correo del artista es obligatorio.");
        }
        String limpio = correo.trim();
        if (!CORREO.matcher(limpio).matches()) {
            throw new ValidacionException(
                    "El correo del artista no tiene un formato válido: " + limpio);
        }
        this.correo = limpio;
    }

    public List<OrdenAudio> getOrdenes() {
        return List.copyOf(ordenes);
    }

    public void agregarOrden(OrdenAudio orden) {
        if (orden == null) {
            throw new ValidacionException("La solicitud asociada no puede ser nula.");
        }
        if (!ordenes.contains(orden)) {
            ordenes.add(orden);
        }
    }

    public boolean eliminarOrden(String codigoOrden) {
        if (codigoOrden == null || codigoOrden.isBlank()) {
            return false;
        }
        String buscado = codigoOrden.trim();
        return ordenes.removeIf(orden -> orden.getCodigo().equalsIgnoreCase(buscado));
    }

    public double calcularTotalOrdenes() {
        double total = 0.0;
        for (OrdenAudio orden : ordenes) {
            total += orden.calcularValor();
        }
        return total;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Artista artista)) {
            return false;
        }
        return codigo.equalsIgnoreCase(artista.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo.toLowerCase());
    }

    @Override
    public String toString() {
        return codigo + " · " + nombre;
    }
}
