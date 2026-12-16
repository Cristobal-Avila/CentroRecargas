
package com.example.centrorecargas.controller;

import com.example.centrorecargas.clases.*;
import com.example.centrorecargas.repository.ClienteRepository;
import com.example.centrorecargas.repository.RegistroBidonRepository;
import com.example.centrorecargas.repository.RecargaRepository;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class RecargaController {

    @FXML private TextField txtRut;
    @FXML private Label lblCliente;
    @FXML private Label lblMensaje;
    @FXML private Label lblPrecio;
    @FXML private Label lblRecargas;
    @FXML private ComboBox<Bidon> cmbBidones;

    private Cliente clienteActual;
    private Empleado empleadoActual;

    private final ClienteRepository clienteRepository =
            new ClienteRepository();

    private final RegistroBidonRepository registroRepository =
            new RegistroBidonRepository();

    private final RecargaRepository recargaRepository =
            new RecargaRepository();

    public void setEmpleadoActual(Empleado empleado) {
        this.empleadoActual = empleado;
    }

    @FXML
    public void initialize() {

        cmbBidones.setConverter(new StringConverter<>() {

            @Override
            public String toString(Bidon bidon) {

                if (bidon == null) {
                    return "";
                }

                return "Bidón #" + bidon.getIdBidon()
                        + " - " + bidon.getCapacidadLitros() + " litros"
                        + " - " + bidon.getRecargasDisponibles()
                        + " recargas disponibles";
            }

            @Override
            public Bidon fromString(String texto) {
                return null;
            }
        });

        cmbBidones.setOnAction(event -> actualizarInformacionBidon());
    }

    @FXML
    private void buscarCliente() {

        String rut = txtRut.getText().trim();

        if (rut.isEmpty()) {
            mostrarMensaje("Ingresa el RUT del cliente.");
            return;
        }

        clienteActual = clienteRepository.buscarPorRut(rut);

        if (clienteActual == null) {

            lblCliente.setText("Cliente no encontrado.");
            cmbBidones.getItems().clear();

            lblPrecio.setText("$0");
            lblRecargas.setText("-");

            mostrarMensaje(
                    "No existe un cliente registrado con ese RUT."
            );

            return;
        }

        lblCliente.setText(
                "Cliente: " + clienteActual.getNombreCliente()
        );

        cargarBidonesCliente();
    }

    private void cargarBidonesCliente() {

        cmbBidones.getItems().clear();

        List<RegistroBidon> registros = registroRepository.listar();

        List<Bidon> bidonesDisponibles = registros.stream()
                .filter(RegistroBidon::estaActivo)
                .filter(registro ->
                        registro.getCliente().getIdCliente()
                                == clienteActual.getIdCliente()
                )
                .map(RegistroBidon::getBidon)
                .filter(bidon -> bidon.getRecargasDisponibles() > 0)
                .collect(Collectors.toList());

        cmbBidones.setItems(
                FXCollections.observableArrayList(bidonesDisponibles)
        );

        if (bidonesDisponibles.isEmpty()) {

            lblRecargas.setText("-");
            lblPrecio.setText("$0");

            mostrarMensaje(
                    "Este cliente no tiene bidones con recargas disponibles."
            );

        } else {

            cmbBidones.getSelectionModel().selectFirst();

            mostrarMensaje(
                    "Selecciona el bidón que deseas recargar."
            );
        }

        actualizarInformacionBidon();
    }

    private void actualizarInformacionBidon() {

        Bidon bidon = cmbBidones.getValue();

        if (bidon == null) {

            lblPrecio.setText("$0");
            lblRecargas.setText("-");

            return;
        }

        lblRecargas.setText(
                bidon.getRecargasDisponibles() + " disponibles"
        );

        if (bidon.getCapacidadLitros() == 10) {

            lblPrecio.setText("$4.950");

        } else if (bidon.getCapacidadLitros() == 20) {

            lblPrecio.setText("$9.880");

        } else {

            lblPrecio.setText("No disponible");
        }
    }

    @FXML
    private void confirmarRecarga() {

        if (clienteActual == null) {
            mostrarMensaje("Primero debes buscar el RUT del cliente.");
            return;
        }

        Bidon bidon = cmbBidones.getValue();

        if (bidon == null) {
            mostrarMensaje("Selecciona un bidón.");
            return;
        }

        if (bidon.getRecargasDisponibles() <= 0) {
            mostrarMensaje("Este bidón no tiene recargas disponibles.");
            cargarBidonesCliente();
            return;
        }

        RecargaBidon recarga = new RecargaBidon(
                0,
                LocalDate.now(),
                clienteActual,
                "Completado",
                empleadoActual,
                bidon
        );

        boolean resultado = recargaRepository.insertar(recarga);

        if (resultado) {

            mostrarMensaje(
                    "¡Recarga realizada correctamente!"
            );

            // Actualizar la información después de descontar una carga.
            cargarBidonesCliente();

        } else {

            mostrarMensaje(
                    "No fue posible realizar la recarga. "
                            + "Verifica que el bidón siga asignado al cliente "
                            + "y tenga recargas disponibles."
            );

            cargarBidonesCliente();
        }
    }

    @FXML
    private void limpiarCampos() {

        txtRut.clear();

        clienteActual = null;

        lblCliente.setText("Cliente: -");
        lblPrecio.setText("$0");
        lblRecargas.setText("-");

        cmbBidones.getItems().clear();
        cmbBidones.getSelectionModel().clearSelection();

        mostrarMensaje("");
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

            // Restaurar la sesión si existe.
            controller.mostrarSesion(empleadoActual);

            Stage stage = (Stage) txtRut.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Centro de Recargas");
            stage.show();

        } catch (IOException e) {

            mostrarMensaje(
                    "Error al volver al inicio: " + e.getMessage()
            );
        }
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}
