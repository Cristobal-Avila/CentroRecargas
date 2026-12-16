
package com.example.centrorecargas.controller;

import com.example.centrorecargas.clases.Bidon;
import com.example.centrorecargas.clases.Empleado;
import com.example.centrorecargas.repository.BidonRepository;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.io.IOException;

public class BidonesController {

    @FXML private ComboBox<Integer> cmbCapacidad;

    @FXML private TableView<Bidon> tablaBidones;
    @FXML private TableColumn<Bidon, String> colId;
    @FXML private TableColumn<Bidon, Integer> colCapacidad;
    @FXML private TableColumn<Bidon, Integer> colRecargas;

    @FXML private Label lblTotal;
    @FXML private Label lblDiezLitros;
    @FXML private Label lblVeinteLitros;
    @FXML private Label lblMensaje;

    private final BidonRepository bidonRepository =
            new BidonRepository();

    private final ObservableList<Bidon> listaBidones =
            FXCollections.observableArrayList();

    private Empleado empleadoActual;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarComboBox();
        cargarBidones();

        tablaBidones.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        mostrarSeleccionado(seleccionado);
                    }
                });
    }

    public void setEmpleado(Empleado empleado) {
        this.empleadoActual = empleado;
    }

    private void configurarTabla() {

        colId.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        String.format(
                                "BID-%04d",
                                cellData.getValue().getIdBidon()
                        )
                )
        );

        colCapacidad.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(
                        cellData.getValue().getCapacidadLitros()
                ).asObject()
        );

        colRecargas.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(
                        cellData.getValue().getRecargasDisponibles()
                ).asObject()
        );
    }

    private void configurarComboBox() {
        cmbCapacidad.setItems(
                FXCollections.observableArrayList(10, 20)
        );
        cmbCapacidad.setPromptText("Seleccionar capacidad");
    }

    private void cargarBidones() {
        listaBidones.setAll(bidonRepository.listar());
        tablaBidones.setItems(listaBidones);
        actualizarContadores();
    }

    private void actualizarContadores() {

        int total = listaBidones.size();

        long diezLitros = listaBidones.stream()
                .filter(b -> b.getCapacidadLitros() == 10)
                .count();

        long veinteLitros = listaBidones.stream()
                .filter(b -> b.getCapacidadLitros() == 20)
                .count();

        lblTotal.setText("Total de bidones: " + total);
        lblDiezLitros.setText("Bidones de 10 L: " + diezLitros);
        lblVeinteLitros.setText("Bidones de 20 L: " + veinteLitros);
    }

    private void mostrarSeleccionado(Bidon bidon) {

        lblMensaje.setText(
                String.format(
                        "Seleccionado: BID-%04d | %d litros | %d recargas disponibles",
                        bidon.getIdBidon(),
                        bidon.getCapacidadLitros(),
                        bidon.getRecargasDisponibles()
                )
        );
    }

    @FXML
    private void registrarBidon() {

        Integer capacidad = cmbCapacidad.getValue();

        if (capacidad == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Dato faltante",
                    "Selecciona la capacidad del bidón."
            );
            return;
        }

        Bidon nuevoBidon = new Bidon(0, capacidad);

        boolean registrado = bidonRepository.insertar(nuevoBidon);

        if (registrado) {
            cargarBidones();
            cmbCapacidad.setValue(null);
            lblMensaje.setText("Bidón registrado correctamente.");

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Registro exitoso",
                    "El bidón fue registrado correctamente."
            );

        } else {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo registrar el bidón. Revisa la conexión con la base de datos."
            );
        }
    }

    @FXML
    private void actualizarTabla() {
        cargarBidones();
        lblMensaje.setText("Inventario actualizado.");
    }

    @FXML
    private void limpiar() {
        cmbCapacidad.setValue(null);
        tablaBidones.getSelectionModel().clearSelection();
        lblMensaje.setText("");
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

            Stage stage = (Stage) tablaBidones.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Centro de Recargas - Inicio");

        } catch (IOException e) {
            e.printStackTrace();

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo volver al menú principal."
            );
        }
    }

    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje
    ) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
