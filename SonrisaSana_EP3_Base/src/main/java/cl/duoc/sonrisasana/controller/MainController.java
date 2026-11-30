package cl.duoc.sonrisasana.controller;

import cl.duoc.sonrisasana.dao.TratamientoDAO;
import cl.duoc.sonrisasana.dao.PersistenciaException;
import cl.duoc.sonrisasana.model.Tratamiento;
import cl.duoc.sonrisasana.model.Ortodoncia;
import cl.duoc.sonrisasana.model.Implante;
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
 * Accede a los datos únicamente a través de la interfaz TratamientoDAO.
 */
public class MainController {

    // =====================================================================
    // EP3: asigna aquí tu implementación de TratamientoDAO
    //      (por ejemplo: = new MiImplementacionDAO();).
    //      No es necesario modificar ninguna otra parte de esta clase.
    // =====================================================================
    private final TratamientoDAO dao = null;

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtSesiones;
    @FXML private TextField txtDuracion;
    @FXML private TextField txtBrackets;
    @FXML private CheckBox chkPlanPrevio;
    @FXML private CheckBox chkFinanciamiento;
    @FXML private CheckBox chkCoronaPorcelana;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Tratamiento> tabla;
    @FXML private TableColumn<Tratamiento, Integer> colId;
    @FXML private TableColumn<Tratamiento, String> colTipo;
    @FXML private TableColumn<Tratamiento, String> colDescripcion;
    @FXML private TableColumn<Tratamiento, Integer> colSesiones;
    @FXML private TableColumn<Tratamiento, Integer> colDuracion;
    @FXML private TableColumn<Tratamiento, String> colCosto;

    @FXML private Label lblMensaje;

    /** Registro que se está editando; null cuando el formulario registra uno nuevo. */
    private Tratamiento enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Ortodoncia.TIPO, Implante.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colSesiones.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getSesiones()));
        colDuracion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDuracion()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoTratamiento())));
        tabla.setPlaceholder(new Label("No hay tratamientos para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Tratamiento tratamiento;
        try {
            tratamiento = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(tratamiento);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(tratamiento) + " registrado correctamente.");
            } else {
                tratamiento.setId(enEdicion.getId());
                dao.actualizar(tratamiento);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(tratamiento) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Tratamiento seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un tratamiento de la tabla para editar.");
            return;
        }
        enEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipo());
        cbTipo.setDisable(true);
        txtDescripcion.setText(seleccionada.getDescripcion());
        txtSesiones.setText(String.valueOf(seleccionada.getSesiones()));
        txtDuracion.setText(String.valueOf(seleccionada.getDuracion()));
        if (seleccionada instanceof Ortodoncia ortodoncia) {
            txtBrackets.setText(ortodoncia.getBrackets());
            chkPlanPrevio.setSelected(ortodoncia.isPlanPrevio());
            chkFinanciamiento.setSelected(ortodoncia.isFinanciamiento());
        } else if (seleccionada instanceof Implante implante) {
            chkCoronaPorcelana.setSelected(implante.isCoronaPorcelana());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtDescripcion.requestFocus();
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
        Tratamiento seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un tratamiento de la tabla para eliminar.");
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
            mostrarError("Aún no hay una implementación de TratamientoDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Tratamiento crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String descripcion = txtDescripcion.getText();
        int sesiones = leerEntero(txtSesiones.getText(), "Sesiones: debe ser un número entero.");
        int duracion = leerEntero(txtDuracion.getText(), "Duración: debe ser un número entero.");

        if (Ortodoncia.TIPO.equals(tipo)) {
            return new Ortodoncia(descripcion, sesiones, duracion, txtBrackets.getText(), chkPlanPrevio.isSelected(), chkFinanciamiento.isSelected());
        }
        return new Implante(descripcion, sesiones, duracion, chkCoronaPorcelana.isSelected());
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
        boolean esTipo1 = Ortodoncia.TIPO.equals(cbTipo.getValue());
        boolean esTipo2 = Implante.TIPO.equals(cbTipo.getValue());
        txtBrackets.setDisable(!esTipo1);
        chkPlanPrevio.setDisable(!esTipo1);
        chkFinanciamiento.setDisable(!esTipo1);
        chkCoronaPorcelana.setDisable(!esTipo2);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtDescripcion.clear();
        txtSesiones.clear();
        txtDuracion.clear();
        txtBrackets.clear();
        chkPlanPrevio.setSelected(false);
        chkFinanciamiento.setSelected(false);
        chkCoronaPorcelana.setSelected(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Tratamiento registro) {
        return registro.getDescripcion() + " (" + registro.getTipo() + ")";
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
