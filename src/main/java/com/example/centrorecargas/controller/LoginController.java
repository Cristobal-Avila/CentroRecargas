
package com.example.centrorecargas.controller;

import com.example.centrorecargas.clases.Empleado;
import com.example.centrorecargas.dao.EmpleadoDAO;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtContrasena;
    @FXML private Button btnIngresar;
    @FXML private Label lblMensaje;

    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();

    @FXML
    public void initialize() {
        System.out.println("Login cargado correctamente.");
    }

    @FXML
    private void iniciarSesion() {

        String usuario = txtUsuario.getText().trim();
        String contrasena = txtContrasena.getText();

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            lblMensaje.setText("Completa todos los campos.");
            return;
        }

        Empleado empleado = empleadoDAO.buscarPorUsuario(usuario);

        if (empleado == null) {
            lblMensaje.setText("Usuario incorrecto.");
            return;
        }

        if (empleado.getContrasena() == null
                || !empleado.getContrasena().equals(contrasena)) {

            lblMensaje.setText("Contraseña incorrecta.");
            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/centrorecargas/inicio-view.fxml"
                    )
            );

            Scene scene = new Scene(loader.load());

            InicioController controller = loader.getController();

            controller.mostrarSesion(empleado);

            Stage stage = (Stage) btnIngresar.getScene().getWindow();

            stage.setScene(scene);
            stage.setTitle("Centro de Recargas");
            stage.centerOnScreen();

            System.out.println(
                    "Inicio de sesión exitoso: "
                            + usuario
            );

        } catch (IOException e) {

            e.printStackTrace();

            lblMensaje.setText(
                    "Error al abrir el menú principal."
            );
        }
    }

    @FXML
    private void volverInicio() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/centrorecargas/inicio-view.fxml"
                    )
            );

            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) btnIngresar.getScene().getWindow();

            stage.setScene(scene);
            stage.setTitle("Centro de Recargas");
            stage.centerOnScreen();

        } catch (IOException e) {

            e.printStackTrace();

            lblMensaje.setText(
                    "No se pudo regresar al menú principal."
            );
        }
    }
}
