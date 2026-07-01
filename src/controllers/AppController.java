
package controllers;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import modelo.Producto;
import modelo.ProductoCarrito;


public class AppController implements Initializable {

    @FXML
    private TableView<Producto> tvProductos;

    @FXML
    private TableColumn<Producto , String> colNombre;

    @FXML
    private TableColumn<Producto, Double> colPrecio;

    @FXML
    private TableColumn<Producto, Integer> colStock;

    @FXML
    private ListView<String> lvCarrito;

    @FXML
    private TextField txtCantidad;
    
    private ArrayList<Producto> listaProductos = new ArrayList<>();
    private ArrayList<ProductoCarrito> carrito = new ArrayList<>();
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        cargarProductos();
    }    
    
    public void cargarProductos() {

        
        try {

            ObjectInputStream ois = new ObjectInputStream(new FileInputStream("src/productos.dat"));
            listaProductos = (ArrayList<Producto>) ois.readObject();
            ois.close();
            actualizarTabla();

        } catch (Exception e) {

            mostrarMensaje("Error al leer productos.dat");

        }

    }
    
    public void guardarProductos() {

        try {

            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("productos.dat"));
            oos.writeObject(listaProductos);
            oos.close();

        } catch (Exception e) {

            mostrarMensaje("Error al guardar productos");

        }

    }
    
    public void actualizarTabla() {

        tvProductos.getItems().clear();
        tvProductos.getItems().addAll(listaProductos);

    }
    
    public void agregar() {

        Producto producto = tvProductos.getSelectionModel().getSelectedItem();

        if (producto == null) {

            mostrarMensaje("Seleccione un producto");
            return;
        }

        int cantidad;

        try {
            cantidad = Integer.parseInt(txtCantidad.getText());

        } catch (Exception e) {

            mostrarMensaje("Cantidad invalida");
            return;
        }

        if (cantidad <= 0) {

            mostrarMensaje("La cantidad debe ser mayor a 0");
            return;
        }

        if (cantidad > producto.getStock()) {

            mostrarMensaje("Stock insuficiente");
            return;
        }

        ProductoCarrito item = new ProductoCarrito(producto, cantidad);

        carrito.add(item);
        lvCarrito.getItems().add(producto.getNombre() + " ----- " + cantidad);
        txtCantidad.clear();

    }

    public void confirmarCompra() {

        if (carrito.isEmpty()) {

            mostrarMensaje("El carrito está vacio");
            return;

        }

        double total = 0;

        try {

            BufferedWriter bw = new BufferedWriter(new FileWriter("ticket.txt"));

            bw.write("Nombre - Cantidad - Subtotal");
            bw.newLine();

            for (ProductoCarrito item : carrito) {

                double subtotal = item.getProducto().getPrecio() * item.getCantidad();

                total += subtotal;

                bw.write(item.getProducto().getNombre()+ " - "+ item.getCantidad() + " - "+ subtotal);
                bw.newLine();
                Producto p = item.getProducto();
                p.setStock(p.getStock() - item.getCantidad());

            }

            bw.newLine();
            bw.write("TOTAL A PAGAR: $" + total);

            bw.close();

        } catch (Exception e) {

            mostrarMensaje("Error al generar ticket");
            return;

        }

        guardarProductos();
        carrito.clear();
        lvCarrito.getItems().clear();
        actualizarTabla();
        mostrarMensaje("Compra realizada correctamentee");

    }

    public void mostrarMensaje(String mensaje) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();

    }
    
    
}
