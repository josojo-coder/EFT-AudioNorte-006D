package cl.duoc.audionorte.model;

import java.util.Locale;
import java.util.Objects;

/**
 * Búsqueda sobre solicitudes. Incluye dos sobrecargas pertinentes:
 * una por texto libre (código o nombre del artista) y otra por entidad Artista.
 */
public final class Busqueda {

    private Busqueda() {
    }

    /** Coincidencia por código de la solicitud o por nombre del artista. */
    public static boolean coincide(OrdenAudio orden, String texto) {
        Objects.requireNonNull(orden, "La solicitud es obligatoria.");
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase(Locale.ROOT);
        return orden.getCodigo().toLowerCase(Locale.ROOT).contains(buscado)
                || orden.getArtista().getNombre().toLowerCase(Locale.ROOT).contains(buscado);
    }

    /** Coincidencia por la entidad Artista seleccionada. */
    public static boolean coincide(OrdenAudio orden, Artista artista) {
        Objects.requireNonNull(orden, "La solicitud es obligatoria.");
        return artista != null
                && orden.getArtista().getCodigo().equalsIgnoreCase(artista.getCodigo());
    }
}
