package cl.duoc.audionorte.controller;

import cl.duoc.audionorte.exception.ValidacionException;
import cl.duoc.audionorte.model.Artista;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Controlador del diálogo de alta de artista.
 *
 * <p>La vista {@code artista-dialog.fxml} declara este controlador y todos sus
 * campos se inyectan con {@link FXML}. El formulario de solicitudes le entrega
 * el código sugerido y recupera el {@link Artista} construido, de modo que los
 * datos viajan entre controladores y no por variables globales.</p>
 */
public class ArtistaDialogController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private Label lblError;

    private Artista artista;

    /**
     * Precarga el código sugerido por el formulario que abrió el diálogo.
     */
    public void setCodigoSugerido(String codigo) {
        txtCodigo.setText(codigo == null ? "" : codigo);
    }

    /**
     * Valida los campos y construye el artista. Si algún dato es inválido lanza
     * {@link ValidacionException} para que el diálogo permanezca abierto y
     * muestre el mensaje descriptivo.
     */
    public Artista construirArtista() {
        String codigo = texto(txtCodigo);
        String nombre = texto(txtNombre);
        String correo = texto(txtCorreo);

        if (nombre.isEmpty()) {
            throw new ValidacionException("El nombre del artista es obligatorio.");
        }
        if (correo.isEmpty()) {
            throw new ValidacionException("El correo del artista es obligatorio.");
        }

        artista = new Artista(0, codigo, nombre, correo);
        return artista;
    }

    public Artista getArtista() {
        return artista;
    }

    public void mostrarError(String mensaje) {
        lblError.setText(mensaje == null ? "Datos del artista inválidos." : mensaje);
        lblError.getStyleClass().removeAll("mensaje-error", "mensaje-ok");
        lblError.getStyleClass().add("mensaje-error");
    }

    public void limpiarError() {
        lblError.setText("");
    }

    private static String texto(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }
}
