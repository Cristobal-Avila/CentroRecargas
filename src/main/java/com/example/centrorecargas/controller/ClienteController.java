
package com.example.centrorecargas.controller;

import com.example.centrorecargas.clases.Cliente;
import com.example.centrorecargas.clases.Empleado;
import com.example.centrorecargas.repository.ClienteRepository;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class ClienteController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroBidones;

    @FXML private TableView<Cliente> tablaClientes;

    @FXML private TableColumn<Cliente, String> colId;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;
    @FXML private TableColumn<Cliente, Integer> colBidones;

    @FXML private Label lblTotal;

    private final ClienteRepository clienteRepository =
            new ClienteRepository();

    private final ObservableList<Cliente> listaClientes =
            FXCollections.observableArrayList();

    private FilteredList<Cliente> clientesFiltrados;

    private Empleado empleadoActual;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarFiltros();
        cargarClientes();
    }

    public void setEmpleado(Empleado empleado) {
        this.empleadoActual = empleado;
    }

    private void configurarTabla() {

        colId.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        String.format(
                                "CLI-%04d",
                                cellData.getValue().getIdCliente()
                        )
                )
        );

        colNombre.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getNombreCliente()
                )
        );

        colRut.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        textoSeguro(cellData.getValue().getRutCliente())
                )
        );

        colTelefono.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        textoSeguro(cellData.getValue().getTelefono())
                )
        );

        colCorreo.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        textoSeguro(cellData.getValue().getCorreo())
                )
        );

        colBidones.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(
                        cellData.getValue().getCantidadBidones()
                ).asObject()
        );
    }

    private String textoSeguro(String texto) {
        return texto == null || texto.isBlank() ? "-" : texto;
    }

    private void configurarFiltros() {

        cmbFiltroBidones.setItems(
                FXCollections.observableArrayList(
                        "Todos",
                        "Con bidones",
                        "Sin bidones"
                )
        );

        cmbFiltroBidones.setValue("Todos");

        clientesFiltrados = new FilteredList<>(
                listaClientes,
                cliente -> true
        );

        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) -> aplicarFiltros()
        );

        cmbFiltroBidones.valueProperty().addListener(
                (observable, anterior, nuevo) -> aplicarFiltros()
        );

        SortedList<Cliente> clientesOrdenados =
                new SortedList<>(clientesFiltrados);

        clientesOrdenados.comparatorProperty().bind(
                tablaClientes.comparatorProperty()
        );

        tablaClientes.setItems(clientesOrdenados);
    }

    private void cargarClientes() {
        listaClientes.setAll(clienteRepository.listar());
        aplicarFiltros();
    }

    private void aplicarFiltros() {

        if (clientesFiltrados == null) {
            return;
        }

        String busqueda = txtBuscar.getText() == null
                ? ""
                : txtBuscar.getText().trim().toLowerCase();

        String filtro = cmbFiltroBidones.getValue();

        clientesFiltrados.setPredicate(cliente -> {

            String id = String.format(
                    "CLI-%04d",
                    cliente.getIdCliente()
            ).toLowerCase();

            String idNumerico = String.valueOf(
                    cliente.getIdCliente()
            );

            String nombre = textoSeguro(
                    cliente.getNombreCliente()
            ).toLowerCase();

            String rut = textoSeguro(
                    cliente.getRutCliente()
            ).toLowerCase();

            String telefono = textoSeguro(
                    cliente.getTelefono()
            ).toLowerCase();

            boolean coincideBusqueda =
                    busqueda.isEmpty()
                            || nombre.contains(busqueda)
                            || rut.contains(busqueda)
                            || telefono.contains(busqueda)
                            || id.contains(busqueda)
                            || idNumerico.equals(busqueda);

            boolean coincideFiltro = true;

            if ("Con bidones".equals(filtro)) {
                coincideFiltro =
                        cliente.getCantidadBidones() > 0;

            } else if ("Sin bidones".equals(filtro)) {
                coincideFiltro =
                        cliente.getCantidadBidones() == 0;
            }

            return coincideBusqueda && coincideFiltro;
        });

        actualizarContador();
    }

    private void actualizarContador() {

        if (lblTotal != null && clientesFiltrados != null) {
            lblTotal.setText(
                    "Clientes encontrados: "
                            + clientesFiltrados.size()
            );
        }
    }

    @FXML
    private void actualizarTabla() {
        cargarClientes();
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
                    tablaClientes.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Centro de Recargas - Inicio");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
