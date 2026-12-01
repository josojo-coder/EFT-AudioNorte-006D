package cl.duoc.audionorte.model;

import java.text.Normalizer;
import java.util.Locale;

/** Utilidad interna para comparar opciones sin depender de tildes o mayúsculas. */
final class Opciones {

    private Opciones() {
    }

    static String normalizar(String valor) {
        if (valor == null) {
            return "";
        }
        return Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
