package cl.duoc.audionorte.controller;

import cl.duoc.audionorte.App;
import cl.duoc.audionorte.dao.PersistenciaException;
import cl.duoc.audionorte.exception.ValidacionException;
import cl.duoc.audionorte.model.OrdenAudio;
import cl.duoc.audionorte.repository.OrdenAudioRepository;
import cl.duoc.audionorte.repository.OrdenAudioRepositoryFactory;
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
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Controlador de la vista principal de AudioNorte.
 *
 * <p>Concentra la lógica del panel principal: columnas, búsqueda en tiempo
 * real, resumen, alta/edición/eliminación y avance de estado. Las vistas
 * secundarias tienen sus propios controladores:
 * {@link FormularioController} para el alta/edición y
 * {@link ArtistaDialogController} para el alta de artistas. La comunicación
 * entre ellos se realiza entregando el contexto y consultando el resultado,
 * sin compartir estado global.</p>
 */
public class MainController {

    private static final NumberFormat MONEDA =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML private TableView<OrdenAudio> tablaSolicitudes;
    @FXML private TableColumn<OrdenAudio, String> colCodigo;
    @FXML private TableColumn<OrdenAudio, String> colTipo;
    @FXML private TableColumn<OrdenAudio, String> colEntidad;
    @FXML private TableColumn<OrdenAudio, String> colEstado;
    @FXML private TableColumn<OrdenAudio, Number> colValor;
    @FXML private TextField txtBuscar;
    @FXML private Label lblResumen;
    @FXML private Label lblMensaje;
    @FXML private Button btnNueva;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnRefrescar;

    private final OrdenAudioRepository repositorio;
    private final ObservableList<OrdenAudio> solicitudes = FXCollections.observableArrayList();
    private FilteredList<OrdenAudio> solicitudesFiltradas;

    /**
     * Constructor requerido por {@code FXMLLoader}. Conecta la vista con la
     * implementación MySQL del repositorio.
     */
    public MainController() {
        this(OrdenAudioRepositoryFactory.crear());
    }

    /**
     * Constructor de inyección para pruebas: el controlador depende solo de la
     * interfaz {@link OrdenAudioRepository}, nunca de la implementación DAO.
     */
    MainController(OrdenAudioRepository repositorio) {
        this.repositorio = Objects.requireNonNull(
                repositorio, "El repositorio es obligatorio.");
    }

    /**
     * Punto de entrada de JavaFX. Configura las columnas, prepara el filtro y
     * carga la lista desde el repositorio.
     */
    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltro();
        cargarSolicitudes();
        actualizarResumen();
        actualizarBotones(null);

        // Enlace explícito de los botones principales. El FXML ya declara
        // onAction, pero así el controlador garantiza la conexión aunque la
        // vista se cargue sin esos atributos.
        btnNueva.setOnAction(evento -> onNueva());
        btnRefrescar.setOnAction(evento -> onRefrescar());
    }

    /**
     * Asocia cada columna con la propiedad correspondiente del modelo.
     */
    private void configurarColumnas() {
        colCodigo.setCellValueFactory(f ->
                new ReadOnlyStringWrapper(f.getValue().getCodigo()));

        colTipo.setCellValueFactory(f ->
                new ReadOnlyStringWrapper(f.getValue().getTipo()));

        colEntidad.setCellValueFactory(f -> new ReadOnlyStringWrapper(
                f.getValue().getArtista() != null
                        ? f.getValue().getArtista().getNombre()
                        : ""));

        colEstado.setCellValueFactory(f ->
                new ReadOnlyStringWrapper(f.getValue().getEstado()));

        colValor.setCellValueFactory(f ->
                new ReadOnlyObjectWrapper<>(f.getValue().calcularValor()));

        colEstado.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean vacio) {
                super.updateItem(estado, vacio);
                getStyleClass().removeAll(
                        "estado-pendiente", "estado-en-proceso", "estado-finalizada");
                if (vacio || estado == null) {
                    setText(null);
                    return;
                }
                setText(estado);
                if (OrdenAudio.PENDIENTE.equals(estado)) {
                    getStyleClass().add("estado-pendiente");
                } else if (OrdenAudio.EN_PROCESO.equals(estado)) {
                    getStyleClass().add("estado-en-proceso");
                } else if (OrdenAudio.FINALIZADA.equals(estado)) {
                    getStyleClass().add("estado-finalizada");
                }
            }
        });

        colValor.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setAlignment(Pos.CENTER_RIGHT);
                setText(vacio || valor == null
                        ? null
                        : MONEDA.format(valor.doubleValue()));
            }
        });

        tablaSolicitudes.getSelectionModel().selectedItemProperty()
                .addListener((observable, anterior, actual) -> actualizarBotones(actual));
    }

    /**
     * Prepara la lista filtrable que alimenta la tabla. El buscador usa la
     * sobrecarga {@link OrdenAudioRepository#buscar(String)} de la tarea 6 y
     * conserva la lista completa en memoria para no perder registros al limpiar.
     */
    private void configurarFiltro() {
        solicitudesFiltradas = new FilteredList<>(solicitudes, solicitud -> true);
        tablaSolicitudes.setItems(solicitudesFiltradas);

        txtBuscar.textProperty().addListener(
                (observable, anterior, texto) -> filtrar(texto));
    }

    /**
     * RF3: búsqueda en tiempo real por código o nombre de artista. La consulta
     * se delega al Repository, que aplica la regla de negocio; al dejar el
     * campo vacío se vuelve a mostrar todo.
     */
    private void filtrar(String texto) {
        String filtro = texto == null ? "" : texto.trim();
        try {
            if (filtro.isEmpty()) {
                solicitudesFiltradas.setPredicate(solicitud -> true);
            } else {
                Set<String> codigos = repositorio.buscar(filtro).stream()
                        .map(OrdenAudio::getCodigo)
                        .collect(Collectors.toSet());
                solicitudesFiltradas.setPredicate(
                        solicitud -> codigos.contains(solicitud.getCodigo()));
            }
            actualizarResumen();
        } catch (PersistenciaException e) {
            lblMensaje.setText("No se pudo realizar la búsqueda: " + e.getMessage());
        }
    }

    /**
     * Llena la ObservableList con las solicitudes que devuelve el repositorio.
     * Si la base de datos no está disponible, la tabla queda vacía y se
     * informa el problema en la barra de mensajes.
     */
    private void cargarSolicitudes() {
        try {
            List<OrdenAudio> lista = repositorio.listar();
            solicitudes.setAll(lista);
            lblMensaje.setText("Carga completada: " + lista.size()
                    + " solicitud(es) obtenida(s) desde el repositorio.");
        } catch (PersistenciaException e) {
            solicitudes.clear();
            lblMensaje.setText("No se pudieron cargar las solicitudes: " + e.getMessage());
        }
    }

    private void actualizarResumen() {
        int visibles = solicitudesFiltradas == null ? 0 : solicitudesFiltradas.size();
        long pendientes = solicitudes.stream()
                .filter(s -> OrdenAudio.PENDIENTE.equals(s.getEstado()))
                .count();
        long enProceso = solicitudes.stream()
                .filter(s -> OrdenAudio.EN_PROCESO.equals(s.getEstado()))
                .count();
        long finalizadas = solicitudes.stream()
                .filter(s -> OrdenAudio.FINALIZADA.equals(s.getEstado()))
                .count();
        lblResumen.setText(visibles + " visibles | Pendientes: " + pendientes
                + " | En proceso: " + enProceso + " | Finalizadas: " + finalizadas);
    }

    private void actualizarBotones(OrdenAudio seleccionada) {
        boolean haySeleccion = seleccionada != null;
        boolean editable = haySeleccion && !seleccionada.esFinalizada();
        btnEditar.setDisable(!editable);
        btnEliminar.setDisable(!editable);
        btnAvanzar.setDisable(!editable);
    }

    @FXML
    private void onRefrescar() {
        tablaSolicitudes.getSelectionModel().clearSelection();
        cargarSolicitudes();
        actualizarResumen();
        actualizarBotones(null);
    }

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        OrdenAudio seleccionada = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Editar solicitud", "Seleccione una solicitud de la tabla.");
            return;
        }
        if (seleccionada.esFinalizada()) {
            mostrarAlerta("Editar solicitud",
                    "La solicitud " + seleccionada.getCodigo()
                            + " está finalizada y no puede editarse (R1).");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        OrdenAudio seleccionada = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Eliminar solicitud", "Seleccione una solicitud de la tabla.");
            return;
        }
        if (seleccionada.esFinalizada()) {
            mostrarAlerta("Eliminar solicitud",
                    "La solicitud " + seleccionada.getCodigo()
                            + " está finalizada y no puede eliminarse (R1).");
            return;
        }
        Optional<ButtonType> respuesta = confirmar(
                "Eliminar solicitud",
                "¿Eliminar la solicitud " + seleccionada.getCodigo()
                        + "? Esta acción no se puede deshacer.",
                "Eliminar");
        if (respuesta.isEmpty()) {
            return;
        }
        try {
            repositorio.eliminar(seleccionada.getId());
            cargarSolicitudes();
            actualizarResumen();
            actualizarBotones(null);
            lblMensaje.setText("Solicitud " + seleccionada.getCodigo() + " eliminada.");
        } catch (ValidacionException | PersistenciaException e) {
            mostrarError("Eliminar solicitud", e.getMessage());
        }
    }

    @FXML
    private void onAvanzar() {
        OrdenAudio seleccionada = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Avanzar estado", "Seleccione una solicitud de la tabla.");
            return;
        }
        if (seleccionada.esFinalizada()) {
            mostrarAlerta("Avanzar estado",
                    "La solicitud " + seleccionada.getCodigo()
                            + " ya está finalizada y no puede avanzar.");
            return;
        }
        String siguiente = OrdenAudio.estadoSiguiente(seleccionada.getEstado());
        Optional<ButtonType> respuesta = confirmar(
                "Avanzar estado",
                "¿Avanzar la solicitud " + seleccionada.getCodigo()
                        + " de \"" + seleccionada.getEstado() + "\" a \"" + siguiente + "\"?",
                "Avanzar");
        if (respuesta.isEmpty()) {
            return;
        }
        try {
            OrdenAudio actualizada = repositorio.avanzarEstado(seleccionada.getId());
            cargarSolicitudes();
            actualizarResumen();
            actualizarBotones(null);
            lblMensaje.setText("Solicitud " + actualizada.getCodigo()
                    + " avanzó a \"" + actualizada.getEstado() + "\".");
        } catch (ValidacionException | PersistenciaException e) {
            mostrarError("Avanzar estado", e.getMessage());
        }
    }

    /**
     * Abre el formulario secundario en modo alta ({@code original == null}) o
     * edición. El FXML declara {@link FormularioController}; aquí se le
     * transfiere el contexto y, al cerrarse, se consulta si guardó para
     * refrescar la tabla principal.
     */
    private void abrirFormulario(OrdenAudio original) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(App.VISTA_FORMULARIO));
            Parent root = loader.load();
            FormularioController controlador = loader.getController();
            controlador.setContexto(original, siguienteCodigo(), repositorio);

            Scene escena = new Scene(root);
            App.aplicarEstilo(escena);

            Stage ventana = new Stage();
            ventana.initOwner(ventanaPrincipal());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle(original == null
                    ? "AudioNorte · Nueva solicitud"
                    : "AudioNorte · Editar " + original.getCodigo());
            ventana.setMinWidth(920.0);
            ventana.setMinHeight(680.0);
            ventana.setScene(escena);
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                cargarSolicitudes();
                actualizarResumen();
                actualizarBotones(null);
                lblMensaje.setText(original == null
                        ? "Solicitud registrada correctamente en MySQL."
                        : "Solicitud " + original.getCodigo() + " actualizada correctamente.");
            }
        } catch (IOException e) {
            mostrarError("Formulario",
                    "No se pudo abrir el formulario de solicitud: " + e.getMessage());
        } catch (ValidacionException | PersistenciaException e) {
            mostrarError("Formulario", e.getMessage());
        }
    }

    private String siguienteCodigo() {
        int mayor = solicitudes.stream()
                .map(OrdenAudio::getCodigo)
                .mapToInt(MainController::numeroCodigo)
                .max()
                .orElse(0);
        return String.format("AUD-%04d", mayor + 1);
    }

    private static int numeroCodigo(String codigo) {
        try {
            return Integer.parseInt(codigo.substring(4));
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            return 0;
        }
    }

    private Window ventanaPrincipal() {
        return tablaSolicitudes.getScene() == null
                ? null
                : tablaSolicitudes.getScene().getWindow();
    }

    private Optional<ButtonType> confirmar(String titulo, String mensaje, String textoAccion) {
        ButtonType aceptar = new ButtonType(textoAccion, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, aceptar, cancelar);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.initOwner(ventanaPrincipal());
        aplicarHoja(alerta);
        return alerta.showAndWait().filter(boton -> boton == aceptar);
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        mostrarDialogo(Alert.AlertType.WARNING, titulo, mensaje);
    }

    /**
     * Errores de validación o de persistencia: se informa el problema real y
     * nunca se muestra un mensaje de éxito.
     */
    private void mostrarError(String titulo, String mensaje) {
        mostrarDialogo(Alert.AlertType.ERROR, titulo, mensaje);
    }

    private void mostrarDialogo(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.initOwner(ventanaPrincipal());
        aplicarHoja(alerta);
        alerta.showAndWait();
    }

    private void aplicarHoja(Alert alerta) {
        App.aplicarEstilo(alerta.getDialogPane());
    }

}