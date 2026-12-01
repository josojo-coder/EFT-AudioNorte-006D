package cl.duoc.audionorte.model;

/** Estados permitidos para una solicitud. El avance es secuencial (R1). */
public enum Estado {

    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esFinal() {
        return this == FINALIZADA;
    }

    /** Devuelve el estado siguiente o falla si la solicitud ya está finalizada. */
    public Estado siguiente() {
        return switch (this) {
            case PENDIENTE -> EN_PROCESO;
            case EN_PROCESO -> FINALIZADA;
            case FINALIZADA -> throw new cl.duoc.audionorte.exception.ValidacionException(
                    "La solicitud está finalizada y no puede avanzar de estado.");
        };
    }

    /** Convierte el texto almacenado en la base o en la interfaz al enum. */
    public static Estado desde(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new cl.duoc.audionorte.exception.ValidacionException(
                    "El estado es obligatorio.");
        }
        for (Estado estado : values()) {
            if (estado.etiqueta.equalsIgnoreCase(valor.trim())) {
                return estado;
            }
        }
        throw new cl.duoc.audionorte.exception.ValidacionException(
                "Estado no reconocido: " + valor);
    }
}
