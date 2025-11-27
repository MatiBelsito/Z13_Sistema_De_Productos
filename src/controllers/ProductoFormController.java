package controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Producto;

public class ProductoFormController implements Initializable {

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtPrecio;

    @FXML
    private TextField txtIva;

    @FXML
    private Button btnAceptar;

    @FXML
    private Button btnCancelar;

    @FXML
    private Label lblError;

    private Producto producto;
    private boolean confirmado = false;

    public Producto getProducto() {
        return confirmado ? producto : null;
    }

    public void setProducto(Producto p) {
        this.producto = p;

        if (p != null) {
            txtNombre.setText(p.getNombre());
            txtPrecio.setText(String.valueOf(p.getPrecio()));
            txtIva.setText(String.valueOf(p.getIva()));
        }
    }

    @FXML
    private void aceptar() {
        try {
            lblError.setText(""); // limpiar mensaje previo

            String nombre = txtNombre.getText();
            double precio = Double.parseDouble(txtPrecio.getText());
            double iva = Double.parseDouble(txtIva.getText());

            if (nombre == null || nombre.isBlank()) {
                lblError.setText("El nombre no puede estar vacío.");
                return;
            }

            if (precio < 0) {
                lblError.setText("El precio no puede ser negativo.");
                return;
            }

            if (producto == null) {
                producto = new Producto(nombre, precio, iva);
            } else {
                producto.setNombre(nombre);
                producto.setPrecio(precio);
                producto.setIva(iva);
            }

            confirmado = true;
            cerrarVentana();

        } catch (NumberFormatException ex) {
            lblError.setText("Precio o IVA inválidos (use solo números).");
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (lblError != null) {
            lblError.setText("");
        }
    }
}
