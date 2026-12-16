package cl.duoc.concesionaria.controller;

import cl.duoc.concesionaria.dao.DAO;
import cl.duoc.concesionaria.dao.DAOImplement;
import cl.duoc.concesionaria.dao.PersistenciaException;
import cl.duoc.concesionaria.model.Vehiculo;
import cl.duoc.concesionaria.model.VehiculoNuevo;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

public class InventarioController {

    private final DAO dao = new DAOImplement();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtBuscarId;

    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, Integer> colId;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colMarca;
    @FXML private TableColumn<Vehiculo, String> colModelo;
    @FXML private TableColumn<Vehiculo, Integer> colAnio;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colEstado;
    @FXML private TableColumn<Vehiculo, String> colPrecio;

    @FXML private Label lblMensaje;

    private MainController main;

    public void setMainController(MainController main) {
        this.main = main;
    }

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
        colAnio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioFabricacion()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(nombreTipo(c.getValue())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecioFinal())));
        tabla.setPlaceholder(new Label("No hay vehículos para mostrar."));

        cargarTabla();
    }

    @FXML
    private void onBuscar() {
        String texto = txtBuscarId.getText().trim();
        if (texto.isEmpty()) {
            cargarTabla();
            mostrarInfo("Mostrando todos los vehículos.");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            mostrarError("ID: debe ser un número entero.");
            return;
        }

        try {
            Vehiculo encontrado = null;
            for (Vehiculo v : dao.obtenerTodos()) {
                if (v.getId() == id) {
                    encontrado = v;
                    break;
                }
            }

            if (encontrado == null) {
                tabla.getItems().clear();
                mostrarError("No existe un vehículo con ID " + id + ".");
            } else {
                tabla.setItems(FXCollections.observableArrayList(encontrado));
                mostrarInfo("Vehículo encontrado.");
            }
        } catch (PersistenciaException e) {
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para editar.");
            return;
        }
        if (main != null) {
            main.editarVehiculo(seleccionado);
        }
    }

    @FXML
    private void onEliminar() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private String nombreTipo(Vehiculo vehiculo) {
        if (vehiculo instanceof VehiculoNuevo) {
            return "Nuevo";
        }
        return "Usado";
    }

    private String describir(Vehiculo vehiculo) {
        return vehiculo.getPatente() + " (" + vehiculo.getMarca() + " " + vehiculo.getModelo() + ")";
    }

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 4 10 4 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
