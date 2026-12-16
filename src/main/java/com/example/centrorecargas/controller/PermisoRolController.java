
package com.example.centrorecargas.controller;

import com.example.centrorecargas.clases.Empleado;
import com.example.centrorecargas.clases.Permiso;
import com.example.centrorecargas.clases.Rol;
import com.example.centrorecargas.dao.PermisoDAO;
import com.example.centrorecargas.dao.RolDAO;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PermisoRolController {

    @FXML private Label lblNombreRol;
    @FXML private Label lblMensaje;
    @FXML private VBox contenedorPermisos;

    private final RolDAO rolDAO = new RolDAO();
    private final PermisoDAO permisoDAO = new PermisoDAO();

    private Rol rolSeleccionado;
    private Empleado empleadoActual;

    private final List<CheckBox> casillas = new ArrayList<>();

    // Permisos disponibles: conservamos el mismo orden
    private List<Permiso> permisosDisponibles = new ArrayList<>();

    // ==========================================
    // RECIBIR SESION
    // ==========================================

    public void setEmpleadoActual(Empleado empleado) {
        this.empleadoActual = empleado;
    }

    // ==========================================
    // CARGAR ROL
    // ==========================================

    public void cargarRol(Rol rol) {

        this.rolSeleccionado = rol;

        lblNombreRol.setText(rol.getNombreRol());

        cargarPermisos();
    }

    // ==========================================
    // CARGAR PERMISOS
    // ==========================================

    private void cargarPermisos() {

        contenedorPermisos.getChildren().clear();

        casillas.clear();

        permisosDisponibles = permisoDAO.listar();

        List<Permiso> asignados =
                rolDAO.listarPermisos(rolSeleccionado.getIdRol());

        for (Permiso permiso : permisosDisponibles) {

            CheckBox checkBox = new CheckBox(
                    permiso.getNombrePermiso()
            );

            checkBox.setStyle(
                    "-fx-font-size: 15px; -fx-text-fill: #26384A;"
            );

            boolean asignado = asignados.stream().anyMatch(p ->
                    p.getIdPermiso() == permiso.getIdPermiso()
            );

            checkBox.setSelected(asignado);

            casillas.add(checkBox);

            contenedorPermisos.getChildren().add(checkBox);
        }

        if (permisosDisponibles.isEmpty()) {
            lblMensaje.setText("No existen permisos registrados.");
        } else {
            lblMensaje.setText("");
        }
    }

    // ==========================================
    // GUARDAR PERMISOS
    // ==========================================

    @FXML
    private void guardarPermisos() {

        if (rolSeleccionado == null) {
            mostrarAlerta(
                    "Error",
                    "No hay ningún rol seleccionado."
            );
            return;
        }

        List<Permiso> seleccionados = new ArrayList<>();

        for (int i = 0; i < casillas.size(); i++) {

            if (casillas.get(i).isSelected()) {
                seleccionados.add(permisosDisponibles.get(i));
            }
        }

        boolean guardado = rolDAO.actualizarPermisos(
                rolSeleccionado.getIdRol(),
                seleccionados
        );

        if (guardado) {

            lblMensaje.setText(
                    "Permisos guardados correctamente."
            );

        } else {

            lblMensaje.setText(
                    "No se pudieron guardar los permisos."
            );
        }
    }

    // ==========================================
    // VOLVER A ROLES
    // ==========================================

    @FXML
    private void volverRoles() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/centrorecargas/roles-view.fxml"
                    )
            );

            Parent root = loader.load();

            RolController controller = loader.getController();

            // Recuperar la sesión administrativa
            controller.setEmpleadoActual(empleadoActual);

            Stage stage = (Stage) contenedorPermisos
                    .getScene()
                    .getWindow();

            stage.setScene(new Scene(root));

            stage.setTitle("Administración de roles");

            stage.centerOnScreen();

        } catch (IOException e) {

            e.printStackTrace();

            mostrarAlerta(
                    "Error",
                    "No se pudo volver a la administración de roles."
            );
        }
    }

    // ==========================================
    // ALERTAS
    // ==========================================

    private void mostrarAlerta(String titulo, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Centro de Recargas");

        alerta.setHeaderText(titulo);

        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}
