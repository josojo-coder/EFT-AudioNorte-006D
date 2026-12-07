module cl.duoc.audionorte {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    // Módulo automático del driver JDBC: sin esta directiva el ServiceLoader de
    // java.sql no resuelve el driver en el module-path y la app no conecta.
    requires mysql.connector.j;

    exports cl.duoc.audionorte;
    exports cl.duoc.audionorte.controller;
    exports cl.duoc.audionorte.model;
    exports cl.duoc.audionorte.dao;
    exports cl.duoc.audionorte.repository;
    exports cl.duoc.audionorte.exception;

    opens cl.duoc.audionorte to javafx.fxml;
    opens cl.duoc.audionorte.controller to javafx.fxml;
}
