
package com.example.centrorecargas.controller;

import com.example.centrorecargas.clases.Bidon;
import com.example.centrorecargas.clases.Cliente;
import com.example.centrorecargas.clases.Empleado;
import com.example.centrorecargas.repository.CompraRepository;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CompraController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtRut;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    @FXML private ComboBox<Integer> cmbCapacidad;
    @FXML private ComboBox<Integer> cmbCantidad;

    @FXML private Label lblPrecio;
    @FXML private Label lblDisponibles;
    @FXML private Label lblCupo;
    @FXML private Label lblMensaje;

    private final CompraRepository compraRepository =
            new CompraRepository();

    private Empleado empleadoActual;
    private Cliente clienteSeleccionado;

    // Evita que el listener del RUT se active al cargar datos.
    private boolean cargandoDatosCliente = false;

    public void setEmpleadoActual(Empleado empleado) {
        this.empleadoActual = empleado;
    }

    @FXML
    public void initialize() {

        cmbCapacidad.setItems(
                FXCollections.observableArrayList(10, 20)
        );

        cmbCapacidad.valueProperty().addListener(
                (obs, anterior, nuevo) -> actualizarInformacion()
        );

        cmbCantidad.valueProperty().addListener(
                (obs, anterior, nuevo) -> actualizarPrecio()
        );

        txtRut.textProperty().addListener(
                (obs, anterior, nuevo) -> {

                    if (cargandoDatosCliente) {
                        return;
                    }

                    clienteSeleccionado = null;
                    habilitarDatosCliente(true);

                    lblCupo.setText(
                            "Busca al cliente ingresando su RUT."
                    );
                }
        );

        cmbCapacidad.setValue(10);

        habilitarDatosCliente(true);
        actualizarInformacion();
    }

    // BUSCAR CLIENTE POR RUT

    @FXML
    private void buscarClientePorRut() {

        String rut = txtRut.getText().trim();

        if (rut.isEmpty()) {
            mostrarMensaje("Ingresa un RUT para buscar.", true);
            return;
        }

        Cliente cliente = compraRepository.buscarClientePorRut(rut);

        if (cliente == null) {

            clienteSeleccionado = null;

            habilitarDatosCliente(true);

            txtNombre.clear();
            txtTelefono.clear();
            txtCorreo.clear();

            lblCupo.setText(
                    "Cliente no encontrado. Completa sus datos para registrarlo."
            );

            mostrarMensaje(
                    "No existe un cliente registrado con ese RUT.",
                    true
            );

            return;
        }

        cargandoDatosCliente = true;

        txtNombre.setText(cliente.getNombreCliente());
        txtRut.setText(cliente.getRutCliente());
        txtTelefono.setText(cliente.getTelefono());
        txtCorreo.setText(
                cliente.getCorreo() != null
                        ? cliente.getCorreo()
                        : ""
        );

        cargandoDatosCliente = false;

        clienteSeleccionado = cliente;

        habilitarDatosCliente(false);

        int activos = compraRepository.contarBidonesActivos(
                cliente.getIdCliente()
        );

        if (activos < 0) {
            mostrarMensaje(
                    "No se pudo consultar el cupo del cliente.",
                    true
            );
            return;
        }

        lblCupo.setText(
                "Cliente encontrado. Bidones activos: "
                        + activos + " / 3. Puede comprar: "
                        + Math.max(0, 3 - activos)
        );

        mostrarMensaje(
                "Cliente encontrado. Sus datos fueron cargados correctamente.",
                false
        );
    }

    private void habilitarDatosCliente(boolean habilitar) {

        txtNombre.setEditable(habilitar);
        txtTelefono.setEditable(habilitar);
        txtCorreo.setEditable(habilitar);
    }

    // INFORMACIÓN DE BIDONES

    private void actualizarInformacion() {

        Integer capacidad = cmbCapacidad.getValue();

        if (capacidad == null) {
            return;
        }

        int disponibles = contarBidonesDisponibles(capacidad);

        lblDisponibles.setText(
                "Bidones disponibles de " + capacidad
                        + " L: " + disponibles
        );

        int maximoSeleccionable = Math.min(disponibles, 3);

        List<Integer> cantidades = new ArrayList<>();

        for (int i = 1; i <= maximoSeleccionable; i++) {
            cantidades.add(i);
        }

        cmbCantidad.setItems(
                FXCollections.observableArrayList(cantidades)
        );

        if (cantidades.isEmpty()) {

            cmbCantidad.setValue(null);

            lblMensaje.setText(
                    "No hay bidones disponibles de esta capacidad."
            );

        } else {
            cmbCantidad.setValue(1);
        }

        actualizarPrecio();
    }

    private void actualizarPrecio() {

        Integer capacidad = cmbCapacidad.getValue();
        Integer cantidad = cmbCantidad.getValue();

        if (capacidad == null || cantidad == null) {
            lblPrecio.setText("$0");
            return;
        }

        int precioUnitario = capacidad == 10 ? 5500 : 10400;
        int total = precioUnitario * cantidad;

        lblPrecio.setText(
                "$" + String.format("%,d", total).replace(',', '.')
        );
    }

    private int contarBidonesDisponibles(int capacidad) {

        int cantidad = 0;

        List<Bidon> bidones = compraRepository.listarBidones();

        for (Bidon bidon : bidones) {

            if (bidon.getCapacidadLitros() != capacidad) {
                continue;
            }

            if (compraRepository.buscarRegistroActivo(
                    bidon.getIdBidon()
            ) == null) {
                cantidad++;
            }
        }

        return cantidad;
    }

    private List<Bidon> obtenerBidonesDisponibles(int capacidad) {

        List<Bidon> disponibles = new ArrayList<>();

        for (Bidon bidon : compraRepository.listarBidones()) {

            if (bidon.getCapacidadLitros() != capacidad) {
                continue;
            }

            if (compraRepository.buscarRegistroActivo(
                    bidon.getIdBidon()
            ) == null) {
                disponibles.add(bidon);
            }
        }

        return disponibles;
    }

    // CONFIRMAR COMPRA

    @FXML
    private void confirmarCompra() {

        String nombre = txtNombre.getText().trim();
        String rut = txtRut.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();

        Integer capacidad = cmbCapacidad.getValue();
        Integer cantidad = cmbCantidad.getValue();

        if (rut.isEmpty()) {
            mostrarMensaje("Ingresa el RUT del cliente.", true);
            return;
        }

        if (capacidad == null || cantidad == null) {
            mostrarMensaje(
                    "Selecciona la capacidad y cantidad de bidones.",
                    true
            );
            return;
        }

        // Recuperar el cliente existente si todavía no está seleccionado.
        Cliente cliente = clienteSeleccionado;

        if (cliente == null) {
            cliente = compraRepository.buscarClientePorRut(rut);
        }

        if (cliente != null) {

            clienteSeleccionado = cliente;

        } else {

            // Registrar un cliente nuevo.
            if (nombre.isEmpty() || telefono.isEmpty()) {
                mostrarMensaje(
                        "El cliente no existe. Completa nombre y teléfono para registrarlo.",
                        true
                );
                return;
            }

            if (nombre.length() > 100
                    || rut.length() > 12
                    || telefono.length() > 20
                    || correo.length() > 120) {

                mostrarMensaje(
                        "Uno de los datos supera el largo permitido.",
                        true
                );
                return;
            }

            cliente = compraRepository.obtenerOCrearCliente(
                    nombre,
                    rut,
                    telefono,
                    correo.isEmpty() ? null : correo
            );

            if (cliente == null) {
                mostrarMensaje(
                        "No se pudo registrar o encontrar al cliente.",
                        true
                );
                return;
            }

            clienteSeleccionado = cliente;
        }

        // Consultar cupo real.
        int activos = compraRepository.contarBidonesActivos(
                cliente.getIdCliente()
        );

        if (activos < 0) {
            mostrarMensaje(
                    "No se pudo consultar el cupo del cliente.",
                    true
            );
            return;
        }

        int cupoRestante = 3 - activos;

        lblCupo.setText(
                "Bidones que aún puede comprar: " + cupoRestante
        );

        if (cantidad > cupoRestante) {
            mostrarMensaje(
                    "No puedes comprar esa cantidad. El cliente tiene espacio para "
                            + cupoRestante + " bidón(es) más.",
                    true
            );
            return;
        }

        // Comprobar inventario.
        List<Bidon> disponibles =
                obtenerBidonesDisponibles(capacidad);

        if (disponibles.size() < cantidad) {
            mostrarMensaje(
                    "Solo quedan " + disponibles.size()
                            + " bidón(es) de " + capacidad
                            + " litros disponibles.",
                    true
            );

            actualizarInformacion();
            return;
        }

        // Seleccionar bidones.
        List<Bidon> seleccionados = new ArrayList<>(
                disponibles.subList(0, cantidad)
        );

        // Registrar todas las compras.
        boolean registrado = compraRepository.insertarVarios(
                cliente,
                seleccionados,
                empleadoActual
        );

        if (registrado) {

            int precioUnitario = capacidad == 10 ? 5500 : 10400;
            int total = precioUnitario * cantidad;

            StringBuilder ids = new StringBuilder();

            for (Bidon bidon : seleccionados) {

                if (!ids.isEmpty()) {
                    ids.append(", ");
                }

                ids.append("BID-").append(
                        String.format("%04d", bidon.getIdBidon())
                );
            }

            mostrarMensaje(
                    "¡Compra realizada correctamente!\n"
                            + "Cliente: " + cliente.getNombreCliente() + "\n"
                            + "Cantidad: " + cantidad + "\n"
                            + "Capacidad: " + capacidad + " litros\n"
                            + "Total: $" + String.format(
                            "%,d", total
                    ).replace(',', '.') + "\n"
                            + "Bidones asignados: " + ids,
                    false
            );

            int nuevosActivos = compraRepository.contarBidonesActivos(
                    cliente.getIdCliente()
            );

            lblCupo.setText(
                    "Bidones que aún puede comprar: "
                            + Math.max(0, 3 - nuevosActivos)
            );

            actualizarInformacion();

        } else {

            mostrarMensaje(
                    "No se pudo completar la compra. "
                            + "El inventario o el cupo pudo cambiar. "
                            + "Verifica los datos e intenta nuevamente.",
                    true
            );

            actualizarInformacion();
        }
    }

    // LIMPIAR

    @FXML
    private void limpiarCampos() {

        cargandoDatosCliente = true;

        txtNombre.clear();
        txtRut.clear();
        txtTelefono.clear();
        txtCorreo.clear();

        cargandoDatosCliente = false;

        clienteSeleccionado = null;

        habilitarDatosCliente(true);

        cmbCapacidad.setValue(10);

        lblCupo.setText(
                "Busca al cliente ingresando su RUT."
        );

        lblMensaje.setText("");

        actualizarInformacion();
    }

    // VOLVER AL INICIO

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
                    lblMensaje.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Centro de Recargas");
            stage.centerOnScreen();

        } catch (IOException e) {

            e.printStackTrace();

            mostrarMensaje(
                    "No se pudo regresar al inicio.",
                    true
            );
        }
    }

    // MENSAJES

    private void mostrarMensaje(String mensaje, boolean error) {

        lblMensaje.setText(mensaje);

        if (error) {
            lblMensaje.setStyle("-fx-text-fill: #c62828;");
        } else {
            lblMensaje.setStyle("-fx-text-fill: #2e7d32;");
        }
    }
}
