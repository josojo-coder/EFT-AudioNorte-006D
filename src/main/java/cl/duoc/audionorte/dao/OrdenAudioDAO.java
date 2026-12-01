package cl.duoc.audionorte.dao;

import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.OrdenAudio;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia. El Repository depende de esta interfaz y no de la
 * implementación concreta, lo que permite inyectar MySQL, Oracle o un doble de prueba.
 */
public interface OrdenAudioDAO {

    List<OrdenAudio> obtenerTodos();

    List<Artista> obtenerArtistas();

    Optional<OrdenAudio> obtenerPorCodigo(String codigo);

    boolean existeCodigo(String codigo);

    /** Inserta la solicitud y, si el artista tiene id 0, lo registra en la misma transacción. */
    void insertar(OrdenAudio orden);

    void actualizar(OrdenAudio orden);

    void eliminar(int id);
}
