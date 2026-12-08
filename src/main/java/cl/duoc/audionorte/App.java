package cl.duoc.audionorte;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.DialogPane;
import javafx.stage.Stage;

import java.net.URL;

public class App extends Application {

    public static final String VISTA_PRINCIPAL = "/cl/duoc/audionorte/view/main-view.fxml";
    public static final String VISTA_FORMULARIO = "/cl/duoc/audionorte/view/formulario-view.fxml";
    public static final String VISTA_ARTISTA = "/cl/duoc/audionorte/view/artista-dialog.fxml";
    public static final String HOJA_ESTILOS = "/cl/duoc/audionorte/css/audionorte.css";

    @Override
    public void start(Stage stage) throws Exception {
        URL vista = App.class.getResource(VISTA_PRINCIPAL);
        if (vista == null) {
            throw new IllegalStateException("No se encontro la vista principal: " + VISTA_PRINCIPAL);
        }

        Parent root = FXMLLoader.load(vista);
        Scene scene = new Scene(root);
        aplicarEstilo(scene);

        stage.setTitle("AudioNorte - Gestion de produccion sonora");
        stage.setScene(scene);
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.show();
    }

    public static void aplicarEstilo(Scene scene) {
        URL css = App.class.getResource(HOJA_ESTILOS);
        if (css == null) {
            System.err.println("[AudioNorte] No se encontro la hoja de estilos: " + HOJA_ESTILOS);
            return;
        }
        scene.getStylesheets().clear();
        scene.getStylesheets().add(css.toExternalForm());
    }

    /**
     * Aplica la hoja de estilos y la clase visual a un {@link DialogPane}.
     * Los diálogos no comparten la escena principal, por lo que el CSS no se
     * hereda automáticamente.
     */
    public static void aplicarEstilo(DialogPane panel) {
        URL css = App.class.getResource(HOJA_ESTILOS);
        if (css == null) {
            System.err.println("[AudioNorte] No se encontro la hoja de estilos: " + HOJA_ESTILOS);
            return;
        }
        String hoja = css.toExternalForm();
        if (!panel.getStylesheets().contains(hoja)) {
            panel.getStylesheets().add(hoja);
        }
        if (!panel.getStyleClass().contains("dialogo-audionorte")) {
            panel.getStyleClass().add("dialogo-audionorte");
        }
    }
}
