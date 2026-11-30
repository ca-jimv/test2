package cl.duoc.autofix.controller;

import cl.duoc.autofix.dao.VehiculoDAO;
import cl.duoc.autofix.dao.PersistenciaException;
import cl.duoc.autofix.model.Vehiculo;
import cl.duoc.autofix.model.Auto;
import cl.duoc.autofix.model.Furgon;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

/**
 * Controlador de la ventana principal: formulario, tabla y área de mensajes.
 * Accede a los datos únicamente a través de la interfaz VehiculoDAO.
 */
public class MainController {

    // =====================================================================
    // EP3: asigna aquí tu implementación de VehiculoDAO
    //      (por ejemplo: = new MiImplementacionDAO();).
    //      No es necesario modificar ninguna otra parte de esta clase.
    // =====================================================================
    private final VehiculoDAO dao = null;

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtAnioFabricacion;
    @FXML private TextField txtKilometraje;
    @FXML private TextField txtModelo;
    @FXML private CheckBox chkGarantiaFabrica;
    @FXML private CheckBox chkGarantiaActiva;
    @FXML private TextField txtCapacidadCarga;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, Integer> colId;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colMarca;
    @FXML private TableColumn<Vehiculo, Integer> colAnioFabricacion;
    @FXML private TableColumn<Vehiculo, Integer> colKilometraje;
    @FXML private TableColumn<Vehiculo, String> colCosto;

    @FXML private Label lblMensaje;

    /** Registro que se está editando; null cuando el formulario registra uno nuevo. */
    private Vehiculo enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Auto.TIPO, Furgon.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colAnioFabricacion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioFabricacion()));
        colKilometraje.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getKilometraje()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoServicio())));
        tabla.setPlaceholder(new Label("No hay vehículos para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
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
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(vehiculo) + " registrado correctamente.");
            } else {
                vehiculo.setId(enEdicion.getId());
                dao.actualizar(vehiculo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(vehiculo) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Vehiculo seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un vehículo de la tabla para editar.");
            return;
        }
        enEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipo());
        cbTipo.setDisable(true);
        txtMarca.setText(seleccionada.getMarca());
        txtAnioFabricacion.setText(String.valueOf(seleccionada.getAnioFabricacion()));
        txtKilometraje.setText(String.valueOf(seleccionada.getKilometraje()));
        if (seleccionada instanceof Auto auto) {
            txtModelo.setText(auto.getModelo());
            chkGarantiaFabrica.setSelected(auto.isGarantiaFabrica());
            chkGarantiaActiva.setSelected(auto.isGarantiaActiva());
        } else if (seleccionada instanceof Furgon furgon) {
            txtCapacidadCarga.setText(String.valueOf(furgon.getCapacidadCarga()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtMarca.requestFocus();
        mostrarInfo("Editando " + describir(seleccionada)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Vehiculo seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un vehículo de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionada) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todos los registros desde el almacenamiento y los muestra en la tabla. */
    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de VehiculoDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Vehiculo crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String marca = txtMarca.getText();
        int anioFabricacion = leerEntero(txtAnioFabricacion.getText(), "Año: debe ser un número entero.");
        int kilometraje = leerEntero(txtKilometraje.getText(), "Kilometraje: debe ser un número entero.");

        if (Auto.TIPO.equals(tipo)) {
            return new Auto(marca, anioFabricacion, kilometraje, txtModelo.getText(), chkGarantiaFabrica.isSelected(), chkGarantiaActiva.isSelected());
        }
        return new Furgon(marca, anioFabricacion, kilometraje, leerDecimal(txtCapacidadCarga.getText(), "Capacidad: debe ser un número."));
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esTipo1 = Auto.TIPO.equals(cbTipo.getValue());
        boolean esTipo2 = Furgon.TIPO.equals(cbTipo.getValue());
        txtModelo.setDisable(!esTipo1);
        chkGarantiaFabrica.setDisable(!esTipo1);
        chkGarantiaActiva.setDisable(!esTipo1);
        txtCapacidadCarga.setDisable(!esTipo2);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtMarca.clear();
        txtAnioFabricacion.clear();
        txtKilometraje.clear();
        txtModelo.clear();
        chkGarantiaFabrica.setSelected(false);
        chkGarantiaActiva.setSelected(false);
        txtCapacidadCarga.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Vehiculo registro) {
        return registro.getMarca() + " (" + registro.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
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
