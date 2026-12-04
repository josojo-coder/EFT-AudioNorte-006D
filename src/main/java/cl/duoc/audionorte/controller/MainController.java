package cl.duoc.audionorte.controller;

import cl.duoc.audionorte.App;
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
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Controlador del panel principal de AudioNorte (Tarea 13 integrada).
 *
 * <p>Esta vista comprueba que el tema CSS se aplica a una pantalla completa con
 * navegacion, tarjetas, tabla, chips de estado y botones. Los datos son
 * ficticios y viven en memoria: la persistencia real corresponde al DAO y al
 * Repository existentes en el repositorio.</p>
 */
public class MainController {

    private static final String VISTA_FORMULARIO = "/cl/duoc/audionorte/view/formulario-view.fxml";
    private static final String VISTA_GUIA = "/cl/duoc/audionorte/view/guia-estilos-view.fxml";
    private static final String TIPO_GRABACION = "Grabacion";
    private static final String TIPO_MEZCLA = "Mezcla";
    private static final String ESTADO_PENDIENTE = "Pendiente";
    private static final String ESTADO_EN_PROCESO = "En proceso";
    private static final String ESTADO_FINALIZADA = "Finalizada";

    private static final NumberFormat MONEDA =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML private ScrollPane scrollContenido;
    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenAudio> tablaSolicitudes;
    @FXML private TableColumn<OrdenAudio, String> colCodigo;
    @FXML private TableColumn<OrdenAudio, String> colTipo;
    @FXML private TableColumn<OrdenAudio, String> colArtista;
    @FXML private TableColumn<OrdenAudio, Number> colSesiones;
    @FXML private TableColumn<OrdenAudio, String> colEstado;
    @FXML private TableColumn<OrdenAudio, Number> colValor;

    @FXML private Label lblTotal;
    @FXML private Label lblPendientes;
    @FXML private Label lblEnProceso;
    @FXML private Label lblFinalizadas;
    @FXML private Label lblIngresos;
    @FXML private Label lblConteo;
    @FXML private Label lblSeleccion;

    @FXML private Button btnNueva;
    @FXML private Button btnNuevaGrabacion;
    @FXML private Button btnNuevaMezcla;
    @FXML private Button btnVerFicha;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnNavArtistas;

    private final ObservableList<OrdenAudio> solicitudes = FXCollections.observableArrayList();
    private final ObservableList<Artista> artistas = FXCollections.observableArrayList();
    private FilteredList<OrdenAudio> solicitudesFiltradas;

    @FXML
    private void initialize() {
        configurarTabla();
        tablaSolicitudes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        cargarDatosDemostracion();

        solicitudesFiltradas = new FilteredList<>(solicitudes, solicitud -> true);
        tablaSolicitudes.setItems(solicitudesFiltradas);

        txtBuscar.textProperty().addListener((observable, anterior, actual) -> aplicarFiltro(actual));
        tablaSolicitudes.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, actual) -> actualizarSeleccion(actual));

        actualizarIndicadores();
        actualizarSeleccion(null);
        tablaSolicitudes.setPlaceholder(crearPlaceholder());
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(dato -> new ReadOnlyStringWrapper(dato.getValue().getCodigo()));
        colTipo.setCellValueFactory(dato -> new ReadOnlyStringWrapper(dato.getValue().getTipo()));
        colArtista.setCellValueFactory(dato -> new ReadOnlyStringWrapper(
                dato.getValue().getArtista() == null ? "" : dato.getValue().getArtista().getNombre()));
        colSesiones.setCellValueFactory(dato -> new ReadOnlyObjectWrapper<>(dato.getValue().getCantidadSesiones()));
        colEstado.setCellValueFactory(dato -> new ReadOnlyStringWrapper(dato.getValue().getEstado()));
        colValor.setCellValueFactory(dato -> new ReadOnlyObjectWrapper<>(dato.getValue().calcularValor()));

        colTipo.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(String tipo, boolean vacio) {
                super.updateItem(tipo, vacio);
                if (vacio || tipo == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label chip = new Label(tipo);
                chip.getStyleClass().addAll("chip", TIPO_GRABACION.equals(tipo)
                        ? "chip-grabacion" : "chip-mezcla");
                setGraphic(chip);
                setText(null);
            }
        });

        colEstado.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean vacio) {
                super.updateItem(estado, vacio);
                if (vacio || estado == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label chip = new Label(estado);
                chip.getStyleClass().addAll("chip-estado", claseEstado(estado));
                setGraphic(chip);
                setText(null);
            }
        });

        colSesiones.setCellFactory(columna -> {
            TableCell<OrdenAudio, Number> celda = new TableCell<>() {
                @Override
                protected void updateItem(Number sesiones, boolean vacio) {
                    super.updateItem(sesiones, vacio);
                    setText(vacio || sesiones == null ? null : String.valueOf(sesiones.intValue()));
                }
            };
            celda.getStyleClass().add("celda-centrada");
            return celda;
        });

        colValor.setCellFactory(columna -> {
            TableCell<OrdenAudio, Number> celda = new TableCell<>() {
                @Override
                protected void updateItem(Number valor, boolean vacio) {
                    super.updateItem(valor, vacio);
                    setText(vacio || valor == null ? null : pesos(valor.doubleValue()));
                }
            };
            celda.getStyleClass().add("celda-valor");
            return celda;
        });

        tablaSolicitudes.setRowFactory(tabla -> {
            javafx.scene.control.TableRow<OrdenAudio> fila = new javafx.scene.control.TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !fila.isEmpty()) {
                    mostrarFicha(fila.getItem());
                }
            });
            return fila;
        });
    }

    private Label crearPlaceholder() {
        Label placeholder = new Label("No hay solicitudes que coincidan con la busqueda.");
        placeholder.getStyleClass().add("placeholder-tabla");
        return placeholder;
    }

    private void cargarDatosDemostracion() {
        Artista losAndes = new Artista(0, "ENT-0001", "Los Andes Rock", "contacto@losandesrock.cl");
        Artista bandaSolar = new Artista(0, "ENT-0002", "Banda Solar", "produccion@bandasolar.cl");
        Artista trioPacifico = new Artista(0, "ENT-0003", "Trio Pacifico", "hola@triopacifico.cl");
        Artista vozValparaiso = new Artista(0, "ENT-0004", "Voz de Valparaiso", "estudio@vozvalparaiso.cl");
        artistas.setAll(losAndes, bandaSolar, trioPacifico, vozValparaiso);

        solicitudes.setAll(
                new Grabacion(0, "AUD-0001", "Sesion de baterias EP Norte", 2,
                        "En proceso", losAndes, 10, "estereo"),
                new Mezcla(0, "AUD-0002", "Mezcla instrumental single Sur", 3,
                        "Pendiente", bandaSolar, "instrumental", "masterizada"),
                new Grabacion(0, "AUD-0003", "Voces y coros jingle radio", 1,
                        "Finalizada", trioPacifico, 6, "mono"),
                new Mezcla(0, "AUD-0004", "Master de EP Ruta Norte", 2,
                        "En proceso", losAndes, "voz", "digital"),
                new Grabacion(0, "AUD-0005", "Grabacion de cuerdas documental", 4,
                        "Pendiente", vozValparaiso, 8, "estereo"),
                new Mezcla(0, "AUD-0006", "Mezcla final campana verano", 1,
                        "Finalizada", bandaSolar, "instrumental", "digital")
        );
    }

    private void aplicarFiltro(String texto) {
        String busqueda = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        solicitudesFiltradas.setPredicate(solicitud -> {
            if (busqueda.isEmpty()) {
                return true;
            }
            return solicitud.getCodigo().toLowerCase(Locale.ROOT).contains(busqueda)
                    || (solicitud.getArtista() != null
                        && solicitud.getArtista().getNombre().toLowerCase(Locale.ROOT).contains(busqueda))
                    || solicitud.getTipo().toLowerCase(Locale.ROOT).contains(busqueda)
                    || solicitud.getEstado().toLowerCase(Locale.ROOT).contains(busqueda);
        });
        actualizarConteo();
    }

    private void actualizarIndicadores() {
        int pendientes = contar(ESTADO_PENDIENTE);
        int enProceso = contar(ESTADO_EN_PROCESO);
        int finalizadas = contar(ESTADO_FINALIZADA);
        double ingresos = solicitudes.stream().mapToDouble(OrdenAudio::calcularValor).sum();

        lblTotal.setText(String.valueOf(solicitudes.size()));
        lblPendientes.setText(String.valueOf(pendientes));
        lblEnProceso.setText(String.valueOf(enProceso));
        lblFinalizadas.setText(String.valueOf(finalizadas));
        lblIngresos.setText(pesos(ingresos));
        actualizarConteo();
    }

    private void actualizarConteo() {
        int visibles = solicitudesFiltradas == null ? solicitudes.size() : solicitudesFiltradas.size();
        lblConteo.setText(visibles + (visibles == 1 ? " solicitud" : " solicitudes"));
    }

    private int contar(String estado) {
        return (int) solicitudes.stream()
                .filter(solicitud -> estado.equals(solicitud.getEstado()))
                .count();
    }

    private void actualizarSeleccion(OrdenAudio solicitud) {
        boolean haySeleccion = solicitud != null;
        btnVerFicha.setDisable(!haySeleccion);
        btnEditar.setDisable(!haySeleccion);
        btnEliminar.setDisable(!haySeleccion);

        if (!haySeleccion) {
            lblSeleccion.setText("Selecciona una fila para ver su ficha "
                    + "o revisar las acciones disponibles.");
            return;
        }
        lblSeleccion.setText(solicitud.getCodigo() + " | " + solicitud.getTipo()
                + " | " + solicitud.getArtista().getNombre()
                + " | " + pesos(solicitud.calcularValor()));
    }

    @FXML
    private void onNuevaSolicitud() {
        abrirFormulario(null);
    }

    @FXML
    private void onNuevaGrabacion() {
        abrirFormulario(TIPO_GRABACION);
    }

    @FXML
    private void onNuevaMezcla() {
        abrirFormulario(TIPO_MEZCLA);
    }

    @FXML
    private void onVerFicha() {
        OrdenAudio seleccionada = tablaSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            mostrarFicha(seleccionada);
        }
    }

    private void mostrarFicha(OrdenAudio solicitud) {
        String detalle = solicitud.obtenerResumen()
                + "\n\nDescripcion: " + solicitud.getDescripcion()
                + "\nSesiones: " + solicitud.getCantidadSesiones()
                + "\nEstado: " + solicitud.getEstado()
                + "\nValor calculado: " + pesos(solicitud.calcularValor());

        if (solicitud instanceof Grabacion grabacion) {
            detalle += "\nPistas: " + grabacion.getPistas()
                    + "\nFormato: " + Grabacion.etiquetaFormato(grabacion.getFormato());
        } else if (solicitud instanceof Mezcla mezcla) {
            detalle += "\nGenero: " + Mezcla.etiquetaGenero(mezcla.getGenero())
                    + "\nEntrega: " + Mezcla.etiquetaEntrega(mezcla.getEntrega());
        }

        Alert alerta = crearAlerta(Alert.AlertType.INFORMATION, "Ficha de la solicitud", detalle);
        alerta.showAndWait();
    }

    @FXML
    private void onEditar() {
        mostrarAlcance("Edicion de solicitudes",
                "La edicion con codigo bloqueado y validacion corresponde a la tarea 17.\n\n"
                        + "En esta entrega el foco es el tema CSS; por eso no se simula una edicion real.");
    }

    @FXML
    private void onEliminar() {
        mostrarAlcance("Eliminacion de solicitudes",
                "La eliminacion con confirmacion corresponde a la tarea 18.\n\n"
                        + "En esta entrega el foco es el tema CSS; por eso no se simula una eliminacion real.");
    }

    @FXML
    private void onNavPanel() {
        if (scrollContenido != null) {
            scrollContenido.setVvalue(0);
        }
    }

    @FXML
    private void onNavSolicitudes() {
        tablaSolicitudes.requestFocus();
        if (!tablaSolicitudes.getItems().isEmpty()) {
            tablaSolicitudes.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void onNavArtistas() {
        mostrarAlcance("Modulo de artistas",
                "La vista de artistas se puede construir con el mismo tema y la misma hoja CSS.\n\n"
                        + "Para esta tarea se incluyen artistas ficticios en el selector del formulario.");
    }

    @FXML
    private void onAbrirGuiaEstilos() {
        abrirVentana(VISTA_GUIA, "AudioNorte - Guia de estilo", 1180, 860);
    }

    private void abrirFormulario(String tipoInicial) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_FORMULARIO));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.setContexto(solicitudes, artistas, siguienteCodigo(), tipoInicial);

            Scene escena = new Scene(root, 1160, 900);
            aplicarHoja(escena);

            Stage ventana = new Stage();
            ventana.initOwner(ventanaPrincipal());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle(tipoInicial == null
                    ? "AudioNorte - Nueva solicitud"
                    : "AudioNorte - Nueva " + tipoInicial.toLowerCase(Locale.ROOT));
            ventana.setMinWidth(980.0);
            ventana.setMinHeight(720.0);
            ventana.setScene(escena);
            ventana.showAndWait();

            tablaSolicitudes.refresh();
            actualizarIndicadores();
            actualizarSeleccion(tablaSolicitudes.getSelectionModel().getSelectedItem());
        } catch (IOException excepcion) {
            mostrarAlcance("No se pudo abrir el formulario", excepcion.getMessage());
        }
    }

    private void abrirVentana(String rutaFxml, String titulo, double ancho, double alto) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent root = loader.load();
            Scene escena = new Scene(root, ancho, alto);
            aplicarHoja(escena);

            Stage ventana = new Stage();
            ventana.initOwner(ventanaPrincipal());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle(titulo);
            ventana.setMinWidth(980.0);
            ventana.setMinHeight(700.0);
            ventana.setScene(escena);
            ventana.showAndWait();
        } catch (IOException excepcion) {
            mostrarAlcance("No se pudo abrir la vista", excepcion.getMessage());
        }
    }

    private void aplicarHoja(Scene escena) {
        URL css = getClass().getResource(App.HOJA_ESTILOS);
        if (css != null) {
            escena.getStylesheets().add(css.toExternalForm());
        }
    }

    private Window ventanaPrincipal() {
        return tablaSolicitudes.getScene() == null ? null : tablaSolicitudes.getScene().getWindow();
    }

    private Alert crearAlerta(Alert.AlertType tipo, String titulo, String contenido) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(contenido);
        alerta.initOwner(ventanaPrincipal());
        URL css = getClass().getResource(App.HOJA_ESTILOS);
        if (css != null) {
            alerta.getDialogPane().getStylesheets().add(css.toExternalForm());
            alerta.getDialogPane().getStyleClass().add("dialogo-audionorte");
        }
        return alerta;
    }

    private void mostrarAlcance(String titulo, String mensaje) {
        crearAlerta(Alert.AlertType.INFORMATION, titulo, mensaje).showAndWait();
    }

    private String siguienteCodigo() {
        int mayor = 0;
        for (OrdenAudio solicitud : solicitudes) {
            String codigo = solicitud.getCodigo();
            if (codigo != null && codigo.startsWith("AUD-")) {
                try {
                    mayor = Math.max(mayor, Integer.parseInt(codigo.substring(4)));
                } catch (NumberFormatException ignorado) {
                    // Un codigo invalido no impide calcular el siguiente.
                }
            }
        }
        return String.format("AUD-%04d", mayor + 1);
    }

    private static String claseEstado(String estado) {
        if (ESTADO_PENDIENTE.equals(estado)) {
            return "estado-pendiente";
        }
        if (ESTADO_EN_PROCESO.equals(estado)) {
            return "estado-proceso";
        }
        return "estado-finalizada";
    }

    static String pesos(double valor) {
        return MONEDA.format(valor);
    }

    /** Solo para pruebas de la entrega. */
    public List<String> codigosVisibles() {
        return solicitudesFiltradas.stream()
                .map(OrdenAudio::getCodigo)
                .collect(Collectors.toList());
    }
}
