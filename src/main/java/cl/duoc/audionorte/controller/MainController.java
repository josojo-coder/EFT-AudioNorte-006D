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
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Controlador de la vista principal (Tarea 11) integrado con el formulario de
 * la Tarea 12.
 *
 * <p>La TableView y la busqueda se mantienen. El boton Nueva solicitud abre la
 * vista secundaria; al guardar, la solicitud validada se agrega a la tabla de
 * demostracion en memoria. La persistencia real corresponde al DAO/Repository
 * existente y se conecta en una tarea posterior.</p>
 */
public class MainController {

    private static final String ESTADO_FINALIZADA = "Finalizada";

    @FXML private TableView<OrdenAudio> tablaSolicitudes;
    @FXML private TableColumn<OrdenAudio, String> colCodigo;
    @FXML private TableColumn<OrdenAudio, String> colTipo;
    @FXML private TableColumn<OrdenAudio, String> colEntidad;
    @FXML private TableColumn<OrdenAudio, String> colEstado;
    @FXML private TableColumn<OrdenAudio, Number> colValor;

    @FXML private TextField txtBuscar;
    @FXML private Button btnNueva;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnRefrescar;

    @FXML private Label lblResumen;
    @FXML private Label lblMensaje;

    private final ObservableList<OrdenAudio> datos = FXCollections.observableArrayList();
    private final ObservableList<Artista> artistas = FXCollections.observableArrayList();
    private final NumberFormat formatoMoneda =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
    private FilteredList<OrdenAudio> filtrados;

    @FXML
    private void initialize() {
        configurarColumnas();

        filtrados = new FilteredList<>(datos, orden -> true);
        tablaSolicitudes.setItems(filtrados);
        tablaSolicitudes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        txtBuscar.textProperty().addListener((observado, anterior, actual) -> filtrar(actual));
        tablaSolicitudes.getSelectionModel().selectedItemProperty()
                .addListener((observado, anterior, actual) -> actualizarSeleccion(actual));

        cargarDatosDemo();
        actualizarSeleccion(null);
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(fila -> new ReadOnlyStringWrapper(fila.getValue().getCodigo()));
        colTipo.setCellValueFactory(fila -> new ReadOnlyStringWrapper(fila.getValue().getTipo()));
        colEntidad.setCellValueFactory(fila -> new ReadOnlyStringWrapper(
                fila.getValue().getArtista() == null ? "" : fila.getValue().getArtista().getNombre()));
        colEstado.setCellValueFactory(fila -> new ReadOnlyStringWrapper(fila.getValue().getEstado()));
        colValor.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(fila.getValue().calcularValor()));

        colEstado.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean vacio) {
                super.updateItem(estado, vacio);
                getStyleClass().removeAll("estado-pendiente", "estado-en-proceso", "estado-finalizada");
                if (vacio || estado == null) {
                    setText(null);
                    return;
                }
                setText(estado);
                if ("Pendiente".equals(estado)) {
                    getStyleClass().add("estado-pendiente");
                } else if ("En proceso".equals(estado)) {
                    getStyleClass().add("estado-en-proceso");
                } else if (ESTADO_FINALIZADA.equals(estado)) {
                    getStyleClass().add("estado-finalizada");
                }
            }
        });

        colValor.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : formatoMoneda.format(valor.doubleValue()));
                setAlignment(Pos.CENTER_RIGHT);
            }
        });
    }

    private void filtrar(String texto) {
        String busqueda = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        filtrados.setPredicate(orden -> busqueda.isEmpty()
                || orden.getCodigo().toLowerCase(Locale.ROOT).contains(busqueda)
                || orden.getTipo().toLowerCase(Locale.ROOT).contains(busqueda)
                || orden.getEstado().toLowerCase(Locale.ROOT).contains(busqueda)
                || (orden.getArtista() != null
                    && orden.getArtista().getNombre().toLowerCase(Locale.ROOT).contains(busqueda)));
        actualizarResumen();
    }

    private void actualizarResumen() {
        if (filtrados == null) {
            return;
        }
        int visibles = filtrados.size();
        int total = datos.size();
        lblResumen.setText(visibles == total
                ? total + " solicitudes"
                : visibles + " de " + total + " solicitudes");
    }

    private void actualizarSeleccion(OrdenAudio seleccionada) {
        boolean haySeleccion = seleccionada != null;
        boolean finalizada = haySeleccion && ESTADO_FINALIZADA.equals(seleccionada.getEstado());

        btnEditar.setDisable(!haySeleccion || finalizada);
        btnEliminar.setDisable(!haySeleccion || finalizada);
        btnAvanzar.setDisable(!haySeleccion || finalizada);

        if (!haySeleccion) {
            lblMensaje.setText("Datos ficticios de demostracion. "
                    + "Selecciona una solicitud para habilitar las acciones.");
        } else if (finalizada) {
            lblMensaje.setText(seleccionada.getCodigo()
                    + " esta Finalizada: no se puede editar, eliminar ni avanzar (R1).");
        } else {
            lblMensaje.setText("Seleccionada: " + seleccionada.obtenerResumen()
                    + " | Valor calculado: " + formatoMoneda.format(seleccionada.calcularValor()));
        }
    }

    private void cargarDatosDemo() {
        Artista andes = new Artista(0, "ENT-0001", "Los Andes Rock", "contacto@losandesrock.cl");
        Artista solar = new Artista(0, "ENT-0002", "Banda Solar", "produccion@bandasolar.cl");
        Artista trio = new Artista(0, "ENT-0003", "Trio Pacifico", "hola@triopacifico.cl");
        Artista voz = new Artista(0, "ENT-0004", "Voz de Valparaiso", "estudio@vozvalparaiso.cl");
        Artista norte = new Artista(0, "ENT-0005", "Norte Sur", "contacto@nortesur.cl");
        Artista costanera = new Artista(0, "ENT-0006", "Estudio Costanera", "equipo@estudiocostanera.cl");

        artistas.setAll(andes, solar, trio, voz, norte, costanera);

        datos.setAll(
                new Grabacion(0, "AUD-0001", "Maqueta de cuatro temas", 2,
                        "Pendiente", andes, 10, "estereo"),
                new Mezcla(0, "AUD-0002", "Mezcla final del EP Ruta Norte", 3,
                        "En proceso", solar, "instrumental", "masterizada"),
                new Grabacion(0, "AUD-0003", "Jingles para radio comunitaria", 5,
                        "Pendiente", trio, 8, "mono"),
                new Mezcla(0, "AUD-0004", "Mezcla de voz para single", 2,
                        "Finalizada", voz, "voz", "digital"),
                new Grabacion(0, "AUD-0005", "Album en vivo", 4,
                        "En proceso", norte, 6, "estereo"),
                new Mezcla(0, "AUD-0006", "Mezcla y masterizacion de podcast", 6,
                        "Pendiente", costanera, "voz", "masterizada")
        );

        tablaSolicitudes.getSelectionModel().clearSelection();
        actualizarResumen();
    }

    @FXML
    private void onNueva() {
        abrirFormulario();
    }

    @FXML
    private void onEditar() {
        if (!haySeleccion()) {
            return;
        }
        avisarPendiente("Editar solicitud",
                "La edicion con codigo bloqueado corresponde a la tarea 17.");
    }

    @FXML
    private void onEliminar() {
        if (!haySeleccion()) {
            return;
        }
        avisarPendiente("Eliminar solicitud",
                "La confirmacion y eliminacion corresponde a la tarea 18.");
    }

    @FXML
    private void onAvanzar() {
        if (!haySeleccion()) {
            return;
        }
        avisarPendiente("Avanzar estado",
                "El avance secuencial Pendiente -> En proceso -> Finalizada corresponde a la tarea 18.");
    }

    @FXML
    private void onRefrescar() {
        cargarDatosDemo();
        lblMensaje.setText("Datos de demostracion recargados.");
    }

    private void abrirFormulario() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/audionorte/view/formulario-view.fxml"));
            Parent vista = loader.load();

            FormularioController formulario = loader.getController();
            formulario.setArtistas(artistas);
            formulario.setCodigosExistentes(codigosUsados());
            formulario.setSiguienteCodigo(siguienteCodigo("AUD-", datos.stream()
                    .map(OrdenAudio::getCodigo).collect(Collectors.toSet())));
            formulario.setSiguienteCodigoArtista(siguienteCodigo("ENT-", artistas.stream()
                    .map(Artista::getCodigo).collect(Collectors.toSet())));

            formulario.setOnGuardar(orden -> {
                datos.add(orden);
                actualizarResumen();
                tablaSolicitudes.getSelectionModel().select(orden);
                lblMensaje.setText(orden.getCodigo()
                        + " validada y agregada a la tabla en memoria. "
                        + "La persistencia real se implementa en la tarea 16.");
            });

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            if (tablaSolicitudes.getScene() != null) {
                ventana.initOwner(tablaSolicitudes.getScene().getWindow());
            }
            ventana.setTitle("AudioNorte - Registrar solicitud");
            Scene escena = new Scene(vista);
            URL css = getClass().getResource("/cl/duoc/audionorte/css/audionorte.css");
            if (css != null) {
                escena.getStylesheets().add(css.toExternalForm());
            }
            ventana.setScene(escena);
            ventana.setResizable(false);
            ventana.showAndWait();
        } catch (IOException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("AudioNorte");
            alerta.setHeaderText("No se pudo abrir el formulario");
            alerta.setContentText("Revisa que formulario-view.fxml y FormularioController "
                    + "estan en el proyecto.\n\n" + e.getMessage());
            alerta.showAndWait();
        }
    }

    private Set<String> codigosUsados() {
        return datos.stream().map(OrdenAudio::getCodigo).collect(Collectors.toSet());
    }

    private String siguienteCodigo(String prefijo, Set<String> usados) {
        int mayor = 0;
        for (String codigo : usados) {
            if (codigo != null && codigo.startsWith(prefijo)) {
                try {
                    mayor = Math.max(mayor, Integer.parseInt(codigo.substring(prefijo.length())));
                } catch (NumberFormatException ignorado) {
                    // Un codigo con formato invalido no debe impedir generar el siguiente.
                }
            }
        }
        int siguiente = mayor + 1;
        if (siguiente > 9999) {
            throw new IllegalStateException("No quedan codigos disponibles para el prefijo " + prefijo);
        }
        return String.format("%s%04d", prefijo, siguiente);
    }

    private boolean haySeleccion() {
        if (tablaSolicitudes.getSelectionModel().getSelectedItem() == null) {
            lblMensaje.setText("Selecciona primero una solicitud de la tabla.");
            return false;
        }
        return true;
    }

    private void avisarPendiente(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("AudioNorte");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje
                + "\n\nEsta entrega cubre el diseno FXML de la vista secundaria (tarea 12).");
        URL css = getClass().getResource("/cl/duoc/audionorte/css/audionorte.css");
        if (css != null) {
            alerta.getDialogPane().getStylesheets().add(css.toExternalForm());
        }
        alerta.showAndWait();
    }
}
