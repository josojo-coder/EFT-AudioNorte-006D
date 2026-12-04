package cl.duoc.audionorte.controller;

import cl.duoc.audionorte.model.Artista;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Controlador del dialogo de alta de artista (Tarea 13).
 * Forma parte de la demostracion de que la hoja CSS tambien se aplica a
 * dialogos y formularios secundarios.
 */
public class ArtistaDialogController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private Label lblError;

    private Artista artista;

    public void setCodigoSugerido(String codigo) {
        txtCodigo.setText(codigo);
    }

    /**
     * Construye el artista usando las validaciones del modelo.
     * Si los datos no son validos, propaga la excepcion para que el dialogo
     * permanezca abierto y muestre el mensaje.
     */
    public void validarYConstruir() {
        lblError.setText("");
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
        String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();
        String correo = txtCorreo.getText() == null ? "" : txtCorreo.getText().trim();

        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre del artista es obligatorio.");
        }
        if (correo.isEmpty()) {
            throw new IllegalArgumentException("El correo del artista es obligatorio.");
        }
        artista = new Artista(0, codigo, nombre, correo);
    }

    public Artista getArtista() {
        return artista;
    }

    public void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.getStyleClass().removeAll("mensaje-error", "mensaje-ok");
        lblError.getStyleClass().add("mensaje-error");
    }
}
