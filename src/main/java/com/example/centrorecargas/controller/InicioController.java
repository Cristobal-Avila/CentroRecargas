
package com.example.centrorecargas.controller;

import com.example.centrorecargas.clases.Empleado;
import com.example.centrorecargas.clases.Permiso;
import com.example.centrorecargas.dao.RolDAO;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class InicioController {

    @FXML private VBox vistaPublica;
    @FXML private VBox vistaAdmin;

    @FXML private Button btnLogin;
    @FXML private Button btnCerrarSesion;

    @FXML private Label lblBienvenida;
    @FXML private Label lblRol;

    @FXML private GridPane gridModulos;

    @FXML private Button btnClientes;
    @FXML private Button btnBidones;
    @FXML private Button btnCompras;
    @FXML private Button btnRecargas;
    @FXML private Button btnHistorial;
    @FXML private Button btnEmpleados;
    @FXML private Button btnRoles;
    @FXML private Button btnAsignarBidones;

    private final RolDAO rolDAO = new RolDAO();

    private Empleado empleadoActual;

    @FXML
    public void initialize() {
        mostrarVistaPublica();
        System.out.println("Inicio cargado correctamente.");
    }

    // LOGIN

    @FXML
    private void abrirLogin() {
        cambiarPantalla(
                "/com/example/centrorecargas/login-view.fxml",
                "Centro de Recargas - Login"
        );
    }

    // MÓDULOS PÚBLICOS

    @FXML
    private void abrirCompra() {
        cambiarPantalla(
                "/com/example/centrorecargas/compra-view.fxml",
                "Centro de Recargas - Compra de bidones"
        );
    }

    @FXML
    private void abrirRecarga() {
        cambiarPantalla(
                "/com/example/centrorecargas/recarga-view.fxml",
                "Centro de Recargas - Recarga de bidones"
        );
    }

    // SESIÓN

    public void mostrarSesion(Empleado empleado) {

        if (empleado == null) {
            empleadoActual = null;
            mostrarVistaPublica();
            return;
        }

        empleadoActual = empleado;

        lblBienvenida.setText(
                "Bienvenido, " + empleado.getNombre()
        );

        String nombreRol = empleado.getRol() != null
                ? empleado.getRol().getNombreRol()
                : "Sin rol";

        lblRol.setText("Rol: " + nombreRol);

        vistaPublica.setVisible(false);
        vistaPublica.setManaged(false);

        vistaAdmin.setVisible(true);
        vistaAdmin.setManaged(true);

        cargarPermisosEmpleado();

        System.out.println(
                "Sesión iniciada: " + empleado.getUsuario()
        );
    }

    private void cargarPermisosEmpleado() {

        List<Button> botones = Arrays.asList(
                btnClientes,
                btnBidones,
                btnCompras,
                btnRecargas,
                btnHistorial,
                btnEmpleados,
                btnRoles,
                btnAsignarBidones
        );

        for (Button boton : botones) {
            boton.setVisible(false);
            boton.setManaged(false);
        }

        if (empleadoActual == null
                || empleadoActual.getRol() == null) {
            reorganizarBotones();
            return;
        }

        int idRol = empleadoActual.getRol().getIdRol();

        List<Permiso> permisos = rolDAO.listarPermisos(idRol);

        if (permisos == null || permisos.isEmpty()) {
            System.out.println(
                    "El rol no tiene permisos asignados."
            );
            reorganizarBotones();
            return;
        }

        for (Permiso permiso : permisos) {

            if (permiso == null
                    || permiso.getNombrePermiso() == null) {
                continue;
            }

            String nombre = normalizar(
                    permiso.getNombrePermiso()
            );

            if (coincide(nombre, "cliente", "clientes")) {
                mostrarBoton(btnClientes);
            }

            if (coincide(nombre, "bidon", "bidones")
                    && !coincide(nombre, "asignar", "asignacion", "registro")) {
                mostrarBoton(btnBidones);
            }

            if (coincide(nombre, "compra", "compras")) {
                mostrarBoton(btnCompras);
            }

            if (coincide(nombre, "recarga", "recargas")) {
                mostrarBoton(btnRecargas);
            }

            if (coincide(nombre, "historial")) {
                mostrarBoton(btnHistorial);
            }

            if (coincide(nombre, "empleado", "empleados")) {
                mostrarBoton(btnEmpleados);
            }

            if (coincide(nombre, "rol", "roles")) {
                mostrarBoton(btnRoles);
            }

            if (coincide(
                    nombre,
                    "asignar",
                    "asignacion",
                    "registro de bidones",
                    "registro bidones"
            )) {
                mostrarBoton(btnAsignarBidones);
            }
        }

        reorganizarBotones();
    }

    private String normalizar(String texto) {

        String normalizado = Normalizer.normalize(
                texto.toLowerCase().trim(),
                Normalizer.Form.NFD
        );

        return normalizado.replaceAll("\\p{M}", "");
    }

    private boolean coincide(String texto, String... palabras) {

        for (String palabra : palabras) {
            if (texto.contains(palabra)) {
                return true;
            }
        }

        return false;
    }

    private void mostrarBoton(Button boton) {
        boton.setVisible(true);
        boton.setManaged(true);
    }

    // REORGANIZAR BOTONES SIN HUECOS

    private void reorganizarBotones() {

        List<Button> visibles = new ArrayList<>();

        for (javafx.scene.Node nodo : gridModulos.getChildren()) {

            if (nodo instanceof Button) {

                Button boton = (Button) nodo;

                if (boton.isVisible() && boton.isManaged()) {
                    visibles.add(boton);
                }
            }
        }

        gridModulos.getChildren().clear();

        int columnas = 3;

        for (int i = 0; i < visibles.size(); i++) {

            Button boton = visibles.get(i);

            int columna = i % columnas;
            int fila = i / columnas;

            GridPane.setColumnIndex(boton, columna);
            GridPane.setRowIndex(boton, fila);

            gridModulos.add(boton, columna, fila);
        }
    }

    // CERRAR SESIÓN

    @FXML
    private void cerrarSesion() {

        empleadoActual = null;
        mostrarVistaPublica();

        System.out.println("Sesión cerrada.");
    }

    private void mostrarVistaPublica() {

        vistaPublica.setVisible(true);
        vistaPublica.setManaged(true);

        vistaAdmin.setVisible(false);
        vistaAdmin.setManaged(false);
    }

    // CLIENTES

    @FXML
    private void abrirClientes() {

        if (!sesionActiva()) return;

        abrirModulo(
                "/com/example/centrorecargas/clientes-view.fxml",
                "Centro de Recargas - Clientes"
        );
    }

    // BIDONES

    @FXML
    private void abrirBidones() {

        if (!sesionActiva()) return;

        abrirModulo(
                "/com/example/centrorecargas/bidones-view.fxml",
                "Centro de Recargas - Bidones"
        );
    }

    // ASIGNACIÓN DE BIDONES

    @FXML
    private void abrirRegistroBidones() {

        if (!sesionActiva()) return;

        abrirModulo(
                "/com/example/centrorecargas/registro-bidones-view.fxml",
                "Centro de Recargas - Asignación de bidones"
        );
    }

    // COMPRAS

    @FXML
    private void abrirCompras() {

        if (!sesionActiva()) return;

        abrirModulo(
                "/com/example/centrorecargas/compra-view.fxml",
                "Centro de Recargas - Compras"
        );
    }

    // RECARGAS

    @FXML
    private void abrirRecargas() {

        if (!sesionActiva()) return;

        abrirModulo(
                "/com/example/centrorecargas/recarga-view.fxml",
                "Centro de Recargas - Recargas"
        );
    }

    // HISTORIAL

    @FXML
    private void abrirHistorial() {

        if (!sesionActiva()) return;

        abrirModulo(
                "/com/example/centrorecargas/historial-view.fxml",
                "Centro de Recargas - Historial de movimientos"
        );
    }

    // EMPLEADOS

    @FXML
    private void abrirEmpleados() {

        if (!sesionActiva()) return;

        abrirModulo(
                "/com/example/centrorecargas/empleados-view.fxml",
                "Centro de Recargas - Empleados"
        );
    }

    // ROLES

    @FXML
    private void abrirRoles() {

        if (!sesionActiva()) return;

        abrirModulo(
                "/com/example/centrorecargas/roles-view.fxml",
                "Centro de Recargas - Roles"
        );
    }

    // CARGAR MÓDULOS

    private void abrirModulo(String ruta, String titulo) {

        try {

            URL recurso = getClass().getResource(ruta);

            if (recurso == null) {
                throw new IOException(
                        "No se encontró el archivo FXML:\n" + ruta
                );
            }

            FXMLLoader loader = new FXMLLoader(recurso);
            Parent root = loader.load();

            Object controller = loader.getController();

            if (controller instanceof CompraController c) {
                c.setEmpleadoActual(empleadoActual);
            }

            if (controller instanceof RecargaController c) {
                c.setEmpleadoActual(empleadoActual);
            }

            if (controller instanceof EmpleadoController c) {
                c.setEmpleadoActual(empleadoActual);
            }

            if (controller instanceof RolController c) {
                c.setEmpleadoActual(empleadoActual);
            }

            if (controller instanceof ClienteController c) {
                c.setEmpleado(empleadoActual);
            }

            if (controller instanceof BidonesController c) {
                c.setEmpleado(empleadoActual);
            }

            if (controller instanceof RegistroBidonController c) {
                c.setEmpleado(empleadoActual);
            }

            // NUEVO: INYECTAR EMPLEADO EN HISTORIAL

            if (controller instanceof HistorialController c) {
                c.setEmpleadoActual(empleadoActual);
            }

            Stage stage = obtenerVentanaActual();

            if (stage == null) {
                throw new IOException(
                        "No se pudo obtener la ventana actual."
                );
            }

            stage.setScene(new Scene(root));
            stage.setTitle(titulo);
            stage.centerOnScreen();

            System.out.println(
                    "Módulo abierto correctamente: " + titulo
            );

        } catch (Exception e) {

            e.printStackTrace();

            mostrarError(
                    "Error al cargar el módulo",
                    e.getClass().getSimpleName()
                            + ":\n" + e.getMessage()
            );
        }
    }

    // VOLVER AL MENÚ PRINCIPAL

    public void volverAlInicio() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/centrorecargas/inicio-view.fxml"
                    )
            );

            Parent root = loader.load();

            InicioController controller = loader.getController();
            controller.mostrarSesion(empleadoActual);

            Stage stage = obtenerVentanaActual();

            if (stage == null) {
                throw new IOException(
                        "No se pudo obtener la ventana actual."
                );
            }

            stage.setScene(new Scene(root));
            stage.setTitle("Centro de Recargas");
            stage.centerOnScreen();

        } catch (Exception e) {

            e.printStackTrace();

            mostrarError(
                    "No se pudo volver al inicio",
                    e.getClass().getSimpleName()
                            + ":\n" + e.getMessage()
            );
        }
    }

    // VALIDAR SESIÓN

    private boolean sesionActiva() {

        if (empleadoActual == null) {

            mostrarError(
                    "Sesión no válida",
                    "Debes iniciar sesión para acceder a este módulo."
            );

            return false;
        }

        return true;
    }

    // CAMBIAR PANTALLA

    private void cambiarPantalla(String ruta, String titulo) {

        try {

            URL recurso = getClass().getResource(ruta);

            if (recurso == null) {
                throw new IOException(
                        "No se encontró el archivo FXML:\n" + ruta
                );
            }

            FXMLLoader loader = new FXMLLoader(recurso);
            Parent root = loader.load();

            Object controller = loader.getController();

            if (controller instanceof CompraController c) {
                c.setEmpleadoActual(empleadoActual);
            }

            if (controller instanceof RecargaController c) {
                c.setEmpleadoActual(empleadoActual);
            }

            Stage stage = obtenerVentanaActual();

            if (stage == null) {
                throw new IOException(
                        "No se pudo obtener la ventana actual."
                );
            }

            stage.setScene(new Scene(root));
            stage.setTitle(titulo);
            stage.centerOnScreen();

        } catch (Exception e) {

            e.printStackTrace();

            mostrarError(
                    "No se pudo cargar la pantalla",
                    e.getClass().getSimpleName()
                            + ":\n" + e.getMessage()
            );
        }
    }

    // OBTENER VENTANA ACTUAL

    private Stage obtenerVentanaActual() {

        if (vistaAdmin != null && vistaAdmin.getScene() != null) {
            return (Stage) vistaAdmin.getScene().getWindow();
        }

        if (vistaPublica != null && vistaPublica.getScene() != null) {
            return (Stage) vistaPublica.getScene().getWindow();
        }

        return null;
    }

    // MENSAJES

    private void mostrarError(String titulo, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Centro de Recargas");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}
