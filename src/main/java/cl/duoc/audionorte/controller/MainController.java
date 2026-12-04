package cl.duoc.audionorte.controller;

import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.Grabacion;
import cl.duoc.audionorte.model.Mezcla;
import cl.duoc.audionorte.model.OrdenAudio;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.net.URL;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Controlador de la vista principal (Tarea 11 adaptada al modelo actual).
 */
public class MainController {

    private static final NumberFormat MONEDA =
            NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    @FXML private TableView<OrdenAudio> tablaSolicitudes;
    @FXML private TableColumn<OrdenAudio, String> colCodigo;
    @FXML private TableColumn<OrdenAudio, String> colTipo;
    @FXML private TableColumn<OrdenAudio, String> colEntidad;
    @FXML private TableColumn<OrdenAudio, String> colEstado;
    @FXML private TableColumn<OrdenAudio, Number> colValor;
    @FXML private Button btnNueva;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnRefrescar;
    @FXML private TextField txtBuscar;
    @FXML private Label lblResumen;
    @FXML private Label lblMensaje;

    private final ObservableList<OrdenAudio> datos = FXCollections.observableArrayList();
    private FilteredList<OrdenAudio> filtradas;

    @FXML
    public void initialize() {
        configurarTabla();
        cargarDatosDemostracion();
        configurarFiltro();
        actualizarResumen();
        limpiarMensaje();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(f -> new ReadOnlyStringWrapper(f.getValue().getCodigo()));
        colTipo.setCellValueFactory(f -> new ReadOnlyStringWrapper(f.getValue().getTipo()));
        colEntidad.setCellValueFactory(f -> new ReadOnlyStringWrapper(
                f.getValue().getArtista() != null ? f.getValue().getArtista().getNombre() : ""));
        colEstado.setCellValueFactory(f -> new ReadOnlyStringWrapper(f.getValue().getEstado()));
        colValor.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().calcularValor()));

        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean empty) {
                super.updateItem(estado, empty);
                getStyleClass().removeAll("estado-pendiente", "estado-en-proceso", "estado-finalizada");
                if (empty || estado == null) {
                    setText(null);
                    return;
                }
                setText(estado);
                if ("Pendiente".equals(estado)) {
                    getStyleClass().add("estado-pendiente");
                } else if ("En proceso".equals(estado)) {
                    getStyleClass().add("estado-en-proceso");
                } else if ("Finalizada".equals(estado)) {
                    getStyleClass().add("estado-finalizada");
                }
            }
        });

        colValor.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean empty) {
                super.updateItem(valor, empty);
                setAlignment(Pos.CENTER_RIGHT);
                setText(empty || valor == null ? null : MONEDA.format(valor.doubleValue()));
            }
        });

        tablaSolicitudes.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> actualizarBotones(actual));
    }

    private void cargarDatosDemostracion() {
        datos.clear();
        datos.add(new Grabacion(0, "AUD-0001", "Grabacion estudio principal", 3,
                "Pendiente", new Artista(0, "ENT-0001", "Los Andes Rock", "contacto@losandes.cl"),
                24, "estereo"));
        datos.add(new Mezcla(0, "AUD-0002", "Mezcla single promocional", 1,
                "En proceso", new Artista(0, "ENT-0002", "Valentina Cruz", "valentina@mail.com"),
                "voz", "digital"));
        datos.add(new Grabacion(0, "AUD-0003", "Grabacion en vivo", 2,
                "Finalizada", new Artista(0, "ENT-0003", "Trio del Norte", "trio@norte.cl"),
                16, "mono"));
        tablaSolicitudes.setItems(datos);
    }

    private void configurarFiltro() {
        filtradas = new FilteredList<>(datos, solicitud -> true);
        txtBuscar.textProperty().addListener((obs, anterior, texto) -> {
            String filtro = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
            filtradas.setPredicate(solicitud -> coincide(solicitud, filtro));
            actualizarResumen();
        });
        tablaSolicitudes.setItems(filtradas);
    }

    private boolean coincide(OrdenAudio solicitud, String filtro) {
        if (filtro.isEmpty()) {
            return true;
        }
        String artista = solicitud.getArtista() != null ? solicitud.getArtista().getNombre() : "";
        return solicitud.getCodigo().toLowerCase(Locale.ROOT).contains(filtro)
                || solicitud.getTipo().toLowerCase(Locale.ROOT).contains(filtro)
                || artista.toLowerCase(Locale.ROOT).contains(filtro)
                || solicitud.getEstado().toLowerCase(Locale.ROOT).contains(filtro);
    }

    private void actualizarBotones(OrdenAudio seleccionada) {
        boolean haySeleccion = seleccionada != null;
        btnEditar.setDisable(!haySeleccion);
        btnEliminar.setDisable(!haySeleccion);
        btnAvanzar.setDisable(!haySeleccion || "Finalizada".equals(seleccionada.getEstado()));
    }

    private void actualizarResumen() {
        int total = filtradas == null ? 0 : filtradas.size();
        int pendientes = (int) datos.stream().filter(s -> "Pendiente".equals(s.getEstado())).count();
        int enProceso = (int) datos.stream().filter(s -> "En proceso".equals(s.getEstado())).count();
        int finalizadas = (int) datos.stream().filter(s -> "Finalizada".equals(s.getEstado())).count();
        lblResumen.setText(total + " solicitudes | Pendientes: " + pendientes
                + " | En proceso: " + enProceso + " | Finalizadas: " + finalizadas);
    }

    @FXML
    private void onNueva() {
        mostrarInfo("Nueva solicitud",
                "La creacion de solicitudes se integra en la siguiente tarea (Tarea 12).");
    }

    @FXML
    private void onEditar() {
        OrdenAudio seleccionada = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Editar solicitud", "Seleccione una solicitud de la tabla.");
            return;
        }
        mostrarInfo("Editar solicitud", "Edicion de: " + seleccionada.getCodigo());
    }

    @FXML
    private void onEliminar() {
        OrdenAudio seleccionada = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Eliminar solicitud", "Seleccione una solicitud de la tabla.");
            return;
        }
        datos.remove(seleccionada);
        limpiarSeleccion();
        actualizarResumen();
        mostrarMensaje("Solicitud " + seleccionada.getCodigo() + " eliminada de la lista (demo).");
    }

    @FXML
    private void onAvanzar() {
        OrdenAudio seleccionada = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Avanzar estado", "Seleccione una solicitud de la tabla.");
            return;
        }
        if ("Finalizada".equals(seleccionada.getEstado())) {
            mostrarAlerta("Avanzar estado", "La solicitud ya esta finalizada.");
            return;
        }
        try {
            seleccionada.avanzarEstado();
            tablaSolicitudes.refresh();
            actualizarResumen();
            actualizarBotones(seleccionada);
            mostrarMensaje("La solicitud " + seleccionada.getCodigo()
                    + " avanzo a " + seleccionada.getEstado() + ".");
        } catch (RuntimeException e) {
            mostrarAlerta("No se pudo avanzar el estado", e.getMessage());
        }
    }

    @FXML
    private void onRefrescar() {
        tablaSolicitudes.refresh();
        actualizarResumen();
        mostrarMensaje("Tabla actualizada.");
    }

    private void limpiarSeleccion() {
        tablaSolicitudes.getSelectionModel().clearSelection();
        actualizarBotones(null);
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }

    private void limpiarMensaje() {
        lblMensaje.setText(" ");
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarInfo(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
