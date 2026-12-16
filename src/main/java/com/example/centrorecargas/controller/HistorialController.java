
package com.example.centrorecargas.controller;

import com.example.centrorecargas.clases.Empleado;
import com.example.centrorecargas.clases.HistorialItem;
import com.example.centrorecargas.repository.HistorialRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

public class HistorialController {

    @FXML private TableView<HistorialItem> tablaHistorial;

    @FXML private TableColumn<HistorialItem, Integer> colId;
    @FXML private TableColumn<HistorialItem, Object> colFecha;
    @FXML private TableColumn<HistorialItem, String> colTipo;
    @FXML private TableColumn<HistorialItem, String> colCliente;
    @FXML private TableColumn<HistorialItem, String> colRut;
    @FXML private TableColumn<HistorialItem, Integer> colBidon;
    @FXML private TableColumn<HistorialItem, Integer> colCapacidad;
    @FXML private TableColumn<HistorialItem, Double> colPrecio;
    @FXML private TableColumn<HistorialItem, String> colEmpleado;

    @FXML private Label lblMensaje;
    @FXML private TextField txtBuscar;

    private final HistorialRepository historialRepository =
            new HistorialRepository();

    private ObservableList<HistorialItem> listaHistorial;
    private FilteredList<HistorialItem> historialFiltrado;

    private Empleado empleadoActual;

    public void setEmpleadoActual(Empleado empleado) {
        this.empleadoActual = empleado;
    }

    @FXML
    public void initialize() {

        colId.setCellValueFactory(new PropertyValueFactory<>("idServicio"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rutCliente"));
        colBidon.setCellValueFactory(new PropertyValueFactory<>("idBidon"));
        colCapacidad.setCellValueFactory(new PropertyValueFactory<>("capacidadLitros"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioFinal"));
        colEmpleado.setCellValueFactory(new PropertyValueFactory<>("nombreEmpleado"));

        cargarHistorial();

        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> {
            aplicarFiltro(nuevo);
        });
    }

    @FXML
    private void cargarHistorial() {

        listaHistorial = FXCollections.observableArrayList(
                historialRepository.listar()
        );

        historialFiltrado = new FilteredList<>(listaHistorial, p -> true);

        tablaHistorial.setItems(historialFiltrado);

        aplicarFiltro(txtBuscar.getText());

        actualizarMensaje();
    }

    private void aplicarFiltro(String texto) {

        if (historialFiltrado == null) {
            return;
        }

        String busqueda = texto == null
                ? ""
                : texto.toLowerCase(Locale.ROOT).trim();

        historialFiltrado.setPredicate(item -> {

            if (busqueda.isEmpty()) {
                return true;
            }

            String datos = (
                    item.getIdServicio() + " " +
                            item.getFecha() + " " +
                            item.getTipo() + " " +
                            item.getNombreCliente() + " " +
                            item.getRutCliente() + " " +
                            item.getIdBidon() + " " +
                            item.getCapacidadLitros() + " " +
                            item.getPrecioFinal() + " " +
                            item.getNombreEmpleado()
            ).toLowerCase(Locale.ROOT);

            return datos.contains(busqueda);
        });

        actualizarMensaje();
    }

    private void actualizarMensaje() {

        if (historialFiltrado == null || listaHistorial == null) {
            return;
        }

        lblMensaje.setText(
                "Mostrando " + historialFiltrado.size() +
                        " de " + listaHistorial.size() + " movimientos"
        );
    }

    @FXML
    private void volverInicio() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/centrorecargas/inicio-view.fxml"
                    )
            );

            Parent root = loader.load();

            InicioController controller = loader.getController();
            controller.mostrarSesion(empleadoActual);

            Stage stage = (Stage)
                    tablaHistorial.getScene().getWindow();

            stage.setScene(new Scene(root));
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
