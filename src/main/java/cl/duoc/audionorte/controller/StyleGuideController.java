package cl.duoc.audionorte.controller;

import cl.duoc.audionorte.App;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.Stage;
import javafx.scene.control.Button;

/**
 * Controlador de la guía de estilos.
 * Permite revisar la paleta, la tipografía y los componentes del tema, y
 * copiar la ruta de la hoja CSS para integrarla en el proyecto definitivo.
 */
public class StyleGuideController {

    @FXML private Label lblCopiado;
    @FXML private Button btnVolver;

    @FXML
    private void onCopiarRuta() {
        ClipboardContent contenido = new ClipboardContent();
        contenido.putString(App.HOJA_ESTILOS);
        Clipboard.getSystemClipboard().setContent(contenido);
        lblCopiado.setText("Ruta copiada: " + App.HOJA_ESTILOS);
    }

    @FXML
    private void onVolver() {
        if (btnVolver.getScene() != null && btnVolver.getScene().getWindow() instanceof Stage stage) {
            stage.close();
        }
    }
}
