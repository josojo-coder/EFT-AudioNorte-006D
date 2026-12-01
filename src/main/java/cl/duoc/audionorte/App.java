package cl.duoc.audionorte;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Punto de entrada JavaFX de AudioNorte.
 * La vista principal y sus controladores se incorporan en las tareas del participante 2.
 */
public class App extends Application {

    private static final String VISTA_PRINCIPAL =
            "/cl/duoc/audionorte/view/main-view.fxml";

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(VISTA_PRINCIPAL));
        Scene scene = new Scene(loader.load());
        stage.setTitle("AudioNorte | Gestión de producción sonora");
        stage.setScene(scene);
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.show();
    }
}
