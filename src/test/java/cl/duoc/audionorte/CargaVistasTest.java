package cl.duoc.audionorte;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba de humo de las vistas FXML: comprueba que los tres archivos cargan y
 * que todos los {@code fx:id} usados por {@link cl.duoc.audionorte.controller.MainController}
 * existen en el namespace. No requiere MySQL.
 */
class CargaVistasTest {

    @Test
    void cargaLasTresVistasYCableaLosIdentificadores() throws Exception {
        Platform.startup(() -> { });
        CountDownLatch listo = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();

        Platform.runLater(() -> {
            try {
                Map<String, Object> principal = cargar(App.VISTA_PRINCIPAL);
                comprobar(principal, List.of(
                        "tablaSolicitudes", "colCodigo", "colTipo", "colEntidad",
                        "colEstado", "colValor", "txtBuscar", "lblResumen", "lblMensaje",
                        "btnNueva", "btnEditar", "btnEliminar", "btnAvanzar", "btnRefrescar"));
                assertNotNull(((Button) principal.get("btnNueva")).getOnAction(),
                        "btnNueva no tiene accion enlazada");
                assertNotNull(((Button) principal.get("btnRefrescar")).getOnAction(),
                        "btnRefrescar no tiene accion enlazada");

                Map<String, Object> formulario = cargar(App.VISTA_FORMULARIO);
                comprobar(formulario, List.of(
                        "txtCodigo", "txtDescripcion", "txtSesiones", "cmbTipo",
                        "cmbArtista", "panelGrabacion", "txtPistas", "cmbFormato",
                        "panelMezcla", "cmbGenero", "cmbEntrega", "lblTitulo",
                        "lblEstado", "lblTituloPropio", "lblValor", "lblResumenTipo",
                        "lblResumenArtista", "lblResumenSesiones", "lblMensaje",
                        "btnGuardar", "btnCancelar", "btnNuevoArtista"));

                Map<String, Object> artista = cargar(App.VISTA_ARTISTA);
                comprobar(artista, List.of("txtCodigo", "txtNombre", "txtCorreo", "lblError"));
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

    private static Map<String, Object> cargar(String ruta) throws Exception {
        URL url = App.class.getResource(ruta);
        assertNotNull(url, "No se encontró " + ruta);
        FXMLLoader loader = new FXMLLoader(url);
        assertNotNull(loader.load(), "La vista " + ruta + " no produjo una raíz");
        return loader.getNamespace();
    }

    private static void comprobar(Map<String, Object> namespace, List<String> ids) {
        for (String id : ids) {
            assertNotNull(namespace.get(id), "Falta #" + id);
        }
    }
}
