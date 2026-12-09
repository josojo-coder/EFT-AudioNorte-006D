package cl.duoc.audionorte;

import cl.duoc.audionorte.dao.OrdenAudioDAO;
import cl.duoc.audionorte.exception.ValidacionException;
import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.Grabacion;
import cl.duoc.audionorte.model.Mezcla;
import cl.duoc.audionorte.model.OrdenAudio;
import cl.duoc.audionorte.repository.OrdenAudioRepository;
import cl.duoc.audionorte.repository.OrdenAudioRepositoryImpl;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas automatizadas del modelo y del repositorio para el Caso 04 AudioNorte.
 *
 * <p>No requieren MySQL: el repositorio se construye con un DAO en memoria.
 * Cubren C1–C8, RF1–RF6, R1 y las validaciones del caso.</p>
 */
class PruebasModeloTest {

    @Test
    void calculaValoresDeLosEjemplosDelCaso() {
        Artista artista = artistaDemo();

        Grabacion grabacion = new Grabacion(0, "AUD-0001", "EP debut", 2,
                artista, 10, Grabacion.ESTEREO);
        assertEquals(3_000.0, grabacion.calcularValor());
        assertTrue(grabacion.obtenerResumen().contains("3.000"));

        Mezcla mezcla = new Mezcla(0, "AUD-0002", "Sincronización", 3,
                artista, Mezcla.INSTRUMENTAL, Mezcla.MASTERIZADA);
        assertEquals(12_000.0, mezcla.calcularValor());
        assertTrue(mezcla.obtenerResumen().contains("12.000"));

        Grabacion mono = new Grabacion(0, "AUD-0003", "Maqueta", 1,
                artista, 4, Grabacion.MONO);
        assertEquals(200.0, mono.calcularValor());

        Mezcla vozDigital = new Mezcla(0, "AUD-0004", "Single", 2,
                artista, Mezcla.VOZ, Mezcla.DIGITAL);
        assertEquals(4_000.0, vozDigital.calcularValor());
    }

    @Test
    void calculaElValorDeFormaPolimorficaEnUnaColeccionTipada() {
        Artista artista = artistaDemo();
        List<OrdenAudio> ordenes = List.of(
                new Grabacion(0, "AUD-0001", "EP", 2, artista, 10, Grabacion.ESTEREO),
                new Mezcla(0, "AUD-0002", "Mezcla", 3,
                        artista, Mezcla.INSTRUMENTAL, Mezcla.MASTERIZADA));

        double total = ordenes.stream().mapToDouble(OrdenAudio::calcularValor).sum();
        assertEquals(15_000.0, total);
        assertTrue(ordenes.get(0).obtenerResumen().contains("Grabacion"));
        assertTrue(ordenes.get(1).obtenerResumen().contains("Mezcla"));
    }

    @Test
    void validaCodigoYDescripcion() {
        Artista artista = artistaDemo();
        assertAll(
                () -> assertThrows(ValidacionException.class,
                        () -> new Grabacion(0, "AUD-1", "x", 1,
                                artista, 1, Grabacion.MONO)),
                () -> assertThrows(ValidacionException.class,
                        () -> new Grabacion(0, "AUD-12345", "x", 1,
                                artista, 1, Grabacion.MONO)),
                () -> assertThrows(ValidacionException.class,
                        () -> new Grabacion(0, "AUD-0010", "   ", 1,
                                artista, 1, Grabacion.MONO)),
                () -> assertThrows(ValidacionException.class,
                        () -> new Grabacion(0, "AUD-0011", null, 1,
                                artista, 1, Grabacion.MONO)),
                () -> assertThrows(ValidacionException.class,
                        () -> new Grabacion(0, "AUD-0012", "x".repeat(201), 1,
                                artista, 1, Grabacion.MONO)),
                () -> assertFalse(OrdenAudio.codigoValido("AUD-000")),
                () -> assertTrue(OrdenAudio.codigoValido("AUD-0001")));
    }

    @Test
    void validaSesionesYRangosPropiosDeCadaTipo() {
        Artista artista = artistaDemo();
        assertAll(
                () -> assertThrows(ValidacionException.class,
                        () -> new Grabacion(0, "AUD-0020", "x", 0,
                                artista, 1, Grabacion.MONO)),
                () -> assertThrows(ValidacionException.class,
                        () -> new Grabacion(0, "AUD-0021", "x", 101,
                                artista, 1, Grabacion.MONO)),
                () -> assertThrows(ValidacionException.class,
                        () -> new Grabacion(0, "AUD-0022", "x", 1,
                                artista, 0, Grabacion.MONO)),
                () -> assertThrows(ValidacionException.class,
                        () -> new Grabacion(0, "AUD-0023", "x", 1,
                                artista, 501, Grabacion.MONO)),
                () -> assertThrows(ValidacionException.class,
                        () -> new Grabacion(0, "AUD-0024", "x", 1,
                                artista, 1, "cuadrafonico")),
                () -> assertThrows(ValidacionException.class,
                        () -> new Mezcla(0, "AUD-0025", "x", 1,
                                artista, "coro", Mezcla.DIGITAL)),
                () -> assertThrows(ValidacionException.class,
                        () -> new Mezcla(0, "AUD-0026", "x", 1,
                                artista, Mezcla.VOZ, "vinilo")));
    }

    @Test
    void validaDatosObligatoriosDelArtistaYDeLaSolicitud() {
        Artista artista = artistaDemo();
        assertAll(
                () -> assertThrows(ValidacionException.class,
                        () -> new Artista(0, "ENT-1", "Nombre", "correo@ficticio.cl")),
                () -> assertThrows(ValidacionException.class,
                        () -> new Artista(0, "ENT-0001", "  ", "correo@ficticio.cl")),
                () -> assertThrows(ValidacionException.class,
                        () -> new Artista(0, "ENT-0002", "Nombre", "   ")),
                () -> assertThrows(ValidacionException.class,
                        () -> new Artista(0, "ENT-0003", "Nombre", "correo-sin-arroba")),
                () -> assertThrows(ValidacionException.class,
                        () -> new Artista(0, "ENT-0004", "N".repeat(101),
                                "correo@ficticio.cl")),
                () -> assertThrows(ValidacionException.class,
                        () -> new Grabacion(0, "AUD-0030", "x", 1,
                                null, 1, Grabacion.MONO)));
    }

    @Test
    void aplicaAvanceSecuencialYBloqueoR1() {
        OrdenAudio orden = new Grabacion(0, "AUD-0040", "Estados", 1,
                artistaDemo(), 1, Grabacion.MONO);

        assertEquals(OrdenAudio.PENDIENTE, orden.getEstado());
        orden.avanzarEstado();
        assertEquals(OrdenAudio.EN_PROCESO, orden.getEstado());
        orden.avanzarEstado();
        assertEquals(OrdenAudio.FINALIZADA, orden.getEstado());
        assertTrue(orden.esFinalizada());
        assertThrows(ValidacionException.class, orden::avanzarEstado);
    }

    @Test
    void rechazaEstadosNoReconocidos() {
        assertThrows(ValidacionException.class,
                () -> OrdenAudio.estadoDesde("Cancelada"));
        assertThrows(ValidacionException.class,
                () -> OrdenAudio.estadoSiguiente(OrdenAudio.FINALIZADA));
    }

    @Test
    void buscaSoloPorCodigoONombreDeArtista() {
        DaoEnMemoria dao = new DaoEnMemoria();
        OrdenAudioRepository repository = new OrdenAudioRepositoryImpl(dao);
        Artista luz = artistaDemo();
        Artista quinta = new Artista(2, "ENT-0002", "Quinta Sur",
                "contacto@quintasur.cl");

        repository.registrar(new Grabacion(0, "AUD-0100", "Grabación", 1,
                luz, 3, Grabacion.MONO));
        repository.registrar(new Mezcla(0, "AUD-0101", "Mezcla", 1,
                quinta, Mezcla.VOZ, Mezcla.DIGITAL));

        assertEquals(1, repository.buscar("AUD-0100").size());
        assertEquals(1, repository.buscar("aud-0101").size());
        assertEquals(1, repository.buscar("luz").size());
        assertEquals(1, repository.buscar("QUINTA SUR").size());
        assertEquals(2, repository.buscar("  ").size());
        assertTrue(repository.buscar("Grabacion").isEmpty());
        assertTrue(repository.buscar("Pendiente").isEmpty());
        assertEquals(1, repository.buscar(luz).size());
    }

    @Test
    void registraSolicitudYRechazaCodigoDuplicadoYEstadoInicialIncorrecto() {
        DaoEnMemoria dao = new DaoEnMemoria();
        OrdenAudioRepository repository = new OrdenAudioRepositoryImpl(dao);
        Artista artista = artistaDemo();

        Grabacion orden = new Grabacion(0, "AUD-0110", "Nueva", 1,
                artista, 2, Grabacion.MONO);
        repository.registrar(orden);
        assertEquals(1, orden.getId());
        assertEquals(1, repository.listar().size());

        assertThrows(ValidacionException.class,
                () -> repository.registrar(new Grabacion(0, "AUD-0110", "Duplicada", 1,
                        artista, 2, Grabacion.MONO)));
        assertThrows(ValidacionException.class,
                () -> repository.registrar(new Grabacion(0, "AUD-0111", "Estado inválido", 1,
                        OrdenAudio.EN_PROCESO, artista, 2, Grabacion.MONO)));
    }

    @Test
    void registraUnArtistaNuevoJuntoConLaSolicitud() {
        DaoEnMemoria dao = new DaoEnMemoria();
        OrdenAudioRepository repository = new OrdenAudioRepositoryImpl(dao);
        Artista nuevo = new Artista(0, "ENT-0009", "Nueva Banda",
                "nueva.banda@correo-ficticio.cl");

        Grabacion orden = new Grabacion(0, "AUD-0120", "Con artista nuevo", 1,
                nuevo, 2, Grabacion.MONO);
        repository.registrar(orden);

        assertTrue(orden.getArtista().getId() > 0);
        assertEquals(1, repository.listarArtistas().size());
        assertEquals("ENT-0009", repository.listarArtistas().getFirst().getCodigo());
    }

    @Test
    void recuperaPorCodigoYListaTodasLasSolicitudes() {
        DaoEnMemoria dao = new DaoEnMemoria();
        OrdenAudioRepository repository = new OrdenAudioRepositoryImpl(dao);
        Artista artista = artistaDemo();
        repository.registrar(new Grabacion(0, "AUD-0130", "Uno", 1,
                artista, 1, Grabacion.MONO));
        repository.registrar(new Mezcla(0, "AUD-0131", "Dos", 1,
                artista, Mezcla.VOZ, Mezcla.DIGITAL));

        assertEquals(2, repository.listar().size());
        assertEquals("Dos", repository.obtenerPorCodigo("AUD-0131")
                .orElseThrow().getDescripcion());
        assertTrue(repository.obtenerPorCodigo("AUD-9999").isEmpty());
    }

    @Test
    void editaSolicitudNoFinalizada() {
        DaoEnMemoria dao = new DaoEnMemoria();
        OrdenAudioRepository repository = new OrdenAudioRepositoryImpl(dao);
        Artista artista = artistaDemo();

        Grabacion orden = new Grabacion(0, "AUD-0140", "Original", 1,
                artista, 2, Grabacion.MONO);
        repository.registrar(orden);

        Grabacion editada = new Grabacion(orden.getId(), "AUD-0140", "Actualizada", 2,
                OrdenAudio.PENDIENTE, artista, 5, Grabacion.ESTEREO);
        repository.actualizar(editada);

        assertEquals("Actualizada", repository.listar().getFirst().getDescripcion());
        assertEquals(1_500.0, repository.listar().getFirst().calcularValor());
    }

    @Test
    void impideCambiarCodigoTipoOEstadoEnLaEdicion() {
        DaoEnMemoria dao = new DaoEnMemoria();
        OrdenAudioRepository repository = new OrdenAudioRepositoryImpl(dao);
        Artista artista = artistaDemo();

        Grabacion orden = new Grabacion(0, "AUD-0150", "Editable", 1,
                artista, 2, Grabacion.MONO);
        repository.registrar(orden);

        Grabacion codigoCambiado = new Grabacion(orden.getId(), "AUD-0151", "Editable", 1,
                OrdenAudio.PENDIENTE, artista, 2, Grabacion.MONO);
        assertThrows(ValidacionException.class, () -> repository.actualizar(codigoCambiado));

        Grabacion estadoCambiado = new Grabacion(orden.getId(), "AUD-0150", "Editable", 2,
                OrdenAudio.EN_PROCESO, artista, 2, Grabacion.MONO);
        assertThrows(ValidacionException.class, () -> repository.actualizar(estadoCambiado));

        Mezcla tipoCambiado = new Mezcla(orden.getId(), "AUD-0150", "Editable", 1,
                OrdenAudio.PENDIENTE, artista, Mezcla.VOZ, Mezcla.DIGITAL);
        assertThrows(ValidacionException.class, () -> repository.actualizar(tipoCambiado));
    }

    @Test
    void eliminaSolicitudesNoFinalizadasYBloqueaFinalizadas() {
        DaoEnMemoria dao = new DaoEnMemoria();
        OrdenAudioRepository repository = new OrdenAudioRepositoryImpl(dao);
        Artista artista = artistaDemo();

        Grabacion orden = new Grabacion(0, "AUD-0160", "Eliminable", 1,
                artista, 2, Grabacion.MONO);
        repository.registrar(orden);
        repository.eliminar(orden.getId());
        assertTrue(repository.listar().isEmpty());
        assertThrows(ValidacionException.class, () -> repository.eliminar(orden.getId()));

        Grabacion finalizada = new Grabacion(0, "AUD-0161", "Final", 1,
                artista, 2, Grabacion.MONO);
        repository.registrar(finalizada);
        repository.avanzarEstado(finalizada.getId());
        repository.avanzarEstado(finalizada.getId());

        assertThrows(ValidacionException.class, () -> repository.eliminar(finalizada.getId()));
        assertThrows(ValidacionException.class, () -> repository.actualizar(finalizada));
    }

    @Test
    void gestionaColeccionTipadaDeSolicitudesEnElModeloArtista() {
        Artista artista = artistaDemo();
        Grabacion grabacion = new Grabacion(1, "AUD-0200", "EP", 2,
                artista, 10, Grabacion.ESTEREO);
        Mezcla mezcla = new Mezcla(2, "AUD-0201", "Single", 1,
                artista, Mezcla.VOZ, Mezcla.DIGITAL);

        assertEquals(2, artista.getOrdenes().size());
        assertEquals(5_000.0, artista.calcularTotalOrdenes());
        assertTrue(artista.eliminarOrden(grabacion.getCodigo()));
        assertFalse(artista.eliminarOrden("AUD-9999"));
        assertEquals(1, artista.getOrdenes().size());
        assertEquals(mezcla.calcularValor(), artista.calcularTotalOrdenes());
    }

    private static Artista artistaDemo() {
        return new Artista(1, "ENT-0001", "Luz Austral",
                "luz.austral@correo-ficticio.cl");
    }

    private static final class DaoEnMemoria implements OrdenAudioDAO {

        private final List<OrdenAudio> datos = new ArrayList<>();
        private final List<Artista> artistas = new ArrayList<>();
        private int siguienteOrdenId = 1;
        private int siguienteArtistaId = 100;

        @Override
        public List<OrdenAudio> obtenerTodos() {
            return new ArrayList<>(datos);
        }

        @Override
        public List<Artista> obtenerArtistas() {
            return new ArrayList<>(artistas);
        }

        @Override
        public Optional<OrdenAudio> obtenerPorCodigo(String codigo) {
            return datos.stream()
                    .filter(orden -> orden.getCodigo().equalsIgnoreCase(codigo))
                    .findFirst();
        }

        @Override
        public boolean existeCodigo(String codigo) {
            return datos.stream()
                    .anyMatch(orden -> orden.getCodigo().equalsIgnoreCase(codigo));
        }

        @Override
        public void insertar(OrdenAudio orden) {
            Artista artista = orden.getArtista();
            if (artista.getId() == 0) {
                artista.setId(siguienteArtistaId++);
                artistas.add(artista);
            }
            orden.setId(siguienteOrdenId++);
            datos.add(orden);
        }

        @Override
        public void actualizar(OrdenAudio orden) {
            for (int i = 0; i < datos.size(); i++) {
                if (datos.get(i).getId() == orden.getId()) {
                    datos.set(i, orden);
                    return;
                }
            }
        }

        @Override
        public void eliminar(int id) {
            datos.removeIf(orden -> orden.getId() == id);
        }
    }
}
