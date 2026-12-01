module cl.duoc.audionorte {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports cl.duoc.audionorte;

    opens cl.duoc.audionorte to javafx.fxml;
}
