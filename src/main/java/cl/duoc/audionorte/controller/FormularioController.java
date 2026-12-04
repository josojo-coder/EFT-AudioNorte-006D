package cl.duoc.audionorte.controller;

import cl.duoc.audionorte.model.Artista;
import cl.duoc.audionorte.model.Grabacion;
import cl.duoc.audionorte.model.Mezcla;
import cl.duoc.audionorte.model.OrdenAudio;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.net.URL;
import java.text.NumberFormat;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Controlador de la vista secundaria de registro (Tarea 12 integrada).
 *
 * <p>Se mantiene el diseno FXML original y se adapta la logica al modelo actual
 * del repositorio: estados y catalogos como texto, constructores con id y
 * calculo de valores mediante las clases Grabacion y Mezcla.</p>
 *
 * <p>No hay persistencia real en esta entrega. Al guardar, la solicitud se
 * entrega mediante un callback al controlador principal, que la agrega a la
 * tabla de demostracion en memoria.</p>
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

    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtSesiones;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private Label lblValor;

    @FXML private VBox panelGrabacion;
    @FXML private TextField txtPistas;
    @FXML private ComboBox<String> cmbFormato;

    @FXML private VBox panelMezcla;
    @FXML private ComboBox<String> cmbGenero;
    @FXML private ComboBox<String> cmbEntrega;

    @FXML private CheckBox chkArtistaNuevo;
    @FXML private VBox panelArtistaExistente;
    @FXML private ComboBox<Artista> cmbArtista;
    @FXML private VBox panelArtistaNuevo;
    @FXML private TextField txtCodigoArtista;
    @FXML private TextField txtNombreArtista;
    @FXML private TextField txtCorreoArtista;
    @FXML private Button btnRegistrarArtista;

    @FXML private Label lblMensaje;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private ObservableList<Artista> artistas = FXCollections.observableArrayList();
    private Set<String> codigosExistentes = new HashSet<>();

    private Consumer<OrdenAudio> onGuardar;
    private Runnable onCancelar;

    private final NumberFormat formatoMoneda =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_GRABACION, TIPO_MEZCLA));
        cmbEstado.setItems(FXCollections.observableArrayList(ESTADO_PENDIENTE));
        cmbEstado.setValue(ESTADO_PENDIENTE);

        cmbFormato.setItems(FXCollections.observableArrayList(FORMATO_MONO, FORMATO_ESTEREO));
        cmbGenero.setItems(FXCollections.observableArrayList(GENERO_VOZ, GENERO_INSTRUMENTAL));
        cmbEntrega.setItems(FXCollections.observableArrayList(ENTREGA_DIGITAL, ENTREGA_MASTERIZADA));

        cmbArtista.setItems(artistas);

        txtCodigo.setText("AUD-0001");
        txtCodigoArtista.setText("ENT-0001");

        txtSesiones.textProperty().addListener((obs, anterior, actual) -> actualizarValor());
        txtPistas.textProperty().addListener((obs, anterior, actual) -> actualizarValor());
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarValor());
        cmbFormato.valueProperty().addListener((obs, anterior, actual) -> actualizarValor());
        cmbGenero.valueProperty().addListener((obs, anterior, actual) -> actualizarValor());
        cmbEntrega.valueProperty().addListener((obs, anterior, actual) -> actualizarValor());

        actualizarCamposTipo();
        actualizarCamposArtista();
    }

    public void setArtistas(ObservableList<Artista> artistas) {
        this.artistas = artistas == null ? FXCollections.observableArrayList() : artistas;
        cmbArtista.setItems(this.artistas);
        if (!this.artistas.isEmpty()) {
            cmbArtista.getSelectionModel().selectFirst();
        }
    }

    public void setCodigosExistentes(Collection<String> codigos) {
        this.codigosExistentes = codigos == null ? new HashSet<>() : new HashSet<>(codigos);
    }

    public void setSiguienteCodigo(String codigo) {
        if (codigo != null && !codigo.isBlank()) {
            txtCodigo.setText(codigo);
        }
    }

    public void setSiguienteCodigoArtista(String codigo) {
        if (codigo != null && !codigo.isBlank()) {
            txtCodigoArtista.setText(codigo);
        }
    }

    public void setOnGuardar(Consumer<OrdenAudio> onGuardar) {
        this.onGuardar = onGuardar;
    }

    public void setOnCancelar(Runnable onCancelar) {
        this.onCancelar = onCancelar;
    }

    @FXML
    private void onTipoCambiado() {
        actualizarCamposTipo();
    }

    @FXML
    private void onModoArtistaCambiado() {
        actualizarCamposArtista();
    }

    @FXML
    private void onRegistrarArtista() {
        try {
            registrarArtistaEnSesion(true);
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = validarCodigo();
            String descripcion = validarDescripcion();
            int sesiones = parsearEntero(txtSesiones, "La cantidad de sesiones", 1, 100);
            validarEstadoInicial();
            Artista artista = validarArtista();
            String tipo = cmbTipo.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Selecciona el tipo de solicitud: Grabacion o Mezcla.");
            }

            OrdenAudio orden = TIPO_GRABACION.equals(tipo)
                    ? crearGrabacion(codigo, descripcion, sesiones, artista)
                    : crearMezcla(codigo, descripcion, sesiones, artista);

            if (onGuardar != null) {
                onGuardar.accept(orden);
            }
            lblMensaje.setText("Solicitud " + orden.getCodigo()
                    + " validada y agregada a la tabla en memoria. "
                    + "La persistencia real se implementa en la tarea 16.");
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        if (onCancelar != null) {
            onCancelar.run();
        }
        cerrarVentana();
    }

    private void actualizarCamposTipo() {
        String tipo = cmbTipo.getValue();
        boolean grabacion = TIPO_GRABACION.equals(tipo);
        boolean mezcla = TIPO_MEZCLA.equals(tipo);

        aplicarVisibilidad(panelGrabacion, grabacion);
        aplicarVisibilidad(panelMezcla, mezcla);

        if (!grabacion) {
            txtPistas.clear();
            cmbFormato.getSelectionModel().clearSelection();
        }
        if (!mezcla) {
            cmbGenero.getSelectionModel().clearSelection();
            cmbEntrega.getSelectionModel().clearSelection();
        }

        actualizarValor();
    }

    private void actualizarCamposArtista() {
        boolean nuevo = chkArtistaNuevo.isSelected();
        aplicarVisibilidad(panelArtistaExistente, !nuevo);
        aplicarVisibilidad(panelArtistaNuevo, nuevo);
        btnRegistrarArtista.setDisable(!nuevo);

        if (nuevo) {
            cmbArtista.getSelectionModel().clearSelection();
        } else {
            txtCodigoArtista.clear();
            txtNombreArtista.clear();
            txtCorreoArtista.clear();
        }
    }

    private void aplicarVisibilidad(Node nodo, boolean visible) {
        if (nodo == null) {
            return;
        }
        nodo.setVisible(visible);
        nodo.setManaged(visible);
        nodo.setDisable(!visible);
    }

    private void actualizarValor() {
        if (lblValor == null) {
            return;
        }
        try {
            int sesiones = parsearEnteroSinMostrar(txtSesiones);
            String tipo = cmbTipo.getValue();
            double valor;
            if (TIPO_GRABACION.equals(tipo)) {
                int pistas = parsearEnteroSinMostrar(txtPistas);
                String formato = cmbFormato.getValue();
                if (formato == null) {
                    lblValor.setText("-");
                    return;
                }
                valor = sesiones * pistas
                        * Grabacion.tarifaFormato(Grabacion.formatoDesde(formato));
            } else if (TIPO_MEZCLA.equals(tipo)) {
                String genero = cmbGenero.getValue();
                String entrega = cmbEntrega.getValue();
                if (genero == null || entrega == null) {
                    lblValor.setText("-");
                    return;
                }
                valor = sesiones * (Mezcla.tarifaGenero(Mezcla.generoDesde(genero))
                        + Mezcla.recargoEntrega(Mezcla.entregaDesde(entrega)));
            } else {
                lblValor.setText("-");
                return;
            }
            lblValor.setText(formatoMoneda.format(valor));
        } catch (IllegalArgumentException e) {
            lblValor.setText("-");
        }
    }

    private OrdenAudio crearGrabacion(String codigo, String descripcion, int sesiones,
                                      Artista artista) {
        int pistas = parsearEntero(txtPistas, "La cantidad de pistas", 1, 500);
        String formato = cmbFormato.getValue();
        if (formato == null) {
            throw new IllegalArgumentException("Selecciona el formato de grabacion: Mono o Estereo.");
        }
        return new Grabacion(0, codigo, descripcion, sesiones, ESTADO_PENDIENTE,
                artista, pistas, formato);
    }

    private OrdenAudio crearMezcla(String codigo, String descripcion, int sesiones,
                                   Artista artista) {
        String genero = cmbGenero.getValue();
        if (genero == null) {
            throw new IllegalArgumentException("Selecciona el genero de la mezcla: Voz o Instrumental.");
        }
        String entrega = cmbEntrega.getValue();
        if (entrega == null) {
            throw new IllegalArgumentException("Selecciona el tipo de entrega: Digital o Masterizada.");
        }
        return new Mezcla(0, codigo, descripcion, sesiones, ESTADO_PENDIENTE,
                artista, genero, entrega);
    }

    private String validarCodigo() {
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            throw new IllegalArgumentException("El codigo de la solicitud es obligatorio.");
        }
        if (!codigo.matches("AUD-\\d{4}")) {
            throw new IllegalArgumentException("El codigo debe tener el formato AUD-0000.");
        }
        if (codigosExistentes.contains(codigo)) {
            throw new IllegalArgumentException("El codigo " + codigo
                    + " ya existe. Usa un codigo unico.");
        }
        return codigo;
    }

    private String validarDescripcion() {
        String descripcion = txtDescripcion.getText() == null ? "" : txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            throw new IllegalArgumentException("La descripcion de la solicitud es obligatoria.");
        }
        return descripcion;
    }

    private void validarEstadoInicial() {
        String estado = cmbEstado.getValue();
        if (estado == null || !ESTADO_PENDIENTE.equalsIgnoreCase(estado)) {
            throw new IllegalArgumentException("Una solicitud nueva debe comenzar en estado Pendiente.");
        }
    }

    private Artista validarArtista() {
        if (chkArtistaNuevo.isSelected()) {
            return registrarArtistaEnSesion(false);
        }
        Artista artista = cmbArtista.getValue();
        if (artista == null) {
            throw new IllegalArgumentException("Selecciona un artista existente o registra uno nuevo.");
        }
        return artista;
    }

    private Artista registrarArtistaEnSesion(boolean mostrarConfirmacion) {
        String codigo = txtCodigoArtista.getText() == null ? "" : txtCodigoArtista.getText().trim();
        if (codigo.isEmpty()) {
            throw new IllegalArgumentException("El codigo del artista es obligatorio.");
        }
        if (!codigo.matches("ENT-\\d{4}")) {
            throw new IllegalArgumentException("El codigo del artista debe tener el formato ENT-0000.");
        }

        Artista artista = new Artista(0, codigo, txtNombreArtista.getText(), txtCorreoArtista.getText());
        for (Artista existente : artistas) {
            if (existente.getCodigo().equalsIgnoreCase(artista.getCodigo())) {
                throw new IllegalArgumentException("El codigo " + codigo
                        + " ya esta registrado para otro artista.");
            }
        }

        artistas.add(artista);
        cmbArtista.getSelectionModel().select(artista);

        if (mostrarConfirmacion) {
            chkArtistaNuevo.setSelected(false);
            actualizarCamposArtista();
            mostrarExito("Artista " + artista.getCodigo()
                    + " registrado en la sesion. La unicidad en base de datos se valida en la tarea 16.");
        }
        return artista;
    }

    private int parsearEntero(TextField campo, String nombre, int minimo, int maximo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nombre + " es obligatoria.");
        }
        try {
            int valor = Integer.parseInt(texto);
            if (valor < minimo || valor > maximo) {
                throw new IllegalArgumentException(nombre + " debe estar entre " + minimo
                        + " y " + maximo + ".");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un numero entero.");
        }
    }

    private int parsearEnteroSinMostrar(TextField campo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Sin valor");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Sin valor");
        }
    }

    private void mostrarError(String mensaje) {
        limpiarEstiloMensaje();
        lblMensaje.getStyleClass().add("mensaje-error");
        lblMensaje.setText("Error: " + mensaje);
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("AudioNorte");
        alerta.setHeaderText("No se pudo guardar la solicitud");
        alerta.setContentText(mensaje);
        aplicarEstilos(alerta);
        alerta.showAndWait();
    }

    private void mostrarExito(String mensaje) {
        limpiarEstiloMensaje();
        lblMensaje.getStyleClass().add("mensaje-ok");
        lblMensaje.setText(mensaje);
    }

    private void limpiarEstiloMensaje() {
        if (lblMensaje != null) {
            lblMensaje.getStyleClass().removeAll("mensaje-error", "mensaje-ok");
        }
    }

    private void aplicarEstilos(Alert alerta) {
        URL css = getClass().getResource("/cl/duoc/audionorte/css/audionorte.css");
        if (css != null) {
            alerta.getDialogPane().getStylesheets().add(css.toExternalForm());
        }
    }

    private void cerrarVentana() {
        if (lblMensaje == null || lblMensaje.getScene() == null) {
            return;
        }
        Window ventana = lblMensaje.getScene().getWindow();
        if (ventana != null) {
            ventana.hide();
        }
    }
}
