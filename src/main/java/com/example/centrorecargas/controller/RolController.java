
package com.example.centrorecargas.controller;

import com.example.centrorecargas.clases.Empleado;
import com.example.centrorecargas.clases.Permiso;
import com.example.centrorecargas.clases.Rol;
import com.example.centrorecargas.repository.RolRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class RolController {

    @FXML private TextField txtNombreRol;
    @FXML private Label lblMensaje;

    @FXML private TableView<Rol> tablaRoles;

    @FXML private TableColumn<Rol, String> colId;
    @FXML private TableColumn<Rol, String> colNombre;
    @FXML private TableColumn<Rol, String> colPermisos;

    private final RolRepository rolRepository =
            new RolRepository();

    private final ObservableList<Rol> listaRoles =
            FXCollections.observableArrayList();

    private Rol seleccionado;
    private Empleado empleadoActual;

    public void setEmpleadoActual(Empleado empleado) {
        this.empleadoActual = empleado;
    }

    @FXML
    public void initialize() {
        configurarTabla();
        cargarRoles();

        tablaRoles.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, actual) -> {
                    if (actual != null) {
                        seleccionarRol(actual);
                    }
                });
    }

    private void configurarTabla() {

        colId.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        String.format(
                                "ROL-%04d",
                                cellData.getValue().getIdRol()
                        )
                )
        );

        colNombre.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getNombreRol()
                )
        );

        colPermisos.setCellValueFactory(cellData -> {

            List<Permiso> permisos =
                    rolRepository.listarPermisos(
                            cellData.getValue().getIdRol()
                    );

            String nombres = permisos.stream()
                    .map(Permiso::getNombrePermiso)
                    .collect(Collectors.joining(", "));

            return new SimpleStringProperty(nombres);
        });
    }

    private void cargarRoles() {
        listaRoles.setAll(rolRepository.listar());
        tablaRoles.setItems(listaRoles);
    }

    private void seleccionarRol(Rol rol) {
        seleccionado = rol;
        txtNombreRol.setText(rol.getNombreRol());
    }

    @FXML
    private void crearRol() {

        String nombre = txtNombreRol.getText().trim();

        if (nombre.isEmpty()) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Campo obligatorio",
                    "Debes ingresar el nombre del rol."
            );
            return;
        }

        Rol rol = new Rol(0, nombre);

        rolRepository.insertar(rol);

        cargarRoles();
        limpiar();

        mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Registro exitoso",
                "El rol fue registrado correctamente."
        );
    }

    @FXML
    private void actualizarRol() {

        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Sin selección",
                    "Selecciona un rol de la tabla."
            );
            return;
        }

        String nombre = txtNombreRol.getText().trim();

        if (nombre.isEmpty()) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Campo obligatorio",
                    "Debes ingresar el nombre del rol."
            );
            return;
        }

        seleccionado.setNombreRol(nombre);

        rolRepository.actualizar(seleccionado);

        cargarRoles();
        limpiar();

        mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Actualización exitosa",
                "El rol fue actualizado correctamente."
        );
    }


    @FXML
    private void eliminarRol() {

        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Sin selección",
                    "Selecciona un rol de la tabla."
            );
            return;
        }

        if (empleadoActual != null &&
                empleadoActual.getRol() != null &&
                seleccionado.getIdRol() ==
                        empleadoActual.getRol().getIdRol()) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Operación no permitida",
                    "No puedes eliminar el rol de tu sesión actual."
            );
            return;
        }

        boolean eliminado = rolRepository.eliminar(
                seleccionado.getIdRol()
        );

        if (eliminado) {
            cargarRoles();
            limpiar();

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Eliminación exitosa",
                    "El rol fue eliminado correctamente."
            );
        } else {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "No se pudo eliminar",
                    "La base de datos rechazó la eliminación del rol. Revisa si hay empleados o permisos asociados."
            );
        }
    }


    @FXML
    private void abrirPermisos() {

        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Sin selección",
                    "Selecciona un rol para administrar sus permisos."
            );
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/centrorecargas/permisos-rol-view.fxml"
                    )
            );

            Parent root = loader.load();

            PermisoRolController controller = loader.getController();

            controller.setEmpleadoActual(empleadoActual);
            controller.cargarRol(seleccionado);

            Stage stage = (Stage) tablaRoles.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle(
                    "Centro de Recargas - Permisos de "
                            + seleccionado.getNombreRol()
            );

            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo abrir la administración de permisos."
            );
        }
    }

    @FXML
    private void limpiar() {

        txtNombreRol.clear();
        tablaRoles.getSelectionModel().clearSelection();
        seleccionado = null;
    }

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

            Stage stage = (Stage) tablaRoles.getScene().getWindow();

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
