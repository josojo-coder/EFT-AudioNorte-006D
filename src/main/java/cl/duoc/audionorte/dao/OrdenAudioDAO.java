package cl.duoc.audionorte.dao;

import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.OrdenAudio;

import java.util.List;
import java.util.Optional;

public interface OrdenAudioDAO {

    List<OrdenAudio> obtenerTodos();

    List<Artista> obtenerArtistas();

    Optional<OrdenAudio> obtenerPorCodigo(String codigo);

    boolean existeCodigo(String codigo);

    void insertar(OrdenAudio orden);

    void actualizar(OrdenAudio orden);

    void eliminar(int id);
}
