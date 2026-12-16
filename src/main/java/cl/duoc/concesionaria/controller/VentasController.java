package cl.duoc.concesionaria.controller;

import cl.duoc.concesionaria.dao.DAO;
import cl.duoc.concesionaria.dao.DAOImplement;
import cl.duoc.concesionaria.dao.PersistenciaException;
import cl.duoc.concesionaria.model.Vehiculo;
import cl.duoc.concesionaria.model.VehiculoNuevo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

public class VentasController {

    private final DAO dao = new DAOImplement();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtBuscarPatente;

    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colVehiculo;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colPrecioFinal;
    @FXML private TableColumn<Vehiculo, String> colEstado;

    @FXML private Label lblPrecio;
    @FXML private Label lblMensaje;

    private MainController main;

    public void setMainController(MainController main) {
        this.main = main;
    }

    @FXML
    private void initialize() {
        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));
        colVehiculo.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getMarca() + " " + c.getValue().getModelo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(nombreTipo(c.getValue())));
        colPrecioFinal.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecioFinal())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        tabla.setPlaceholder(new Label("No hay vehículos para mostrar."));

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> mostrarPrecio(actual));

        cargarTabla();
    }

    @FXML
    private void onBuscar() {
        String texto = txtBuscarPatente.getText().trim().toUpperCase();
        cargarTabla();
        if (texto.isEmpty()) {
            mostrarInfo("Mostrando todos los vehículos.");
            return;
        }

        ObservableList<Vehiculo> encontrados = FXCollections.observableArrayList();
        for (Vehiculo v : tabla.getItems()) {
            if (v.getPatente().contains(texto)) {
                encontrados.add(v);
            }
        }
        tabla.setItems(encontrados);

        if (encontrados.isEmpty()) {
            mostrarError("No se encontró ningún vehículo con la patente " + texto + ".");
        } else {
            mostrarInfo(encontrados.size() + " vehículo(s) encontrado(s).");
        }
    }

    @FXML
    private void onReservar() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para reservar.");
            return;
        }
        if (!"Disponible".equals(seleccionado.getEstado())) {
            mostrarError("Solo se puede reservar un vehículo Disponible. " + seleccionado.getPatente()
                    + " está " + seleccionado.getEstado() + ".");
            return;
        }
        cambiarEstado(seleccionado, "Reservado", " reservado correctamente.");
    }

    @FXML
    private void onVender() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para vender.");
            return;
        }
        if (!"Reservado".equals(seleccionado.getEstado())) {
            mostrarError("Solo se puede vender un vehículo Reservado. " + seleccionado.getPatente()
                    + " está " + seleccionado.getEstado() + ".");
            return;
        }
        cambiarEstado(seleccionado, "Entregado", " vendido y entregado correctamente.");
    }

    private void cambiarEstado(Vehiculo vehiculo, String nuevoEstado, String textoExito) {
        try {
            vehiculo.setEstado(nuevoEstado);
            dao.actualizar(vehiculo);
            cargarTabla();
            mostrarExito(describir(vehiculo) + textoExito);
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
        mostrarPrecio(null);
    }

    private void mostrarPrecio(Vehiculo vehiculo) {
        if (vehiculo == null) {
            lblPrecio.setText("");
        } else {
            lblPrecio.setText("Precio final: " + formatearPrecio(vehiculo.calcularPrecioFinal()));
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