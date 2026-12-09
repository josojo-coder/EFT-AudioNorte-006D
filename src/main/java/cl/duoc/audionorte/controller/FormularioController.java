package cl.duoc.audionorte.controller;

import cl.duoc.audionorte.App;
import cl.duoc.audionorte.dao.PersistenciaException;
import cl.duoc.audionorte.exception.ValidacionException;
import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.Grabacion;
import cl.duoc.audionorte.model.Mezcla;
import cl.duoc.audionorte.model.OrdenAudio;
import cl.duoc.audionorte.repository.OrdenAudioRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Controlador de la vista secundaria de alta y edición de solicitudes.
 *
 * <p>La vista {@code formulario-view.fxml} declara este controlador y todos
 * sus componentes se inyectan con {@link FXML}. {@link MainController} le
 * entrega la solicitud a editar (o {@code null} para un alta), el código
 * sugerido y el Repository; al cerrarse, el controlador principal consulta
 * {@link #isGuardado()} para refrescar la tabla. El diálogo de artista se
 * comunica con {@link ArtistaDialogController} mediante el mismo mecanismo.</p>
 */
public class FormularioController {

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

    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtSesiones;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Artista> cmbArtista;
    @FXML private VBox panelGrabacion;
    @FXML private TextField txtPistas;
    @FXML private ComboBox<String> cmbFormato;
    @FXML private VBox panelMezcla;
    @FXML private ComboBox<String> cmbGenero;
    @FXML private ComboBox<String> cmbEntrega;
    @FXML private Label lblTitulo;
    @FXML private Label lblEstado;
    @FXML private Label lblTituloPropio;
    @FXML private Label lblValor;
    @FXML private Label lblResumenTipo;
    @FXML private Label lblResumenArtista;
    @FXML private Label lblResumenSesiones;
    @FXML private Label lblMensaje;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Button btnNuevoArtista;

    private final ObservableList<Artista> artistas = FXCollections.observableArrayList();
    private OrdenAudio original;
    private OrdenAudioRepository repositorio;
    private boolean guardado;

    /**
     * Configura el estado inicial del formulario. Se ejecuta al cargar el FXML,
     * antes de que {@link MainController} entregue el contexto.
     */
    @FXML
    private void initialize() {
        cmbTipo.getItems().setAll(GRABACION, MEZCLA);
        cmbFormato.getItems().setAll(Grabacion.MONO, Grabacion.ESTEREO);
        cmbGenero.getItems().setAll(Mezcla.VOZ, Mezcla.INSTRUMENTAL);
        cmbEntrega.getItems().setAll(Mezcla.DIGITAL, Mezcla.MASTERIZADA);
        cmbArtista.setItems(artistas);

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

    /**
     * Recibe los datos que le transfiere {@link MainController}: la solicitud
     * original (o {@code null} para alta), el código sugerido y el Repository
     * con el que se listan artistas y se persiste la solicitud.
     */
    public void setContexto(OrdenAudio original, String codigoSugerido,
                            OrdenAudioRepository repositorio) {
        this.repositorio = Objects.requireNonNull(
                repositorio, "El repositorio es obligatorio.");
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

    public boolean isGuardado() {
        return guardado;
    }

    private void cargarArtistas() {
        try {
            artistas.setAll(repositorio.listarArtistas());
        } catch (PersistenciaException e) {
            mostrarMensaje("No se pudieron cargar los artistas: " + e.getMessage(), true);
        }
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
        if (esEdicion()) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(App.VISTA_ARTISTA));
            DialogPane panel = loader.load();
            ArtistaDialogController controlador = loader.getController();
            controlador.setCodigoSugerido(siguienteCodigoArtista());
            controlador.setArtistasExistentes(artistas);

            ButtonType aceptar = new ButtonType(
                    "Registrar artista", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelar = new ButtonType(
                    "Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
            panel.getButtonTypes().addAll(aceptar, cancelar);
            App.aplicarEstilo(panel);

            Node botonAceptar = panel.lookupButton(aceptar);
            botonAceptar.addEventFilter(ActionEvent.ACTION, evento -> {
                try {
                    controlador.limpiarError();
                    controlador.construirArtista();
                } catch (ValidacionException excepcion) {
                    controlador.mostrarError(excepcion.getMessage());
                    evento.consume();
                }
            });

            Dialog<Artista> dialogo = new Dialog<>();
            dialogo.setDialogPane(panel);
            dialogo.setTitle("AudioNorte · Nuevo artista");
            dialogo.initOwner(ventana());
            dialogo.initModality(Modality.WINDOW_MODAL);
            dialogo.setResultConverter(
                    boton -> boton == aceptar ? controlador.getArtista() : null);

            dialogo.showAndWait().ifPresent(this::agregarArtista);
        } catch (IOException excepcion) {
            mostrarMensaje("No se pudo abrir el diálogo de artista: "
                    + excepcion.getMessage(), true);
        }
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

    private String siguienteCodigoArtista() {
        int mayor = artistas.stream()
                .map(Artista::getCodigo)
                .mapToInt(FormularioController::numeroCodigoArtista)
                .max()
                .orElse(0);
        return String.format("ENT-%04d", mayor + 1);
    }

    private static int numeroCodigoArtista(String codigo) {
        try {
            return Integer.parseInt(codigo.substring(4));
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            return 0;
        }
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
}
