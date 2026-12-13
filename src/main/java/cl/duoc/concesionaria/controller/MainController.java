package cl.duoc.concesionaria.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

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
        mostrarVistaTemporal("Registrar o editar vehículo");
    }

    @FXML
    public void onInventario() {
        mostrarVistaTemporal("Inventario de vehículos");
    }

    @FXML
    public void onVenta() {
        mostrarVistaTemporal("Venta de vehículo");
    }

    private void mostrarVistaTemporal(String titulo) {
        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER);
        Label lbl = new Label("Sección: " + titulo);
        lbl.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        box.getChildren().add(lbl);
        contenedorCentral.getChildren().setAll(box);
    }
}