package cl.duoc.audionorte.model;

import cl.duoc.audionorte.exception.ValidacionException;

/** Solicitud de mezcla: género voz o instrumental y entrega digital o masterizada. */
public class Mezcla extends OrdenAudio {

    private Genero genero;
    private Entrega entrega;

    public Mezcla(int id, String codigo, String descripcion, int cantidadSesiones,
                  Artista artista, Genero genero, Entrega entrega) {
        this(id, codigo, descripcion, cantidadSesiones, Estado.PENDIENTE,
                artista, genero, entrega);
    }

    public Mezcla(int id, String codigo, String descripcion, int cantidadSesiones,
                  Estado estado, Artista artista, Genero genero, Entrega entrega) {
        super(id, codigo, descripcion, cantidadSesiones, estado, artista);
        setGenero(genero);
        setEntrega(entrega);
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        if (genero == null) {
            throw new ValidacionException("El género de la mezcla es obligatorio.");
        }
        this.genero = genero;
    }

    public Entrega getEntrega() {
        return entrega;
    }

    public void setEntrega(Entrega entrega) {
        if (entrega == null) {
            throw new ValidacionException("El tipo de entrega de la mezcla es obligatorio.");
        }
        this.entrega = entrega;
    }

    @Override
    public String getTipo() {
        return "Mezcla";
    }

    /** Mezcla = sesiones × (tarifa del género + recargo de la entrega). */
    @Override
    public double calcularValor() {
        return getCantidadSesiones() * (genero.getTarifa() + entrega.getRecargo());
    }

    @Override
    public String obtenerResumen() {
        return getTipo() + " " + getCodigo() + " · " + getDescripcion()
                + " · " + getCantidadSesiones() + " sesión(es)"
                + " · " + genero.getEtiqueta() + " + " + entrega.getEtiqueta()
                + " · Artista: " + getArtista().getNombre()
                + " · Estado: " + getEstado().getEtiqueta()
                + " · Total: " + valorEnPesos();
    }

    @Override
    public String toString() {
        return super.toString() + " · " + genero.getEtiqueta()
                + " · " + entrega.getEtiqueta();
    }
}
