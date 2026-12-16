package cl.duoc.concesionaria.controller;

import cl.duoc.concesionaria.App;
import cl.duoc.concesionaria.model.Vehiculo;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class MainController {

    @FXML
    private StackPane contenedorCentral;

    private Node vistaInicio;

    @FXML
    private void initialize() {
        if (!contenedorCentral.getChildren().isEmpty()) {
            vistaInicio = contenedorCentral.getChildren().get(0);
        }
    }

    @FXML
    public void onInicio() {
        if (vistaInicio != null) {
            contenedorCentral.getChildren().setAll(vistaInicio);
        }
    }

    @FXML
    public void onRegistro() {
        RegistroController registro = cargarVista("Registro.fxml");
        registro.setMainController(this);
    }

    @FXML
    public void onInventario() {
        InventarioController inventario = cargarVista("Inventario.fxml");
        inventario.setMainController(this);
    }

    @FXML
    public void onVenta() {
        VentasController ventas = cargarVista("Ventas.fxml");
        ventas.setMainController(this);
    }

    public void editarVehiculo(Vehiculo vehiculo) {
        RegistroController registro = cargarVista("Registro.fxml");
        registro.setMainController(this);
        registro.cargarParaEditar(vehiculo);
    }

    private <T> T cargarVista(String archivo) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource(archivo));
            Node vista = loader.load();
            contenedorCentral.getChildren().setAll(vista);
            return loader.getController();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar la vista " + archivo, e);
        }
    }
}