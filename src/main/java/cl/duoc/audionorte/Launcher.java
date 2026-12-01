package cl.duoc.audionorte;

import javafx.application.Application;

/** Lanzador separado para evitar problemas de módulos al iniciar JavaFX. */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
