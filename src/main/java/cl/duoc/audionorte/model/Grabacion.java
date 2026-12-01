package cl.duoc.audionorte.model;

import cl.duoc.audionorte.exception.ValidacionException;

/** Solicitud de grabación: pistas (1–500) y formato mono o estéreo. */
public class Grabacion extends OrdenAudio {

    public static final int MIN_PISTAS = 1;
    public static final int MAX_PISTAS = 500;

    private int pistas;
    private Formato formato;

    public Grabacion(int id, String codigo, String descripcion, int cantidadSesiones,
                     Artista artista, int pistas, Formato formato) {
        this(id, codigo, descripcion, cantidadSesiones, Estado.PENDIENTE,
                artista, pistas, formato);
    }

    public Grabacion(int id, String codigo, String descripcion, int cantidadSesiones,
                     Estado estado, Artista artista, int pistas, Formato formato) {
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

    public Formato getFormato() {
        return formato;
    }

    public void setFormato(Formato formato) {
        if (formato == null) {
            throw new ValidacionException("El formato de grabación es obligatorio.");
        }
        this.formato = formato;
    }

    @Override
    public String getTipo() {
        return "Grabacion";
    }

    /** Grabación = sesiones × pistas × tarifa del formato. */
    @Override
    public double calcularValor() {
        return getCantidadSesiones() * pistas * formato.getTarifa();
    }

    @Override
    public String obtenerResumen() {
        return getTipo() + " " + getCodigo() + " · " + getDescripcion()
                + " · " + getCantidadSesiones() + " sesión(es) × " + pistas
                + " pistas (" + formato.getEtiqueta() + ")"
                + " · Artista: " + getArtista().getNombre()
                + " · Estado: " + getEstado().getEtiqueta()
                + " · Total: " + valorEnPesos();
    }

    @Override
    public String toString() {
        return super.toString() + " · " + pistas + " pistas · " + formato.getEtiqueta();
    }
}
