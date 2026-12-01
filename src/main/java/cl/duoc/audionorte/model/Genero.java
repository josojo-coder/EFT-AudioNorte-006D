package cl.duoc.audionorte.model;

import cl.duoc.audionorte.exception.ValidacionException;

/** Género de una mezcla y su tarifa por sesión. */
public enum Genero {

    VOZ("voz", "voz", 2_000.0),
    INSTRUMENTAL("instrumental", "instrumental", 3_500.0);

    private final String etiqueta;
    private final String valorBd;
    private final double tarifa;

    Genero(String etiqueta, String valorBd, double tarifa) {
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

    public static Genero desde(String valor) {
        return switch (Opciones.normalizar(valor)) {
            case "voz" -> VOZ;
            case "instrumental" -> INSTRUMENTAL;
            default -> throw new ValidacionException(
                    "Género no reconocido: " + valor + ". Use voz o instrumental.");
        };
    }
}
