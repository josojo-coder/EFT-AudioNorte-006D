package cl.duoc.audionorte.model;

import cl.duoc.audionorte.exception.ValidacionException;

public class Mezcla extends OrdenAudio {

    public static final String VOZ = "voz";
    public static final String INSTRUMENTAL = "instrumental";
    public static final String DIGITAL = "digital";
    public static final String MASTERIZADA = "masterizada";

    private String genero;
    private String entrega;

    public Mezcla(int id, String codigo, String descripcion, int cantidadSesiones,
                  Artista artista, String genero, String entrega) {
        this(id, codigo, descripcion, cantidadSesiones, PENDIENTE,
                artista, genero, entrega);
    }

    public Mezcla(int id, String codigo, String descripcion, int cantidadSesiones,
                  String estado, Artista artista, String genero, String entrega) {
        super(id, codigo, descripcion, cantidadSesiones, estado, artista);
        setGenero(genero);
        setEntrega(entrega);
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        if (genero == null || genero.isBlank()) {
            throw new ValidacionException("El género de la mezcla es obligatorio.");
        }
        this.genero = generoDesde(genero);
    }

    public String getEntrega() {
        return entrega;
    }

    public void setEntrega(String entrega) {
        if (entrega == null || entrega.isBlank()) {
            throw new ValidacionException("El tipo de entrega de la mezcla es obligatorio.");
        }
        this.entrega = entregaDesde(entrega);
    }

    public static String generoDesde(String valor) {
        String normalizado = normalizar(valor);
        if (normalizado.equals(VOZ)) {
            return VOZ;
        }
        if (normalizado.equals(INSTRUMENTAL)) {
            return INSTRUMENTAL;
        }
        throw new ValidacionException(
                "Género no reconocido: " + valor + ". Use voz o instrumental.");
    }

    public static double tarifaGenero(String genero) {
        if (VOZ.equals(genero)) {
            return 2_000.0;
        }
        if (INSTRUMENTAL.equals(genero)) {
            return 3_500.0;
        }
        throw new ValidacionException("Género no reconocido: " + genero);
    }

    public static String etiquetaGenero(String genero) {
        return genero;
    }

    public static String entregaDesde(String valor) {
        String normalizado = normalizar(valor);
        if (normalizado.equals(DIGITAL)) {
            return DIGITAL;
        }
        if (normalizado.equals(MASTERIZADA)) {
            return MASTERIZADA;
        }
        throw new ValidacionException(
                "Entrega no reconocida: " + valor + ". Use digital o masterizada.");
    }

    public static double recargoEntrega(String entrega) {
        if (DIGITAL.equals(entrega)) {
            return 0.0;
        }
        if (MASTERIZADA.equals(entrega)) {
            return 500.0;
        }
        throw new ValidacionException("Entrega no reconocida: " + entrega);
    }

    public static String etiquetaEntrega(String entrega) {
        return entrega;
    }

    @Override
    public String getTipo() {
        return "Mezcla";
    }

    @Override
    public double calcularValor() {
        return getCantidadSesiones() * (tarifaGenero(genero) + recargoEntrega(entrega));
    }

    @Override
    public String obtenerResumen() {
        return getTipo() + " " + getCodigo() + " · " + getDescripcion()
                + " · " + getCantidadSesiones() + " sesión(es)"
                + " · " + etiquetaGenero(genero) + " + " + etiquetaEntrega(entrega)
                + " · Artista: " + getArtista().getNombre()
                + " · Estado: " + getEstado()
                + " · Total: " + valorEnPesos();
    }

    @Override
    public String toString() {
        return super.toString() + " · " + etiquetaGenero(genero)
                + " · " + etiquetaEntrega(entrega);
    }
}
