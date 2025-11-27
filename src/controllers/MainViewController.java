package controllers;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.GestorProductos;
import model.Producto;
import persistencia.GestorArchivosProductos;

public class MainViewController implements Initializable {

    @FXML
    private TableView<Producto> tablaProductos;

    @FXML
    private TableColumn<Producto, Integer> colId;

    @FXML
    private TableColumn<Producto, String> colNombre;

    @FXML
    private TableColumn<Producto, Double> colPrecio;

    @FXML
    private TableColumn<Producto, Double> colIva;

    @FXML
    private TableColumn<Producto, Double> colPrecioConIva;

    @FXML
    private Button btnAgregar;

    @FXML
    private Button btnModificar;

    @FXML
    private Button btnEliminar;

    @FXML
    private Button btnVerTotal;

    @FXML
    private Label lblTotal;

    @FXML
    private Label lblMensaje;

    private ObservableList<Producto> listaProductos;
    private GestorProductos gestor;
    private GestorArchivosProductos gestorArchivos;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        listaProductos = FXCollections.observableArrayList();
        tablaProductos.setItems(listaProductos);

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colIva.setCellValueFactory(new PropertyValueFactory<>("iva"));
        colPrecioConIva.setCellValueFactory(new PropertyValueFactory<>("precioConIva"));

        gestor = new GestorProductos();
gestorArchivos = new GestorArchivosProductos("productos.txt", "productos.dat");

// Cargar desde archivos (primero binario, si no hay datos, desde texto)
List<Producto> cargados = gestorArchivos.leerDesdeBinario();
if (cargados.isEmpty()) {
    cargados = gestorArchivos.leerDesdeTexto();
}

// 🔹 Sincronizar el contador estático con el mayor ID de la lista cargada
Producto.reiniciarContadorDesdeLista(cargados);

for (Producto p : cargados) {
    gestor.agregarProducto(p);
}

listaProductos.addAll(gestor.getProductos());


        lblTotal.setText(String.valueOf(gestor.calcularTotalConIva()));
        if (lblMensaje != null) {
            lblMensaje.setText("");
        }
    }

    @FXML
    private void verTotal() {
        double total = gestor.calcularTotalConIva();
        lblTotal.setText(String.valueOf(total));
        if (lblMensaje != null) {
            lblMensaje.setText("Total recalculado correctamente.");
        }
    }

    @FXML
    private void agregar() {
        if (lblMensaje != null) lblMensaje.setText("");
        abrirFormulario(null);
    }

    @FXML
    private void modificar() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            if (lblMensaje != null) {
                lblMensaje.setText("Debe seleccionar un producto para modificar.");
            }
            return;
        }

        if (lblMensaje != null) lblMensaje.setText("");
        abrirFormulario(seleccionado);
    }

    @FXML
    private void eliminar() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            if (lblMensaje != null) {
                lblMensaje.setText("Debe seleccionar un producto para eliminar.");
            }
            return;
        }

        if (gestor.eliminarPorId(seleccionado.getId())) {
            listaProductos.remove(seleccionado);
            actualizarPersistenciaYTotal();
            if (lblMensaje != null) {
                lblMensaje.setText("Producto eliminado correctamente.");
            }
        } else {
            if (lblMensaje != null) {
                lblMensaje.setText("No se pudo eliminar el producto.");
            }
        }
    }

    private void abrirFormulario(Producto productoExistente) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/producto_form.fxml"));

            Scene scene = new Scene(loader.load());

            ProductoFormController controller = loader.getController();
            controller.setProducto(productoExistente);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(productoExistente == null ? "Nuevo producto" : "Editar producto");
            stage.setScene(scene);
            stage.showAndWait();

            Producto resultado = controller.getProducto();

            if (resultado != null) {
                if (productoExistente == null) {
                    // Alta
                    if (gestor.agregarProducto(resultado)) {
                        listaProductos.add(resultado);
                        if (lblMensaje != null) {
                            lblMensaje.setText("Producto agregado correctamente.");
                        }
                    } else {
                        if (lblMensaje != null) {
                            lblMensaje.setText("No se pudo agregar el producto (ID duplicado).");
                        }
                    }
                } else {
                    // Edición: el objeto ya fue modificado en el formulario
                    tablaProductos.refresh();
                    if (lblMensaje != null) {
                        lblMensaje.setText("Producto modificado correctamente.");
                    }
                }
                actualizarPersistenciaYTotal();
            }

        } catch (IOException e) {
            e.printStackTrace();
            if (lblMensaje != null) {
                lblMensaje.setText("Error al abrir el formulario.");
            }
        }
    }

    private void actualizarPersistenciaYTotal() {
        gestorArchivos.guardarTodosEnTexto(gestor.getProductos());
        gestorArchivos.guardarTodosEnBinario(gestor.getProductos());
        lblTotal.setText(String.valueOf(gestor.calcularTotalConIva()));
    }
}
