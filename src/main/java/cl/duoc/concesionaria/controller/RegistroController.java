package cl.duoc.concesionaria.controller;

import cl.duoc.concesionaria.dao.DAO;
import cl.duoc.concesionaria.dao.DAOImplement;
import cl.duoc.concesionaria.dao.PersistenciaException;
import cl.duoc.concesionaria.model.Sucursal;
import cl.duoc.concesionaria.model.Vehiculo;
import cl.duoc.concesionaria.model.VehiculoNuevo;
import cl.duoc.concesionaria.model.VehiculoUsado;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class RegistroController {

    private final DAO dao = new DAOImplement();

    @FXML private TextField txtId;
    @FXML private TextField txtPatente;
    @FXML private ComboBox<String> cbMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<Sucursal> cbSucursal;
    @FXML private ComboBox<String> cbTipo;

    @FXML private TextField txtGarantia;
    @FXML private ComboBox<String> cbMotor;
    @FXML private CheckBox chkSeguro;

    @FXML private TextField txtKilometraje;
    @FXML private CheckBox chkUnicoDueno;

    @FXML private Button btnGuardar;
    @FXML private Label lblMensaje;

    private MainController main;
    private Vehiculo enEdicion;

    public void setMainController(MainController main) {
        this.main = main;
    }

    @FXML
    private void initialize() {
        cbMarca.setItems(FXCollections.observableArrayList(Vehiculo.MARCAS_PERMITIDAS));
        cbMotor.setItems(FXCollections.observableArrayList(VehiculoNuevo.MOTORES_PERMITIDOS));
        cbTipo.setItems(FXCollections.observableArrayList(VehiculoNuevo.TIPO, VehiculoUsado.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        try {
            cbSucursal.setItems(FXCollections.observableArrayList(dao.obtenerSucursales()));
        } catch (PersistenciaException e) {
            mostrarError("Error al leer las sucursales: " + e.getMessage());
        }

        limpiarFormulario();
    }

    @FXML
    private void onGuardar() {
        Vehiculo vehiculo;
        try {
            vehiculo = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(vehiculo);
                limpiarFormulario();
                mostrarExito(describir(vehiculo) + " registrado correctamente.");
            } else {
                vehiculo.setId(enEdicion.getId());
                dao.actualizar(vehiculo);
                limpiarFormulario();
                mostrarExito(describir(vehiculo) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        boolean estabaEditando = enEdicion != null;
        limpiarFormulario();
        if (estabaEditando) {
            mostrarInfo("Edición cancelada.");
        } else {
            mostrarInfo("Formulario limpiado.");
        }
    }

    public void cargarParaEditar(Vehiculo vehiculo) {
        enEdicion = vehiculo;

        txtId.setText(String.valueOf(vehiculo.getId()));
        txtPatente.setText(vehiculo.getPatente());
        txtPatente.setDisable(true);
        cbMarca.setValue(vehiculo.getMarca());
        txtModelo.setText(vehiculo.getModelo());
        txtAnio.setText(String.valueOf(vehiculo.getAnioFabricacion()));
        txtPrecioBase.setText(String.valueOf(vehiculo.getPrecioBase()));

        for (Sucursal s : cbSucursal.getItems()) {
            if (s.getCodigoSucursal().equals(vehiculo.getSucursal().getCodigoSucursal())) {
                cbSucursal.setValue(s);
            }
        }

        cbTipo.setValue(vehiculo.getTipo());
        cbTipo.setDisable(true);

        if (vehiculo instanceof VehiculoNuevo nuevo) {
            txtGarantia.setText(String.valueOf(nuevo.getGarantiaExtendida()));
            cbMotor.setValue(nuevo.getTipoMotor());
            chkSeguro.setSelected(nuevo.isIncluyeSeguro());
        } else if (vehiculo instanceof VehiculoUsado usado) {
            txtKilometraje.setText(String.valueOf(usado.getKilometraje()));
            chkUnicoDueno.setSelected(usado.isCertificadoUnicoDueno());
        }

        btnGuardar.setText("Guardar cambios");
        mostrarInfo("Editando " + describir(vehiculo) + ". Modifica los datos y presiona Guardar cambios.");
    }

    private Vehiculo crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de vehículo.");
        }

        String patente = txtPatente.getText();
        String marca = cbMarca.getValue();
        String modelo = txtModelo.getText();
        int anio = leerEntero(txtAnio.getText(), "Año: debe ser un número entero.");
        int precioBase = leerEntero(txtPrecioBase.getText().replace(".", ""), "Precio base: debe ser un número entero.");
        Sucursal sucursal = cbSucursal.getValue();
        String estado = (enEdicion == null) ? null : enEdicion.getEstado();

        if (VehiculoNuevo.TIPO.equals(tipo)) {
            int garantia = leerEntero(txtGarantia.getText(), "Garantía extendida: debe ser un número entero.");
            return new VehiculoNuevo(patente, marca, modelo, anio, precioBase, estado, sucursal,
                    garantia, cbMotor.getValue(), chkSeguro.isSelected());
        }

        int kilometraje = leerEntero(txtKilometraje.getText().replace(".", ""), "Kilometraje: debe ser un número entero.");
        return new VehiculoUsado(patente, marca, modelo, anio, precioBase, estado, sucursal,
                kilometraje, chkUnicoDueno.isSelected());
    }

    private int leerEntero(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esNuevo = VehiculoNuevo.TIPO.equals(cbTipo.getValue());
        boolean esUsado = VehiculoUsado.TIPO.equals(cbTipo.getValue());
        txtGarantia.setDisable(!esNuevo);
        cbMotor.setDisable(!esNuevo);
        chkSeguro.setDisable(!esNuevo);
        txtKilometraje.setDisable(!esUsado);
        chkUnicoDueno.setDisable(!esUsado);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        txtId.clear();
        txtPatente.clear();
        txtPatente.setDisable(false);
        cbMarca.setValue(null);
        txtModelo.clear();
        txtAnio.clear();
        txtPrecioBase.clear();
        cbSucursal.setValue(null);
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtGarantia.clear();
        cbMotor.setValue(null);
        chkSeguro.setSelected(false);
        txtKilometraje.clear();
        chkUnicoDueno.setSelected(false);
        btnGuardar.setText("Guardar");
        actualizarCamposPorTipo();
    }

    private String describir(Vehiculo vehiculo) {
        return vehiculo.getPatente() + " (" + vehiculo.getMarca() + " " + vehiculo.getModelo() + ")";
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
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}