package cl.duoc.audionorte.repository;

import cl.duoc.audionorte.dao.OrdenAudioDAO;
import cl.duoc.audionorte.dao.OrdenAudioMySqlDAO;
import cl.duoc.audionorte.exception.ValidacionException;
import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.Busqueda;
import cl.duoc.audionorte.model.Estado;
import cl.duoc.audionorte.model.OrdenAudio;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Fachada de negocio entre los controladores y la persistencia. Centraliza las
 * operaciones, aplica R1 y depende únicamente del contrato {@link OrdenAudioDAO}.
 */
public class OrdenAudioRepository {

    private final OrdenAudioDAO dao;

    public OrdenAudioRepository() {
        this(new OrdenAudioMySqlDAO());
    }

    /** Permite inyectar la implementación (MySQL, Oracle o un doble de prueba). */
    public OrdenAudioRepository(OrdenAudioDAO dao) {
        this.dao = Objects.requireNonNull(dao, "El DAO es obligatorio.");
    }

    public List<OrdenAudio> listar() {
        return dao.obtenerTodos();
    }

    public List<Artista> listarArtistas() {
        return dao.obtenerArtistas();
    }

    public Optional<OrdenAudio> obtenerPorCodigo(String codigo) {
        return dao.obtenerPorCodigo(codigo);
    }

    /** Sobrecarga 1: búsqueda por código o nombre de la entidad relacionada. */
    public List<OrdenAudio> buscar(String texto) {
        return dao.obtenerTodos().stream()
                .filter(orden -> Busqueda.coincide(orden, texto))
                .toList();
    }

    /** Sobrecarga 2: búsqueda por la entidad Artista seleccionada. */
    public List<OrdenAudio> buscar(Artista artista) {
        return dao.obtenerTodos().stream()
                .filter(orden -> Busqueda.coincide(orden, artista))
                .toList();
    }

    public void registrar(OrdenAudio orden) {
        if (orden == null) {
            throw new ValidacionException("La solicitud es obligatoria.");
        }
        if (orden.getEstado() != Estado.PENDIENTE) {
            throw new ValidacionException(
                    "Toda solicitud nueva debe registrarse en estado Pendiente.");
        }
        if (!OrdenAudio.codigoValido(orden.getCodigo())) {
            throw new ValidacionException(
                    "El código de la solicitud debe tener el formato AUD-0000.");
        }
        if (dao.existeCodigo(orden.getCodigo())) {
            throw new ValidacionException(
                    "El código " + orden.getCodigo() + " ya está registrado.");
        }
        dao.insertar(orden);
    }

    public void actualizar(OrdenAudio orden) {
        if (orden == null) {
            throw new ValidacionException("La solicitud es obligatoria.");
        }
        OrdenAudio actual = buscarPorId(orden.getId());
        validarNoFinalizada(actual);
        if (!actual.getCodigo().equalsIgnoreCase(orden.getCodigo())) {
            throw new ValidacionException("El código de la solicitud es inmutable.");
        }
        if (!actual.getClass().equals(orden.getClass())) {
            throw new ValidacionException("No se puede cambiar el tipo de una solicitud registrada.");
        }
        if (actual.getEstado() != orden.getEstado()) {
            throw new ValidacionException(
                    "El estado solo puede cambiar mediante la acción de avance.");
        }
        if (orden.getArtista() == null || orden.getArtista().getId() <= 0) {
            throw new ValidacionException(
                    "La solicitud debe estar asociada a un artista registrado.");
        }
        dao.actualizar(orden);
    }

    public void eliminar(int id) {
        OrdenAudio actual = buscarPorId(id);
        validarNoFinalizada(actual);
        dao.eliminar(id);
    }

    /** Avanza exactamente un estado y persiste el cambio (R1). */
    public OrdenAudio avanzarEstado(int id) {
        OrdenAudio actual = buscarPorId(id);
        validarNoFinalizada(actual);
        actual.avanzarEstado();
        dao.actualizar(actual);
        return actual;
    }

    private OrdenAudio buscarPorId(int id) {
        return dao.obtenerTodos().stream()
                .filter(orden -> orden.getId() == id)
                .findFirst()
                .orElseThrow(() -> new ValidacionException(
                        "No existe la solicitud con id " + id + "."));
    }

    private void validarNoFinalizada(OrdenAudio orden) {
        if (orden.esFinalizada()) {
            throw new ValidacionException(
                    "La solicitud " + orden.getCodigo()
                            + " está finalizada y no puede editarse ni eliminarse (R1).");
        }
    }
}
