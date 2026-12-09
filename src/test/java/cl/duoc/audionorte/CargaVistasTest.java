package cl.duoc.audionorte;

import cl.duoc.audionorte.controller.ArtistaDialogController;
import cl.duoc.audionorte.controller.FormularioController;
import cl.duoc.audionorte.controller.MainController;
import cl.duoc.audionorte.exception.ValidacionException;
import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.Grabacion;
import cl.duoc.audionorte.model.OrdenAudio;
import cl.duoc.audionorte.repository.OrdenAudioRepository;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba de humo de las vistas FXML: comprueba que los tres archivos cargan,
 * que declaran su controlador, que todos los {@code fx:id} existen en el
 * namespace y que los botones principales tienen acción enlazada.
 * No requiere MySQL.
 */
class CargaVistasTest {

    @Test
    void cargaLasTresVistasYCableaLosIdentificadores() throws Exception {
        Platform.startup(() -> { });
        CountDownLatch listo = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();

        Platform.runLater(() -> {
            try {
                Vista principal = cargar(App.VISTA_PRINCIPAL);
                comprobar(principal.namespace(), List.of(
                        "tablaSolicitudes", "colCodigo", "colTipo", "colEntidad",
                        "colEstado", "colValor", "txtBuscar", "lblResumen", "lblMensaje",
                        "btnNueva", "btnEditar", "btnEliminar", "btnAvanzar", "btnRefrescar"));
                assertInstanceOf(MainController.class, principal.controlador(),
                        "La vista principal debe usar MainController");
                assertNotNull(((Button) principal.namespace().get("btnNueva")).getOnAction(),
                        "btnNueva no tiene accion enlazada");
                assertNotNull(((Button) principal.namespace().get("btnRefrescar")).getOnAction(),
                        "btnRefrescar no tiene accion enlazada");

                Vista formulario = cargar(App.VISTA_FORMULARIO);
                comprobar(formulario.namespace(), List.of(
                        "txtCodigo", "txtDescripcion", "txtSesiones", "cmbTipo",
                        "cmbArtista", "panelGrabacion", "txtPistas", "cmbFormato",
                        "panelMezcla", "cmbGenero", "cmbEntrega", "lblTitulo",
                        "lblEstado", "lblTituloPropio", "lblValor", "lblResumenTipo",
                        "lblResumenArtista", "lblResumenSesiones", "lblMensaje",
                        "btnGuardar", "btnCancelar", "btnNuevoArtista"));
                assertInstanceOf(FormularioController.class, formulario.controlador(),
                        "El formulario debe inyectarse en FormularioController");

                Vista artista = cargar(App.VISTA_ARTISTA);
                comprobar(artista.namespace(), List.of("txtCodigo", "txtNombre", "txtCorreo", "lblError"));
                assertInstanceOf(ArtistaDialogController.class, artista.controlador(),
                        "El dialogo debe inyectarse en ArtistaDialogController");

                ArtistaDialogController artistaCtrl =
                        (ArtistaDialogController) artista.controlador();
                TextField txtArtistaCodigo = (TextField) artista.namespace().get("txtCodigo");
                TextField txtArtistaNombre = (TextField) artista.namespace().get("txtNombre");
                TextField txtArtistaCorreo = (TextField) artista.namespace().get("txtCorreo");

                artistaCtrl.setCodigoSugerido("ENT-0007");
                assertEquals("ENT-0007", txtArtistaCodigo.getText(),
                        "El codigo sugerido debe transferirse al dialogo");
                txtArtistaNombre.setText("Trío Pacífico");
                txtArtistaCorreo.setText("contacto@triopacifico.cl");
                Artista construido = artistaCtrl.construirArtista();
                assertEquals("ENT-0007", construido.getCodigo());
                assertEquals("Trío Pacífico", construido.getNombre());
                assertEquals(construido, artistaCtrl.getArtista(),
                        "El artista construido debe quedar disponible para el formulario");

                artistaCtrl.setArtistasExistentes(List.of(construido));
                assertThrows(ValidacionException.class, artistaCtrl::construirArtista,
                        "El dialogo debe rechazar codigo o correo de artista duplicado");

                Artista artistaDemo = new Artista(0, "ENT-0001", "Luz Austral",
                        "contacto@luzaustral.cl");
                RepositorioFalso repositorio = new RepositorioFalso(artistaDemo);

                FormularioController formularioCtrl =
                        (FormularioController) formulario.controlador();
                formularioCtrl.setContexto(null, "AUD-0042", repositorio);

                assertEquals("AUD-0042",
                        ((TextField) formulario.namespace().get("txtCodigo")).getText(),
                        "El codigo sugerido debe transferirse al formulario");
                assertEquals("Nueva solicitud",
                        ((Label) formulario.namespace().get("lblTitulo")).getText());
                assertEquals("Pendiente",
                        ((Label) formulario.namespace().get("lblEstado")).getText());
                assertEquals(1,
                        ((ComboBox<?>) formulario.namespace().get("cmbArtista")).getItems().size(),
                        "El formulario debe listar los artistas del Repository");

                ((Button) formulario.namespace().get("btnGuardar")).fire();
                String mensaje = ((Label) formulario.namespace().get("lblMensaje")).getText();
                assertNotNull(mensaje, "La validacion debe mostrar un mensaje");
                assertTrue(mensaje.contains("tipo"),
                        "Sin tipo, la validacion debe rechazar el guardado: " + mensaje);

                Grabacion original = new Grabacion(5, "AUD-0001", "EP debut", 2,
                        artistaDemo, 10, Grabacion.ESTEREO);
                formularioCtrl.setContexto(original, "AUD-0042", repositorio);
                assertEquals("Editar AUD-0001",
                        ((Label) formulario.namespace().get("lblTitulo")).getText());
                assertTrue(((TextField) formulario.namespace().get("txtCodigo")).isDisabled(),
                        "El codigo debe quedar bloqueado en edicion");
                assertTrue(((ComboBox<?>) formulario.namespace().get("cmbTipo")).isDisabled(),
                        "El tipo debe quedar bloqueado en edicion");
            } catch (Throwable t) {
                error.set(t);
            } finally {
                listo.countDown();
            }
        });

        assertTrue(listo.await(30, TimeUnit.SECONDS), "La carga de vistas no terminó");
        assertNull(error.get(), () -> "Error al cargar FXML: " + error.get());
        Platform.exit();
    }

    private record Vista(Map<String, Object> namespace, Object controlador) {
    }

    private static Vista cargar(String ruta) throws Exception {
        URL url = App.class.getResource(ruta);
        assertNotNull(url, "No se encontró " + ruta);
        FXMLLoader loader = new FXMLLoader(url);
        assertNotNull(loader.load(), "La vista " + ruta + " no produjo una raíz");
        assertNotNull(loader.getController(), "La vista " + ruta + " no declaró fx:controller");
        return new Vista(loader.getNamespace(), loader.getController());
    }

    private static void comprobar(Map<String, Object> namespace, List<String> ids) {
        for (String id : ids) {
            assertNotNull(namespace.get(id), "Falta #" + id);
        }
    }

    /**
     * Repository mínimo para probar la transferencia de datos sin MySQL.
     * Solo se usa {@code listarArtistas()}; el resto del contrato no se invoca.
     */
    private static final class RepositorioFalso implements OrdenAudioRepository {

        private final List<Artista> artistas;

        private RepositorioFalso(Artista... artistas) {
            this.artistas = List.of(artistas);
        }

        @Override
        public List<OrdenAudio> listar() {
            return List.of();
        }

        @Override
        public List<Artista> listarArtistas() {
            return artistas;
        }

        @Override
        public Optional<OrdenAudio> obtenerPorCodigo(String codigo) {
            return Optional.empty();
        }

        @Override
        public List<OrdenAudio> buscar(String texto) {
            return List.of();
        }

        @Override
        public List<OrdenAudio> buscar(Artista artista) {
            return List.of();
        }

        @Override
        public void registrar(OrdenAudio orden) {
            throw new UnsupportedOperationException("No se usa en esta prueba");
        }

        @Override
        public void actualizar(OrdenAudio orden) {
            throw new UnsupportedOperationException("No se usa en esta prueba");
        }

        @Override
        public void eliminar(int id) {
            throw new UnsupportedOperationException("No se usa en esta prueba");
        }

        @Override
        public OrdenAudio avanzarEstado(int id) {
            throw new UnsupportedOperationException("No se usa en esta prueba");
        }
    }
}
