package cl.duoc.audionorte;

import cl.duoc.audionorte.dao.OrdenAudioDAO;
import cl.duoc.audionorte.exception.ValidacionException;
import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.Grabacion;
import cl.duoc.audionorte.model.Mezcla;
import cl.duoc.audionorte.model.OrdenAudio;
import cl.duoc.audionorte.repository.OrdenAudioRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PruebasModelo {

    private static int aprobadas;
    private static int fallidas;

    private PruebasModelo() {
    }

    public static void main(String[] args) {
        probarCalculos();
        probarValidaciones();
        probarEstadosR1();
        probarBusqueda();
        probarRepositorySinBase();

        System.out.println();
        System.out.println("Pruebas aprobadas: " + aprobadas);
        System.out.println("Pruebas fallidas:  " + fallidas);
        if (fallidas > 0) {
            System.exit(1);
        }
    }

    private static void probarCalculos() {
        Artista artista = artistaDemo();
        Grabacion grabacion = new Grabacion(0, "AUD-0001", "EP debut", 2,
                artista, 10, Grabacion.ESTEREO);
        verificar("Grabación estéreo 2x10 = $3.000", grabacion.calcularValor() == 3_000.0);
        verificar("Resumen de grabación incluye el total",
                grabacion.obtenerResumen().contains("3.000"));

        Mezcla mezcla = new Mezcla(0, "AUD-0002", "Sincronización", 3,
                artista, Mezcla.INSTRUMENTAL, Mezcla.MASTERIZADA);
        verificar("Mezcla instrumental masterizada 3x4000 = $12.000",
                mezcla.calcularValor() == 12_000.0);
        verificar("Resumen de mezcla incluye el total",
                mezcla.obtenerResumen().contains("12.000"));

        Grabacion mono = new Grabacion(0, "AUD-0003", "Maqueta", 1,
                artista, 4, Grabacion.MONO);
        verificar("Grabación mono 1x4x50 = $200", mono.calcularValor() == 200.0);

        Mezcla vozDigital = new Mezcla(0, "AUD-0004", "Single", 2,
                artista, Mezcla.VOZ, Mezcla.DIGITAL);
        verificar("Mezcla voz digital 2x2000 = $4.000", vozDigital.calcularValor() == 4_000.0);
    }

    private static void probarValidaciones() {
        Artista artista = artistaDemo();
        esperarError("Código de solicitud inválido",
                () -> new Grabacion(0, "AUD-1", "x", 1, artista, 1, Grabacion.MONO));
        esperarError("Sesiones en 0",
                () -> new Grabacion(0, "AUD-0010", "x", 0, artista, 1, Grabacion.MONO));
        esperarError("Sesiones sobre 100",
                () -> new Grabacion(0, "AUD-0011", "x", 101, artista, 1, Grabacion.MONO));
        esperarError("Pistas en 0",
                () -> new Grabacion(0, "AUD-0012", "x", 1, artista, 0, Grabacion.MONO));
        esperarError("Pistas sobre 500",
                () -> new Grabacion(0, "AUD-0013", "x", 1, artista, 501, Grabacion.MONO));
        esperarError("Descripción vacía",
                () -> new Grabacion(0, "AUD-0014", "   ", 1, artista, 1, Grabacion.MONO));
        esperarError("Formato nulo",
                () -> new Grabacion(0, "AUD-0015", "x", 1, artista, 1, null));
        esperarError("Género nulo",
                () -> new Mezcla(0, "AUD-0016", "x", 1, artista, null, Mezcla.DIGITAL));
        esperarError("Entrega nula",
                () -> new Mezcla(0, "AUD-0017", "x", 1, artista, Mezcla.VOZ, null));
        esperarError("Código de artista inválido",
                () -> new Artista(0, "ENT-1", "Nombre", "correo@ficticio.cl"));
        esperarError("Correo inválido",
                () -> new Artista(0, "ENT-0001", "Nombre", "correo-sin-arroba"));
    }

    private static void probarEstadosR1() {
        Artista artista = artistaDemo();
        OrdenAudio orden = new Grabacion(0, "AUD-0020", "Estados", 1,
                artista, 1, Grabacion.MONO);

        verificar("Solicitud nueva inicia Pendiente",
                OrdenAudio.PENDIENTE.equals(orden.getEstado()));
        orden.avanzarEstado();
        verificar("Pendiente avanza a En proceso",
                OrdenAudio.EN_PROCESO.equals(orden.getEstado()));
        orden.avanzarEstado();
        verificar("En proceso avanza a Finalizada",
                OrdenAudio.FINALIZADA.equals(orden.getEstado()));
        verificar("La solicitud finalizada queda bloqueada", orden.esFinalizada());
        esperarError("No se puede avanzar desde Finalizada", orden::avanzarEstado);
    }

    private static void probarBusqueda() {
        DaoEnMemoria dao = new DaoEnMemoria();
        OrdenAudioRepository repository = new OrdenAudioRepository(dao);
        Artista artista = artistaDemo();
        Grabacion orden = new Grabacion(0, "AUD-0030", "Búsqueda", 1,
                artista, 3, Grabacion.MONO);
        repository.registrar(orden);

        verificar("Búsqueda por código", repository.buscar("AUD-0030").size() == 1);
        verificar("Búsqueda por nombre de artista sin distinguir mayúsculas",
                repository.buscar("luz").size() == 1);
        verificar("Búsqueda vacía devuelve coincidencia", repository.buscar("  ").size() == 1);
        verificar("Búsqueda por entidad Artista", repository.buscar(artista).size() == 1);
    }

    private static void probarRepositorySinBase() {
        DaoEnMemoria dao = new DaoEnMemoria();
        OrdenAudioRepository repository = new OrdenAudioRepository(dao);
        Artista artista = artistaDemo();

        Grabacion orden = new Grabacion(0, "AUD-0040", "Repository", 1,
                artista, 2, Grabacion.MONO);
        repository.registrar(orden);
        verificar("Repository asigna id al registrar", orden.getId() == 1);
        verificar("Repository lista la solicitud", repository.listar().size() == 1);

        esperarError("Repository rechaza código duplicado",
                () -> repository.registrar(new Grabacion(0, "AUD-0040", "Duplicada", 1,
                        artista, 2, Grabacion.MONO)));

        repository.avanzarEstado(orden.getId());
        verificar("Repository avanza a En proceso",
                OrdenAudio.EN_PROCESO.equals(repository.listar().getFirst().getEstado()));
        repository.avanzarEstado(orden.getId());
        verificar("Repository avanza a Finalizada",
                OrdenAudio.FINALIZADA.equals(repository.listar().getFirst().getEstado()));

        esperarError("Repository bloquea edición de finalizada",
                () -> repository.actualizar(orden));
        esperarError("Repository bloquea eliminación de finalizada",
                () -> repository.eliminar(orden.getId()));

        Grabacion editable = new Grabacion(0, "AUD-0041", "Editable", 1,
                artista, 2, Grabacion.MONO);
        repository.registrar(editable);
        Grabacion conEstadoCambiado = new Grabacion(editable.getId(), "AUD-0041",
                "Editable", 2, OrdenAudio.EN_PROCESO, artista, 2, Grabacion.MONO);
        esperarError("La edición no puede cambiar el estado",
                () -> repository.actualizar(conEstadoCambiado));

        Mezcla conTipoCambiado = new Mezcla(editable.getId(), "AUD-0041",
                "Editable", 1, OrdenAudio.PENDIENTE, artista, Mezcla.VOZ, Mezcla.DIGITAL);
        esperarError("La edición no puede cambiar el tipo",
                () -> repository.actualizar(conTipoCambiado));
    }

    private static Artista artistaDemo() {
        return new Artista(1, "ENT-0001", "Luz Austral", "luz.austral@correo-ficticio.cl");
    }

    private static void verificar(String nombre, boolean condicion) {
        if (condicion) {
            aprobadas++;
            System.out.println("[OK]   " + nombre);
        } else {
            fallidas++;
            System.out.println("[FALLA] " + nombre);
        }
    }

    private static void esperarError(String nombre, Runnable accion) {
        try {
            accion.run();
            fallidas++;
            System.out.println("[FALLA] " + nombre + " (no se lanzó la excepción)");
        } catch (ValidacionException e) {
            aprobadas++;
            System.out.println("[OK]   " + nombre + " → " + e.getMessage());
        }
    }

    private static final class DaoEnMemoria implements OrdenAudioDAO {

        private final List<OrdenAudio> datos = new ArrayList<>();
        private final List<Artista> artistas = new ArrayList<>();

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
            orden.setId(datos.size() + 1);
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
