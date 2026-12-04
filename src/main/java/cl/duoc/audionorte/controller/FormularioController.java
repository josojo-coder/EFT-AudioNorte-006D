package cl.duoc.audionorte.controller;

import cl.duoc.audionorte.App;
import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.Grabacion;
import cl.duoc.audionorte.model.Mezcla;
import cl.duoc.audionorte.model.OrdenAudio;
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

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Controlador del formulario secundario de la Tarea 13.
 *
 * <p>La vista se usa para comprobar que la hoja CSS tambien cubre formularios
 * secundarios: campos, paneles condicionales, chips, botones, mensajes de
 * validacion y un dialogo de alta de artista. La logica se mantiene en memoria
 * y se adapta al modelo actual del repositorio (texto y constructores con id).</p>
 */
public class FormularioController {

    private static final String TIPO_GRABACION = "Grabacion";
    private static final String TIPO_MEZCLA = "Mezcla";
    private static final String ESTADO_PENDIENTE = "Pendiente";
    private static final String FORMATO_MONO = "Mono";
    private static final String FORMATO_ESTEREO = "Estereo";
    private static final String GENERO_VOZ = "Voz";
    private static final String GENERO_INSTRUMENTAL = "Instrumental";
    private static final String ENTREGA_DIGITAL = "Digital";
    private static final String ENTREGA_MASTERIZADA = "Masterizada";

    private static final Pattern PATRON_CODIGO = Pattern.compile("^AUD-\\d{4}$");
    private static final String VISTA_ARTISTA = "/cl/duoc/audionorte/view/artista-dialog.fxml";

    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtSesiones;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<Artista> cmbArtista;

    @FXML private VBox panelGrabacion;
    @FXML private TextField txtPistas;
    @FXML private ComboBox<String> cmbFormato;
    @FXML private VBox panelMezcla;
    @FXML private ComboBox<String> cmbGenero;
    @FXML private ComboBox<String> cmbEntrega;

    @FXML private Label lblTituloPropio;
    @FXML private Label lblValor;
    @FXML private Label lblResumenTipo;
    @FXML private Label lblResumenArtista;
    @FXML private Label lblResumenSesiones;
    @FXML private Label lblMensaje;

    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Button btnNuevoArtista;

    private ObservableList<OrdenAudio> solicitudes;
    private ObservableList<Artista> artistas;

    @FXML
    private void initialize() {
        cmbTipo.getItems().setAll(TIPO_GRABACION, TIPO_MEZCLA);
        cmbEstado.getItems().setAll(ESTADO_PENDIENTE);
        cmbEstado.setValue(ESTADO_PENDIENTE);
        cmbEstado.setDisable(true);
        cmbFormato.getItems().setAll(FORMATO_MONO, FORMATO_ESTEREO);
        cmbGenero.getItems().setAll(GENERO_VOZ, GENERO_INSTRUMENTAL);
        cmbEntrega.getItems().setAll(ENTREGA_DIGITAL, ENTREGA_MASTERIZADA);

        cmbTipo.valueProperty().addListener((observable, anterior, actual) -> aplicarTipo(actual));
        txtSesiones.textProperty().addListener((observable, anterior, actual) -> actualizarVistaPrevia());
        txtPistas.textProperty().addListener((observable, anterior, actual) -> actualizarVistaPrevia());
        cmbFormato.valueProperty().addListener((observable, anterior, actual) -> actualizarVistaPrevia());
        cmbGenero.valueProperty().addListener((observable, anterior, actual) -> actualizarVistaPrevia());
        cmbEntrega.valueProperty().addListener((observable, anterior, actual) -> actualizarVistaPrevia());
        cmbArtista.valueProperty().addListener((observable, anterior, actual) -> actualizarVistaPrevia());

        aplicarTipo(null);
    }

    /**
     * Recibe la lista compartida, los artistas disponibles, el codigo sugerido
     * y, opcionalmente, el tipo preseleccionado desde el panel principal.
     */
    public void setContexto(ObservableList<OrdenAudio> solicitudes,
                            ObservableList<Artista> artistas,
                            String codigoSugerido,
                            String tipoInicial) {
        this.solicitudes = solicitudes;
        this.artistas = artistas;
        cmbArtista.setItems(artistas);

        txtCodigo.setText(codigoSugerido == null ? "" : codigoSugerido);
        if (tipoInicial != null) {
            cmbTipo.setValue(tipoInicial);
            aplicarTipo(tipoInicial);
        } else {
            cmbTipo.setValue(null);
            aplicarTipo(null);
        }
        actualizarVistaPrevia();
    }

    @FXML
    private void onTipoCambiado() {
        aplicarTipo(cmbTipo.getValue());
    }

    private void aplicarTipo(String tipo) {
        boolean grabacion = TIPO_GRABACION.equals(tipo);
        boolean mezcla = TIPO_MEZCLA.equals(tipo);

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

        lblTituloPropio.setText(TIPO_GRABACION.equals(tipo)
                ? "Campos propios de Grabacion"
                : TIPO_MEZCLA.equals(tipo)
                    ? "Campos propios de Mezcla"
                    : "Campos propios del tipo");
        actualizarVistaPrevia();
    }

    private void actualizarVistaPrevia() {
        String tipo = cmbTipo.getValue();
        Integer sesiones = entero(txtSesiones.getText());
        double valor = calcularValorParcial(tipo, sesiones);

        lblResumenTipo.setText(tipo == null ? "Sin tipo" : tipo);
        lblResumenTipo.getStyleClass().removeAll("chip-grabacion", "chip-mezcla", "chip-suave");
        if (TIPO_GRABACION.equals(tipo)) {
            lblResumenTipo.getStyleClass().add("chip-grabacion");
        } else if (TIPO_MEZCLA.equals(tipo)) {
            lblResumenTipo.getStyleClass().add("chip-mezcla");
        } else {
            lblResumenTipo.getStyleClass().add("chip-suave");
        }
        lblResumenArtista.setText(cmbArtista.getValue() == null
                ? "Sin artista"
                : cmbArtista.getValue().getNombre());
        lblResumenSesiones.setText(sesiones == null ? "-" : sesiones + " sesiones");
        lblValor.setText(valor < 0 ? "-" : MainController.pesos(valor));
    }

    private double calcularValorParcial(String tipo, Integer sesiones) {
        if (tipo == null || sesiones == null || sesiones < 1 || sesiones > 100) {
            return -1;
        }
        if (TIPO_GRABACION.equals(tipo)) {
            Integer pistas = entero(txtPistas.getText());
            if (pistas == null || pistas < 1 || pistas > 500 || cmbFormato.getValue() == null) {
                return -1;
            }
            return sesiones * pistas
                    * Grabacion.tarifaFormato(Grabacion.formatoDesde(cmbFormato.getValue()));
        }
        if (cmbGenero.getValue() == null || cmbEntrega.getValue() == null) {
            return -1;
        }
        return sesiones * (Mezcla.tarifaGenero(Mezcla.generoDesde(cmbGenero.getValue()))
                + Mezcla.recargoEntrega(Mezcla.entregaDesde(cmbEntrega.getValue())));
    }

    @FXML
    private void onNuevoArtista() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_ARTISTA));
            DialogPane panel = loader.load();
            ArtistaDialogController controller = loader.getController();
            controller.setCodigoSugerido(siguienteCodigoArtista());

            ButtonType aceptar = new ButtonType("Registrar artista", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
            panel.getButtonTypes().addAll(aceptar, cancelar);

            URL css = getClass().getResource(App.HOJA_ESTILOS);
            if (css != null) {
                panel.getStylesheets().add(css.toExternalForm());
            }

            Node botonAceptar = panel.lookupButton(aceptar);
            botonAceptar.addEventFilter(ActionEvent.ACTION, evento -> {
                try {
                    controller.validarYConstruir();
                } catch (IllegalArgumentException excepcion) {
                    controller.mostrarError(excepcion.getMessage());
                    evento.consume();
                }
            });

            Dialog<Artista> dialogo = new Dialog<>();
            dialogo.setDialogPane(panel);
            dialogo.setTitle("AudioNorte - Nuevo artista");
            dialogo.initOwner(ventana());
            dialogo.initModality(Modality.WINDOW_MODAL);
            dialogo.setResultConverter(boton -> boton == aceptar ? controller.getArtista() : null);

            Optional<Artista> resultado = dialogo.showAndWait();
            resultado.ifPresent(artista -> {
                artistas.add(artista);
                cmbArtista.getSelectionModel().select(artista);
                mostrarMensaje("Artista " + artista.getCodigo()
                        + " agregado a la lista de la sesion.", false);
                actualizarVistaPrevia();
            });
        } catch (IOException excepcion) {
            mostrarMensaje("No se pudo abrir el dialogo de artista: " + excepcion.getMessage(), true);
        }
    }

    @FXML
    private void onGuardar() {
        limpiarMensaje();
        try {
            OrdenAudio nueva = construirSolicitud();
            solicitudes.add(nueva);
            mostrarMensaje("Solicitud " + nueva.getCodigo()
                    + " agregada a la tabla de demostracion. "
                    + "La persistencia MySQL corresponde a otra tarea.", false);
            btnGuardar.setDisable(true);
            javafx.application.Platform.runLater(this::cerrar);
        } catch (IllegalArgumentException excepcion) {
            mostrarMensaje(excepcion.getMessage(), true);
        }
    }

    private OrdenAudio construirSolicitud() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de solicitud: Grabacion o Mezcla.");
        }

        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
        if (!PATRON_CODIGO.matcher(codigo).matches()) {
            throw new IllegalArgumentException("El codigo debe tener el formato AUD-0000.");
        }
        if (solicitudes.stream().anyMatch(solicitud -> solicitud.getCodigo().equalsIgnoreCase(codigo))) {
            throw new IllegalArgumentException("El codigo " + codigo
                    + " ya existe. Usa uno distinto.");
        }

        String descripcion = txtDescripcion.getText() == null ? "" : txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            throw new IllegalArgumentException("La descripcion de la solicitud es obligatoria.");
        }

        Integer sesiones = entero(txtSesiones.getText());
        if (sesiones == null || sesiones < 1 || sesiones > 100) {
            throw new IllegalArgumentException("La cantidad de sesiones debe estar entre 1 y 100.");
        }

        Artista artista = cmbArtista.getValue();
        if (artista == null) {
            throw new IllegalArgumentException("Selecciona un artista existente o registra uno nuevo.");
        }

        if (TIPO_GRABACION.equals(tipo)) {
            Integer pistas = entero(txtPistas.getText());
            if (pistas == null || pistas < 1 || pistas > 500) {
                throw new IllegalArgumentException("La cantidad de pistas debe estar entre 1 y 500.");
            }
            if (cmbFormato.getValue() == null) {
                throw new IllegalArgumentException("Selecciona el formato de grabacion: Mono o Estereo.");
            }
            return new Grabacion(0, codigo, descripcion, sesiones, ESTADO_PENDIENTE,
                    artista, pistas, cmbFormato.getValue());
        }

        if (cmbGenero.getValue() == null) {
            throw new IllegalArgumentException("Selecciona el genero de la mezcla: Voz o Instrumental.");
        }
        if (cmbEntrega.getValue() == null) {
            throw new IllegalArgumentException("Selecciona el tipo de entrega: Digital o Masterizada.");
        }
        return new Mezcla(0, codigo, descripcion, sesiones, ESTADO_PENDIENTE,
                artista, cmbGenero.getValue(), cmbEntrega.getValue());
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        Window ventana = ventana();
        if (ventana instanceof Stage stage) {
            stage.close();
        }
    }

    private Window ventana() {
        return btnCancelar.getScene() == null ? null : btnCancelar.getScene().getWindow();
    }

    private String siguienteCodigoArtista() {
        int mayor = 0;
        if (artistas != null) {
            for (Artista artista : artistas) {
                String codigo = artista.getCodigo();
                if (codigo != null && codigo.startsWith("ENT-")) {
                    try {
                        mayor = Math.max(mayor, Integer.parseInt(codigo.substring(4)));
                    } catch (NumberFormatException ignorado) {
                        // Un codigo invalido no impide calcular el siguiente.
                    }
                }
            }
        }
        return String.format("ENT-%04d", mayor + 1);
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
}
