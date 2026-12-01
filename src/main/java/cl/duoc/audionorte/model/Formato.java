package cl.duoc.audionorte.model;

import cl.duoc.audionorte.exception.ValidacionException;

/** Formato de grabación y su tarifa por pista. */
public enum Formato {

    MONO("mono", "mono", 50.0),
    ESTEREO("estéreo", "estereo", 150.0);

    private final String etiqueta;
    private final String valorBd;
    private final double tarifa;

    Formato(String etiqueta, String valorBd, double tarifa) {
        this.etiqueta = etiqueta;
        this.valorBd = valorBd;
        this.tarifa = tarifa;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getValorBd() {
        return valorBd;
    }

    public double getTarifa() {
        return tarifa;
    }

    public static Formato desde(String valor) {
        return switch (Opciones.normalizar(valor)) {
            case "mono" -> MONO;
            case "estereo" -> ESTEREO;
            default -> throw new ValidacionException(
                    "Formato no reconocido: " + valor + ". Use mono o estéreo.");
        };
    }
}
