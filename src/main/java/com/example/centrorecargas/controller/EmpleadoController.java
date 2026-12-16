
package com.example.centrorecargas.controller;

import com.example.centrorecargas.clases.Empleado;
import com.example.centrorecargas.clases.Rol;
import com.example.centrorecargas.repository.EmpleadoRepository;
import com.example.centrorecargas.repository.RolRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.util.List;

public class EmpleadoController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtContrasena;

    @FXML private ComboBox<Rol> cmbRol;

    @FXML private TableView<Empleado> tablaEmpleados;

    @FXML private TableColumn<Empleado, Integer> colId;
    @FXML private TableColumn<Empleado, String> colNombre;
    @FXML private TableColumn<Empleado, String> colUsuario;
    @FXML private TableColumn<Empleado, String> colRol;

    private final EmpleadoRepository empleadoRepository = new EmpleadoRepository();
    private final RolRepository rolRepository = new RolRepository();

    private ObservableList<Empleado> listaEmpleados =
            FXCollections.observableArrayList();

    private Empleado seleccionado;
    private Empleado empleadoActual;

    // Recibir la sesión desde InicioController
    public void setEmpleadoActual(Empleado empleado) {
        this.empleadoActual = empleado;
    }

    @FXML
    public void initialize() {

        configurarTabla();
        configurarComboBox();
        cargarRoles();
        cargarEmpleados();

        tablaEmpleados.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, actual) -> {
                    if (actual != null) {
                        seleccionarEmpleado(actual);
                    }
                });
    }

    private void configurarTabla() {

        colId.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(
                        cellData.getValue().getIdEmpleado()
                ).asObject()
        );

        colNombre.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getNombre()
                )
        );

        colUsuario.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getUsuario()
                )
        );

        colRol.setCellValueFactory(cellData -> {
            Rol rol = cellData.getValue().getRol();

            return new javafx.beans.property.SimpleStringProperty(
                    rol != null ? rol.getNombreRol() : "Sin rol"
            );
        });
    }

    private void configurarComboBox() {

        cmbRol.setConverter(new StringConverter<>() {

            @Override
            public String toString(Rol rol) {
                return rol == null ? "" : rol.getNombreRol();
            }

            @Override
            public Rol fromString(String texto) {
                return null;
            }
        });
    }

    private void cargarRoles() {

        List<Rol> roles = rolRepository.listar();

        cmbRol.setItems(
                FXCollections.observableArrayList(roles)
        );
    }

    private void cargarEmpleados() {

        listaEmpleados.setAll(empleadoRepository.listar());

        tablaEmpleados.setItems(listaEmpleados);
    }

    private void seleccionarEmpleado(Empleado empleado) {

        seleccionado = empleado;

        txtNombre.setText(empleado.getNombre());
        txtUsuario.setText(empleado.getUsuario());

        // Por seguridad, no mostramos la contraseña guardada.
        txtContrasena.clear();

        cmbRol.getSelectionModel().select(
                buscarRolPorId(empleado.getRol().getIdRol())
        );
    }

    private Rol buscarRolPorId(int idRol) {

        for (Rol rol : cmbRol.getItems()) {
            if (rol.getIdRol() == idRol) {
                return rol;
            }
        }

        return null;
    }

    // ==========================================
    // REGISTRAR EMPLEADO
    // ==========================================

    @FXML
    private void registrarEmpleado() {

        String nombre = txtNombre.getText().trim();
        String usuario = txtUsuario.getText().trim();
        String contrasena = txtContrasena.getText();
        Rol rol = cmbRol.getValue();

        if (nombre.isEmpty() ||
                usuario.isEmpty() ||
                contrasena.isEmpty() ||
                rol == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Campos incompletos",
                    "Completa todos los campos para registrar el empleado."
            );
            return;
        }

        Empleado empleado = new Empleado(
                0,
                nombre,
                usuario,
                contrasena,
                rol
        );

        empleadoRepository.insertar(empleado);

        cargarEmpleados();
        limpiarCampos();

        mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Registro exitoso",
                "El empleado fue registrado correctamente."
        );
    }

    // ==========================================
    // ACTUALIZAR EMPLEADO
    // ==========================================

    @FXML
    private void actualizarEmpleado() {

        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Sin selección",
                    "Selecciona un empleado de la tabla."
            );
            return;
        }

        String nombre = txtNombre.getText().trim();
        String usuario = txtUsuario.getText().trim();
        String contrasena = txtContrasena.getText();
        Rol rol = cmbRol.getValue();

        if (nombre.isEmpty() || usuario.isEmpty() || rol == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Campos incompletos",
                    "Completa el nombre, usuario y rol."
            );
            return;
        }

        // Si no se escribe una contraseña nueva, se conserva la anterior.
        if (contrasena.isEmpty()) {
            contrasena = seleccionado.getContrasena();
        }

        Empleado empleado = new Empleado(
                seleccionado.getIdEmpleado(),
                nombre,
                usuario,
                contrasena,
                rol
        );

        empleadoRepository.actualizar(empleado);

        cargarEmpleados();
        limpiarCampos();

        mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Actualización exitosa",
                "El empleado fue actualizado correctamente."
        );
    }

    // ==========================================
    // ELIMINAR EMPLEADO
    // ==========================================

    @FXML
    private void eliminarEmpleado() {

        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Sin selección",
                    "Selecciona un empleado de la tabla."
            );
            return;
        }

        if (empleadoActual != null &&
                seleccionado.getIdEmpleado() == empleadoActual.getIdEmpleado()) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Operación no permitida",
                    "No puedes eliminar al empleado que tiene la sesión activa."
            );
            return;
        }

        empleadoRepository.eliminar(seleccionado.getIdEmpleado());

        cargarEmpleados();
        limpiarCampos();

        mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Eliminación realizada",
                "Se solicitó eliminar el empleado."
        );
    }

    // ==========================================
    // LIMPIAR FORMULARIO
    // ==========================================

    @FXML
    private void limpiarCampos() {

        txtNombre.clear();
        txtUsuario.clear();
        txtContrasena.clear();

        cmbRol.getSelectionModel().clearSelection();

        tablaEmpleados.getSelectionModel().clearSelection();

        seleccionado = null;
    }

    @FXML
    private void limpiar() {

        txtNombre.clear();
        txtUsuario.clear();
        txtContrasena.clear();

        tablaEmpleados.getSelectionModel().clearSelection();

        if (cmbRol != null) {
            cmbRol.getSelectionModel().clearSelection();
        }
    }

    // ==========================================
    // VOLVER AL INICIO
    // ==========================================

    @FXML
    private void volverInicio() {

        if (empleadoActual == null) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Sesión no encontrada",
                    "No se pudo recuperar la sesión del empleado."
            );
            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/centrorecargas/inicio-view.fxml"
                    )
            );

            Parent root = loader.load();

            InicioController controller = loader.getController();

            controller.mostrarSesion(empleadoActual);

            Stage stage = (Stage) tablaEmpleados.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Centro de Recargas");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo volver al inicio."
            );
        }
    }

    // ==========================================
    // ALERTAS
    // ==========================================

    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje
    ) {

        Alert alerta = new Alert(tipo);
        alerta.setTitle("Centro de Recargas");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
