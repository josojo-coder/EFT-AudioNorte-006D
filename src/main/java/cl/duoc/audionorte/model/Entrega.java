package cl.duoc.audionorte.model;

import cl.duoc.audionorte.exception.ValidacionException;

/** Tipo de entrega de una mezcla y su recargo por sesión. */
public enum Entrega {

    DIGITAL("digital", "digital", 0.0),
    MASTERIZADA("masterizada", "masterizada", 500.0);

    private final String etiqueta;
    private final String valorBd;
    private final double recargo;

    Entrega(String etiqueta, String valorBd, double recargo) {
        this.etiqueta = etiqueta;
        this.valorBd = valorBd;
        this.recargo = recargo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getValorBd() {
        return valorBd;
    }

    public double getRecargo() {
        return recargo;
    }

    public static Entrega desde(String valor) {
        return switch (Opciones.normalizar(valor)) {
            case "digital" -> DIGITAL;
            case "masterizada" -> MASTERIZADA;
            default -> throw new ValidacionException(
                    "Entrega no reconocida: " + valor + ". Use digital o masterizada.");
        };
    }
}
