package cl.duoc.audionorte.repository;

import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.OrdenAudio;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Contrato de la fachada de negocio para las solicitudes de AudioNorte.
 *
 * <p>El controlador depende de esta interfaz, igual que el proyecto de
 * referencia de Capacitación usa {@code CursoRepository}. La implementación
 * concreta vive en {@link OrdenAudioRepositoryImpl} y recibe el DAO por
 * inyección, lo que permite probar la lógica sin MySQL.</p>
 */
public interface OrdenAudioRepository {

    List<OrdenAudio> listar();

    List<Artista> listarArtistas();

    Optional<OrdenAudio> obtenerPorCodigo(String codigo);

    List<OrdenAudio> buscar(String texto);

    List<OrdenAudio> buscar(Artista artista);

    void registrar(OrdenAudio orden);

    void actualizar(OrdenAudio orden);

    void eliminar(int id);

    OrdenAudio avanzarEstado(int id);

    /**
     * Compara una solicitud con el texto del buscador según RF3: código de la
     * solicitud o nombre de la entidad relacionada. Es estática y pública para
     * que la vista use exactamente la misma regla que el repositorio y no
     * duplique lógica de filtrado.
     */
    static boolean coincide(OrdenAudio orden, String texto) {
        if (orden == null) {
            return false;
        }
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase(Locale.ROOT);
        String artista = orden.getArtista() == null
                ? ""
                : orden.getArtista().getNombre();
        return orden.getCodigo().toLowerCase(Locale.ROOT).contains(buscado)
                || artista.toLowerCase(Locale.ROOT).contains(buscado);
    }

    static boolean coincide(OrdenAudio orden, Artista artista) {
        return orden != null
                && artista != null
                && orden.getArtista() != null
                && orden.getArtista().getCodigo().equalsIgnoreCase(artista.getCodigo());
    }
}
