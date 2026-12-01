package cl.duoc.audionorte.model;

import cl.duoc.audionorte.exception.ValidacionException;

public class Grabacion extends OrdenAudio {

    public static final int MIN_PISTAS = 1;
    public static final int MAX_PISTAS = 500;
    public static final String MONO = "mono";
    public static final String ESTEREO = "estereo";

    private int pistas;
    private String formato;

    public Grabacion(int id, String codigo, String descripcion, int cantidadSesiones,
                     Artista artista, int pistas, String formato) {
        this(id, codigo, descripcion, cantidadSesiones, PENDIENTE,
                artista, pistas, formato);
    }

    public Grabacion(int id, String codigo, String descripcion, int cantidadSesiones,
                     String estado, Artista artista, int pistas, String formato) {
        super(id, codigo, descripcion, cantidadSesiones, estado, artista);
        setPistas(pistas);
        setFormato(formato);
    }

    public int getPistas() {
        return pistas;
    }

    public void setPistas(int pistas) {
        if (pistas < MIN_PISTAS || pistas > MAX_PISTAS) {
            throw new ValidacionException(
                    "La cantidad de pistas debe estar entre " + MIN_PISTAS
                            + " y " + MAX_PISTAS + ".");
        }
        this.pistas = pistas;
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        if (formato == null || formato.isBlank()) {
            throw new ValidacionException("El formato de grabación es obligatorio.");
        }
        this.formato = formatoDesde(formato);
    }

    public static String formatoDesde(String valor) {
        String normalizado = normalizar(valor);
        if (normalizado.equals(MONO)) {
            return MONO;
        }
        if (normalizado.equals(ESTEREO)) {
            return ESTEREO;
        }
        throw new ValidacionException(
                "Formato no reconocido: " + valor + ". Use mono o estéreo.");
    }

    public static double tarifaFormato(String formato) {
        if (MONO.equals(formato)) {
            return 50.0;
        }
        if (ESTEREO.equals(formato)) {
            return 150.0;
        }
        throw new ValidacionException("Formato no reconocido: " + formato);
    }

    public static String etiquetaFormato(String formato) {
        if (ESTEREO.equals(formato)) {
            return "estéreo";
        }
        return formato;
    }

    @Override
    public String getTipo() {
        return "Grabacion";
    }

    @Override
    public double calcularValor() {
        return getCantidadSesiones() * pistas * tarifaFormato(formato);
    }

    @Override
    public String obtenerResumen() {
        return getTipo() + " " + getCodigo() + " · " + getDescripcion()
                + " · " + getCantidadSesiones() + " sesión(es) × " + pistas
                + " pistas (" + etiquetaFormato(formato) + ")"
                + " · Artista: " + getArtista().getNombre()
                + " · Estado: " + getEstado()
                + " · Total: " + valorEnPesos();
    }

    @Override
    public String toString() {
        return super.toString() + " · " + pistas + " pistas · " + etiquetaFormato(formato);
    }
}
