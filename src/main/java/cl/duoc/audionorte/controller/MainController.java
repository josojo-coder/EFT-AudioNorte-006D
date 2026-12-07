package cl.duoc.audionorte.controller;

import cl.duoc.audionorte.App;
import cl.duoc.audionorte.dao.PersistenciaException;
import cl.duoc.audionorte.exception.ValidacionException;
import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.Grabacion;
import cl.duoc.audionorte.model.Mezcla;
import cl.duoc.audionorte.model.OrdenAudio;
import cl.duoc.audionorte.repository.OrdenAudioRepository;
import cl.duoc.audionorte.repository.OrdenAudioRepositoryImpl;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.io.IOException;
import java.net.URL;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * Único controlador de AudioNorte.
 *
 * <p>Concentra toda la lógica de interfaz:</p>
 * <ul>
 *   <li>Vista principal: columnas, búsqueda, resumen y CRUD.</li>
 *   <li>Formulario secundario de alta/edición, cargado desde
 *       {@code formulario-view.fxml} y cableado por {@code lookup}.</li>
 *   <li>Diálogo de alta de artista, cargado desde
 *       {@code artista-dialog.fxml} y cableado por {@code lookup}.</li>
 * </ul>
 *
 * <p>Los FXML secundarios no declaran {@code fx:controller}: son layouts y
 * todas sus acciones se registran desde esta clase.</p>
 */
public class MainController {

    private static final String GRABACION = "Grabacion";
    private static final String MEZCLA = "Mezcla";

    private static final NumberFormat MONEDA =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    private static final Map<String, String> ETIQUETAS_FORMATO = Map.of(
            Grabacion.MONO, "Mono",
            Grabacion.ESTEREO, "Estéreo");

    private static final Map<String, String> ETIQUETAS_GENERO = Map.of(
            Mezcla.VOZ, "Voz",
            Mezcla.INSTRUMENTAL, "Instrumental");

    private static final Map<String, String> ETIQUETAS_ENTREGA = Map.of(
            Mezcla.DIGITAL, "Digital",
            Mezcla.MASTERIZADA, "Masterizada");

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
        this(new OrdenAudioRepositoryImpl());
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
     * edición. El FXML es solo un layout: los controles se obtienen por
     * {@code lookup} y las acciones se registran desde esta misma clase.
     */
    private void abrirFormulario(OrdenAudio original) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(App.VISTA_FORMULARIO));
            Parent root = loader.load();

            FormularioVista vista = new FormularioVista(loader.getNamespace());
            vista.setContexto(original, siguienteCodigo());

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

            if (vista.isGuardado()) {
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

    /**
     * Abre el diálogo de artista y devuelve el artista construido al
     * formulario que lo invocó. El FXML del diálogo tampoco declara
     * controlador: sus campos se buscan aquí.
     */
    private void abrirDialogoArtista(FormularioVista vista) {
        if (vista.esEdicion()) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(App.VISTA_ARTISTA));
            DialogPane panel = loader.load();
            Map<String, Object> namespace = loader.getNamespace();

            TextField txtCodigo = nodo(namespace, "txtCodigo");
            TextField txtNombre = nodo(namespace, "txtNombre");
            TextField txtCorreo = nodo(namespace, "txtCorreo");
            Label lblError = nodo(namespace, "lblError");

            txtCodigo.setText(siguienteCodigoArtista(vista.artistas));

            ButtonType aceptar = new ButtonType(
                    "Registrar artista", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelar = new ButtonType(
                    "Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
            panel.getButtonTypes().addAll(aceptar, cancelar);
            aplicarHoja(panel);

            AtomicReference<Artista> construido = new AtomicReference<>();
            Node botonAceptar = panel.lookupButton(aceptar);
            botonAceptar.addEventFilter(ActionEvent.ACTION, evento -> {
                try {
                    lblError.setText("");
                    construido.set(construirArtista(txtCodigo, txtNombre, txtCorreo));
                } catch (ValidacionException excepcion) {
                    lblError.setText(excepcion.getMessage());
                    lblError.getStyleClass().removeAll("mensaje-error", "mensaje-ok");
                    lblError.getStyleClass().add("mensaje-error");
                    evento.consume();
                }
            });

            Dialog<Artista> dialogo = new Dialog<>();
            dialogo.setDialogPane(panel);
            dialogo.setTitle("AudioNorte · Nuevo artista");
            dialogo.initOwner(vista.ventana());
            dialogo.initModality(Modality.WINDOW_MODAL);
            dialogo.setResultConverter(
                    boton -> boton == aceptar ? construido.get() : null);

            Optional<Artista> resultado = dialogo.showAndWait();
            resultado.ifPresent(vista::agregarArtista);
        } catch (IOException excepcion) {
            vista.mostrarMensaje("No se pudo abrir el diálogo de artista: "
                    + excepcion.getMessage(), true);
        }
    }

    private static Artista construirArtista(TextField txtCodigo,
                                            TextField txtNombre,
                                            TextField txtCorreo) {
        String codigo = texto(txtCodigo);
        String nombre = texto(txtNombre);
        String correo = texto(txtCorreo);

        if (nombre.isEmpty()) {
            throw new ValidacionException("El nombre del artista es obligatorio.");
        }
        if (correo.isEmpty()) {
            throw new ValidacionException("El correo del artista es obligatorio.");
        }
        return new Artista(0, codigo, nombre, correo);
    }

    private String siguienteCodigo() {
        int mayor = solicitudes.stream()
                .map(OrdenAudio::getCodigo)
                .mapToInt(MainController::numeroCodigo)
                .max()
                .orElse(0);
        return String.format("AUD-%04d", mayor + 1);
    }

    private static String siguienteCodigoArtista(List<Artista> artistas) {
        int mayor = artistas.stream()
                .map(Artista::getCodigo)
                .mapToInt(MainController::numeroCodigoArtista)
                .max()
                .orElse(0);
        return String.format("ENT-%04d", mayor + 1);
    }

    private static int numeroCodigo(String codigo) {
        try {
            return Integer.parseInt(codigo.substring(4));
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            return 0;
        }
    }

    private static int numeroCodigoArtista(String codigo) {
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
        aplicarHoja(alerta.getDialogPane());
    }

    /**
     * Aplica la hoja de estilos a un {@link DialogPane}. Se usa tanto en los
     * {@code Alert} como en el diálogo de artista, que no comparte la escena
     * de la vista principal y por lo tanto no hereda el CSS automáticamente.
     */
    private void aplicarHoja(DialogPane panel) {
        URL css = getClass().getResource(App.HOJA_ESTILOS);
        if (css != null) {
            String hoja = css.toExternalForm();
            if (!panel.getStylesheets().contains(hoja)) {
                panel.getStylesheets().add(hoja);
            }
            if (!panel.getStyleClass().contains("dialogo-audionorte")) {
                panel.getStyleClass().add("dialogo-audionorte");
            }
        }
    }

    private static String texto(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private static Integer entero(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException excepcion) {
            return null;
        }
    }

    private static StringConverter<String> convertidor(Map<String, String> etiquetas) {
        return new StringConverter<>() {
            @Override
            public String toString(String valor) {
                return valor == null ? "" : etiquetas.getOrDefault(valor, valor);
            }

            @Override
            public String fromString(String texto) {
                return texto;
            }
        };
    }

    @SuppressWarnings("unchecked")
    private static <T extends Node> T nodo(Map<String, Object> namespace, String id) {
        Object encontrado = namespace.get(id);
        if (!(encontrado instanceof Node)) {
            throw new IllegalStateException(
                    "No se encontró el nodo #" + id + " en la vista.");
        }
        return (T) encontrado;
    }

    /**
     * Vista auxiliar del formulario. No es un controlador FXML: es una clase
     * interna que guarda las referencias a los nodos del layout y concentra
     * las operaciones del formulario dentro de este único controlador.
     */
    private final class FormularioVista {

        private final TextField txtCodigo;
        private final TextField txtDescripcion;
        private final TextField txtSesiones;
        private final ComboBox<String> cmbTipo;
        private final ComboBox<Artista> cmbArtista;
        private final VBox panelGrabacion;
        private final TextField txtPistas;
        private final ComboBox<String> cmbFormato;
        private final VBox panelMezcla;
        private final ComboBox<String> cmbGenero;
        private final ComboBox<String> cmbEntrega;
        private final Label lblTitulo;
        private final Label lblEstado;
        private final Label lblTituloPropio;
        private final Label lblValor;
        private final Label lblResumenTipo;
        private final Label lblResumenArtista;
        private final Label lblResumenSesiones;
        private final Label lblMensaje;
        private final Button btnGuardar;
        private final Button btnCancelar;
        private final Button btnNuevoArtista;
        private final ObservableList<Artista> artistas = FXCollections.observableArrayList();

        private OrdenAudio original;
        private boolean guardado;

        private FormularioVista(Map<String, Object> namespace) {
            txtCodigo = nodo(namespace, "txtCodigo");
            txtDescripcion = nodo(namespace, "txtDescripcion");
            txtSesiones = nodo(namespace, "txtSesiones");
            cmbTipo = nodo(namespace, "cmbTipo");
            cmbArtista = nodo(namespace, "cmbArtista");
            panelGrabacion = nodo(namespace, "panelGrabacion");
            txtPistas = nodo(namespace, "txtPistas");
            cmbFormato = nodo(namespace, "cmbFormato");
            panelMezcla = nodo(namespace, "panelMezcla");
            cmbGenero = nodo(namespace, "cmbGenero");
            cmbEntrega = nodo(namespace, "cmbEntrega");
            lblTitulo = nodo(namespace, "lblTitulo");
            lblEstado = nodo(namespace, "lblEstado");
            lblTituloPropio = nodo(namespace, "lblTituloPropio");
            lblValor = nodo(namespace, "lblValor");
            lblResumenTipo = nodo(namespace, "lblResumenTipo");
            lblResumenArtista = nodo(namespace, "lblResumenArtista");
            lblResumenSesiones = nodo(namespace, "lblResumenSesiones");
            lblMensaje = nodo(namespace, "lblMensaje");
            btnGuardar = nodo(namespace, "btnGuardar");
            btnCancelar = nodo(namespace, "btnCancelar");
            btnNuevoArtista = nodo(namespace, "btnNuevoArtista");

            cmbTipo.getItems().setAll(GRABACION, MEZCLA);
            cmbFormato.getItems().setAll(Grabacion.MONO, Grabacion.ESTEREO);
            cmbGenero.getItems().setAll(Mezcla.VOZ, Mezcla.INSTRUMENTAL);
            cmbEntrega.getItems().setAll(Mezcla.DIGITAL, Mezcla.MASTERIZADA);

            cmbFormato.setConverter(convertidor(ETIQUETAS_FORMATO));
            cmbGenero.setConverter(convertidor(ETIQUETAS_GENERO));
            cmbEntrega.setConverter(convertidor(ETIQUETAS_ENTREGA));

            cmbTipo.valueProperty().addListener(
                    (observable, anterior, actual) -> aplicarTipo(actual));
            txtSesiones.textProperty().addListener(
                    (observable, anterior, actual) -> actualizarVistaPrevia());
            txtPistas.textProperty().addListener(
                    (observable, anterior, actual) -> actualizarVistaPrevia());
            cmbFormato.valueProperty().addListener(
                    (observable, anterior, actual) -> actualizarVistaPrevia());
            cmbGenero.valueProperty().addListener(
                    (observable, anterior, actual) -> actualizarVistaPrevia());
            cmbEntrega.valueProperty().addListener(
                    (observable, anterior, actual) -> actualizarVistaPrevia());
            cmbArtista.valueProperty().addListener(
                    (observable, anterior, actual) -> actualizarVistaPrevia());

            btnNuevoArtista.setOnAction(evento -> onNuevoArtista());
            btnGuardar.setOnAction(evento -> onGuardar());
            btnCancelar.setOnAction(evento -> cerrar());

            aplicarTipo(null);
        }

        private void setContexto(OrdenAudio original, String codigoSugerido) {
            this.original = original;
            cargarArtistas();

            if (original == null) {
                lblTitulo.setText("Nueva solicitud");
                txtCodigo.setText(codigoSugerido == null ? "" : codigoSugerido);
                cmbTipo.setValue(null);
                lblEstado.setText(OrdenAudio.PENDIENTE);
                aplicarTipo(null);
            } else {
                lblTitulo.setText("Editar " + original.getCodigo());
                txtCodigo.setText(original.getCodigo());
                txtCodigo.setDisable(true);
                cmbTipo.setValue(original.getTipo());
                cmbTipo.setDisable(true);
                btnNuevoArtista.setDisable(true);
                lblEstado.setText(original.getEstado());
                txtDescripcion.setText(original.getDescripcion());
                txtSesiones.setText(String.valueOf(original.getCantidadSesiones()));
                cmbArtista.getSelectionModel().select(original.getArtista());

                if (original instanceof Grabacion grabacion) {
                    txtPistas.setText(String.valueOf(grabacion.getPistas()));
                    cmbFormato.setValue(grabacion.getFormato());
                } else if (original instanceof Mezcla mezcla) {
                    cmbGenero.setValue(mezcla.getGenero());
                    cmbEntrega.setValue(mezcla.getEntrega());
                }
                aplicarTipo(original.getTipo());
            }
            actualizarVistaPrevia();
        }

        private void cargarArtistas() {
            try {
                artistas.setAll(repositorio.listarArtistas());
            } catch (PersistenciaException e) {
                mostrarMensaje("No se pudieron cargar los artistas: " + e.getMessage(), true);
            }
            cmbArtista.setItems(artistas);
        }

        private void aplicarTipo(String tipo) {
            boolean grabacion = GRABACION.equals(tipo);
            boolean mezcla = MEZCLA.equals(tipo);

            panelGrabacion.setVisible(grabacion);
            panelGrabacion.setManaged(grabacion);
            panelGrabacion.setDisable(!grabacion);
            if (!grabacion) {
                txtPistas.clear();
                cmbFormato.setValue(null);
            }

            panelMezcla.setVisible(mezcla);
            panelMezcla.setManaged(mezcla);
            panelMezcla.setDisable(!mezcla);
            if (!mezcla) {
                cmbGenero.setValue(null);
                cmbEntrega.setValue(null);
            }

            lblTituloPropio.setText(grabacion
                    ? "Campos propios de Grabación"
                    : mezcla ? "Campos propios de Mezcla" : "Campos propios del tipo");
            actualizarVistaPrevia();
        }

        private void actualizarVistaPrevia() {
            String tipo = cmbTipo.getValue();
            Integer sesiones = entero(txtSesiones.getText());
            double valor = calcularValorParcial(tipo, sesiones);

            lblResumenTipo.setText(tipo == null
                    ? "Sin tipo"
                    : GRABACION.equals(tipo) ? "Grabación" : "Mezcla");
            lblResumenArtista.setText(cmbArtista.getValue() == null
                    ? "Sin artista"
                    : cmbArtista.getValue().getNombre());
            lblResumenSesiones.setText(sesiones == null ? "—" : sesiones + " sesiones");
            lblValor.setText(valor < 0 ? "—" : MONEDA.format(valor));
        }

        private double calcularValorParcial(String tipo, Integer sesiones) {
            if (tipo == null || sesiones == null) {
                return -1;
            }
            try {
                if (GRABACION.equals(tipo)) {
                    Integer pistas = entero(txtPistas.getText());
                    String formato = cmbFormato.getValue();
                    if (pistas == null || formato == null) {
                        return -1;
                    }
                    return sesiones * pistas * Grabacion.tarifaFormato(formato);
                }
                String genero = cmbGenero.getValue();
                String entrega = cmbEntrega.getValue();
                if (genero == null || entrega == null) {
                    return -1;
                }
                return sesiones * (Mezcla.tarifaGenero(genero) + Mezcla.recargoEntrega(entrega));
            } catch (ValidacionException e) {
                return -1;
            }
        }

        private void onNuevoArtista() {
            abrirDialogoArtista(this);
        }

        private void agregarArtista(Artista artista) {
            artistas.add(artista);
            cmbArtista.getSelectionModel().select(artista);
            mostrarMensaje("Artista " + artista.getCodigo()
                    + " agregado. Se guardará junto con la solicitud.", false);
            actualizarVistaPrevia();
        }

        private void onGuardar() {
            limpiarMensaje();
            try {
                OrdenAudio solicitud = construirSolicitud();
                if (original == null) {
                    repositorio.registrar(solicitud);
                } else {
                    repositorio.actualizar(solicitud);
                }
                guardado = true;
                cerrar();
            } catch (ValidacionException | PersistenciaException excepcion) {
                mostrarMensaje(excepcion.getMessage() == null
                        ? "No se pudo guardar la solicitud."
                        : excepcion.getMessage(), true);
            }
        }

        private OrdenAudio construirSolicitud() {
            String tipo = cmbTipo.getValue();
            if (tipo == null) {
                throw new ValidacionException(
                        "Selecciona el tipo de solicitud: Grabación o Mezcla.");
            }

            String codigo = texto(txtCodigo);
            if (!OrdenAudio.codigoValido(codigo)) {
                throw new ValidacionException("El código debe tener el formato AUD-0000.");
            }

            String descripcion = texto(txtDescripcion);
            Integer sesiones = entero(txtSesiones.getText());
            if (sesiones == null) {
                throw new ValidacionException(
                        "La cantidad de sesiones debe estar entre 1 y 100.");
            }

            Artista artista = cmbArtista.getValue();
            if (artista == null) {
                throw new ValidacionException(
                        "Selecciona un artista o registra uno nuevo.");
            }
            if (original != null && artista.getId() <= 0) {
                throw new ValidacionException(
                        "En la edición debes seleccionar un artista ya registrado.");
            }

            int id = original == null ? 0 : original.getId();
            String estado = original == null ? OrdenAudio.PENDIENTE : original.getEstado();

            if (GRABACION.equals(tipo)) {
                Integer pistas = entero(txtPistas.getText());
                if (pistas == null) {
                    throw new ValidacionException(
                            "La cantidad de pistas debe estar entre 1 y 500.");
                }
                if (cmbFormato.getValue() == null) {
                    throw new ValidacionException(
                            "Selecciona el formato: Mono o Estéreo.");
                }
                return new Grabacion(id, codigo, descripcion, sesiones, estado,
                        artista, pistas, cmbFormato.getValue());
            }

            if (cmbGenero.getValue() == null) {
                throw new ValidacionException(
                        "Selecciona el género: Voz o Instrumental.");
            }
            if (cmbEntrega.getValue() == null) {
                throw new ValidacionException(
                        "Selecciona la entrega: Digital o Masterizada.");
            }
            return new Mezcla(id, codigo, descripcion, sesiones, estado,
                    artista, cmbGenero.getValue(), cmbEntrega.getValue());
        }

        private void cerrar() {
            Window ventana = ventana();
            if (ventana instanceof Stage stage) {
                stage.close();
            }
        }

        private Window ventana() {
            return btnCancelar.getScene() == null
                    ? null
                    : btnCancelar.getScene().getWindow();
        }

        private void mostrarMensaje(String mensaje, boolean error) {
            lblMensaje.setText(mensaje);
            lblMensaje.getStyleClass().removeAll("mensaje-error", "mensaje-ok");
            lblMensaje.getStyleClass().add(error ? "mensaje-error" : "mensaje-ok");
        }

        private void limpiarMensaje() {
            lblMensaje.setText("");
            lblMensaje.getStyleClass().removeAll("mensaje-error", "mensaje-ok");
        }

        private boolean esEdicion() {
            return original != null;
        }

        private boolean isGuardado() {
            return guardado;
        }
    }
}
