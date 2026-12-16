
package com.example.centrorecargas.controller;

import com.example.centrorecargas.clases.Bidon;
import com.example.centrorecargas.clases.Cliente;
import com.example.centrorecargas.clases.Empleado;
import com.example.centrorecargas.clases.RegistroBidon;

import com.example.centrorecargas.repository.BidonRepository;
import com.example.centrorecargas.repository.ClienteRepository;
import com.example.centrorecargas.repository.RegistroBidonRepository;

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
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RegistroBidonController {

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<Bidon> cmbBidon;

    @FXML private TableView<RegistroBidon> tablaRegistros;

    @FXML private TableColumn<RegistroBidon, String> colId;
    @FXML private TableColumn<RegistroBidon, String> colBidon;
    @FXML private TableColumn<RegistroBidon, String> colCapacidad;
    @FXML private TableColumn<RegistroBidon, String> colCliente;
    @FXML private TableColumn<RegistroBidon, String> colEntrega;
    @FXML private TableColumn<RegistroBidon, String> colDevolucion;
    @FXML private TableColumn<RegistroBidon, String> colEstado;

    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;

    private final RegistroBidonRepository registroRepository =
            new RegistroBidonRepository();

    private final BidonRepository bidonRepository =
            new BidonRepository();

    private final ClienteRepository clienteRepository =
            new ClienteRepository();

    private final ObservableList<RegistroBidon> listaRegistros =
            FXCollections.observableArrayList();

    private Empleado empleadoActual;

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        configurarTabla();
        configurarCombos();
        cargarDatos();
    }

    public void setEmpleado(Empleado empleado) {
        this.empleadoActual = empleado;
    }

    private void configurarTabla() {

        colId.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        String.format(
                                "REG-%04d",
                                cellData.getValue().getIdRegistro()
                        )
                )
        );

        colBidon.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        String.format(
                                "BID-%04d",
                                cellData.getValue().getBidon().getIdBidon()
                        )
                )
        );

        colCapacidad.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getBidon().getCapacidadLitros()
                                + " L"
                )
        );

        colCliente.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getCliente().getNombreCliente()
                )
        );

        colEntrega.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        formatearFecha(
                                cellData.getValue().getFechaEntrega()
                        )
                )
        );

        colDevolucion.setCellValueFactory(cellData -> {
            LocalDate fecha =
                    cellData.getValue().getFechaDevolucion();

            return new SimpleStringProperty(
                    fecha == null ? "—" : formatearFecha(fecha)
            );
        });

        colEstado.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().estaActivo()
                                ? "Asignado"
                                : "Devuelto"
                )
        );

        tablaRegistros.setItems(listaRegistros);
    }

    private void configurarCombos() {

        cmbCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente cliente) {
                if (cliente == null) return "";

                return String.format(
                        "CLI-%04d - %s",
                        cliente.getIdCliente(),
                        cliente.getNombreCliente()
                );
            }

            @Override
            public Cliente fromString(String texto) {
                return null;
            }
        });

        cmbBidon.setConverter(new StringConverter<>() {
            @Override
            public String toString(Bidon bidon) {
                if (bidon == null) return "";

                return String.format(
                        "BID-%04d - %d litros",
                        bidon.getIdBidon(),
                        bidon.getCapacidadLitros()
                );
            }

            @Override
            public Bidon fromString(String texto) {
                return null;
            }
        });
    }

    private void cargarDatos() {

        listaRegistros.setAll(registroRepository.listar());

        cargarClientes();
        cargarBidonesDisponibles();

        long activos = listaRegistros.stream()
                .filter(RegistroBidon::estaActivo)
                .count();

        lblTotal.setText(
                "Asignaciones activas: " + activos
        );

        tablaRegistros.refresh();
    }

    private void cargarClientes() {

        cmbCliente.setItems(
                FXCollections.observableArrayList(
                        clienteRepository.listar()
                )
        );
    }

    private void cargarBidonesDisponibles() {

        List<Bidon> bidones = bidonRepository.listar();

        List<Bidon> disponibles = bidones.stream()
                .filter(bidon -> listaRegistros.stream().noneMatch(
                        registro ->
                                registro.estaActivo()
                                        && registro.getBidon().getIdBidon()
                                        == bidon.getIdBidon()
                ))
                .toList();

        cmbBidon.setItems(
                FXCollections.observableArrayList(disponibles)
        );
    }

    @FXML
    private void asignarBidon() {

        Cliente cliente = cmbCliente.getValue();
        Bidon bidon = cmbBidon.getValue();

        if (cliente == null || bidon == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Datos incompletos",
                    "Selecciona un cliente y un bidón disponible."
            );
            return;
        }

        if (registroRepository.buscarRegistroActivo(
                bidon.getIdBidon()) != null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Bidón ocupado",
                    "Este bidón ya está asignado a otro cliente."
            );

            cargarDatos();
            return;
        }

        long cantidadBidones = listaRegistros.stream()
                .filter(registro ->
                        registro.estaActivo()
                                && registro.getCliente().getIdCliente()
                                == cliente.getIdCliente()
                )
                .count();

        if (cantidadBidones >= 3) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Límite alcanzado",
                    "El cliente ya tiene 3 bidones asignados."
            );
            return;
        }

        RegistroBidon nuevoRegistro = new RegistroBidon(
                0,
                bidon,
                cliente,
                LocalDate.now(),
                null
        );

        if (registroRepository.insertar(nuevoRegistro)) {

            cargarDatos();

            cmbCliente.setValue(null);
            cmbBidon.setValue(null);

            lblMensaje.setText(
                    "Bidón asignado correctamente."
            );

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Asignación exitosa",
                    "El bidón fue asignado al cliente correctamente."
            );

        } else {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo registrar la asignación."
            );
        }
    }

    @FXML
    private void devolverBidon() {

        RegistroBidon seleccionado =
                tablaRegistros.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Sin selección",
                    "Selecciona una asignación de la tabla."
            );
            return;
        }

        if (!seleccionado.estaActivo()) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Asignación finalizada",
                    "Este bidón ya fue devuelto anteriormente."
            );
            return;
        }

        boolean devuelto = registroRepository.registrarDevolucion(
                seleccionado.getIdRegistro(),
                LocalDate.now()
        );

        if (!devuelto) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo registrar la devolución."
            );
            return;
        }

        Bidon bidon = bidonRepository.buscarPorId(
                seleccionado.getBidon().getIdBidon()
        );

        if (bidon != null) {
            bidon.reiniciarRecargas();
            bidonRepository.actualizar(bidon);
        }

        cargarDatos();

        lblMensaje.setText(
                "Devolución registrada correctamente."
        );

        mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Devolución exitosa",
                "El bidón fue devuelto y liberado correctamente."
        );
    }

    @FXML
    private void actualizarTabla() {
        cargarDatos();
        lblMensaje.setText("Registros actualizados.");
    }

    @FXML
    private void limpiar() {
        cmbCliente.setValue(null);
        cmbBidon.setValue(null);
        tablaRegistros.getSelectionModel().clearSelection();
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

            Stage stage = (Stage)
                    tablaRegistros.getScene().getWindow();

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

    private String formatearFecha(LocalDate fecha) {
        return fecha == null
                ? "—"
                : fecha.format(FORMATO_FECHA);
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
