package cl.dulceaysen.controller;

import cl.dulceaysen.exception.PersistenciaException;
import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.model.Cliente;
import cl.dulceaysen.repository.ClienteRepository;
import cl.dulceaysen.repository.EncargoRepository;
import cl.dulceaysen.util.Alertas;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

/** Ventana secundaria con el CRUD de clientes (tabla con filtro dinámico). */
public class ClientesController {

    private ClienteRepository clienteRepository;
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private FilteredList<Cliente> clientesFiltrados;

    @FXML private TextField txtFiltro;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML
    private void initialize() {
        colRut.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombre()));
        colTelefono.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTelefono()));

        clientesFiltrados = new FilteredList<>(clientes, c -> true);
        tblClientes.setItems(clientesFiltrados);

        txtFiltro.textProperty().addListener((obs, anterior, nuevo) -> {
            String texto = nuevo == null ? "" : nuevo.trim().toLowerCase();
            clientesFiltrados.setPredicate(c -> texto.isEmpty()
                    || c.getRut().toLowerCase().contains(texto)
                    || c.getNombre().toLowerCase().contains(texto)
                    || c.getTelefono().contains(texto));
        });
        tblClientes.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> actualizarBotones(actual != null));
        actualizarBotones(false);
    }

    /** Recibe los repositorios desde el controlador principal. */
    public void inicializar(ClienteRepository clienteRepository, EncargoRepository encargoRepository) {
        this.clienteRepository = clienteRepository;
        refrescar();
    }

    private void actualizarBotones(boolean haySeleccion) {
        btnEditar.setDisable(!haySeleccion);
        btnEliminar.setDisable(!haySeleccion);
    }

    private void refrescar() {
        clientes.setAll(clienteRepository.listar());
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    private void onEliminar() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        if (!Alertas.confirmar("Eliminar cliente", "¿Eliminar al cliente " + seleccionado.getNombre() + "?")) {
            return;
        }
        try {
            clienteRepository.eliminar(seleccionado.getRut());
            refrescar();
        } catch (ValidacionException e) {
            Alertas.advertencia("No se pudo eliminar", e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onCerrar() {
        ((Stage) tblClientes.getScene().getWindow()).close();
    }

    private void abrirFormulario(Cliente aEditar) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/cl/dulceaysen/view/cliente-form.fxml"));
            Parent raiz = cargador.load();
            ClienteFormController controlador = cargador.getController();
            controlador.inicializar(clienteRepository, aEditar);

            Stage ventana = new Stage();
            ventana.initOwner(tblClientes.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle(aEditar == null ? "Nuevo cliente" : "Editar cliente");
            Scene escena = new Scene(raiz);
            escena.getStylesheets().addAll(tblClientes.getScene().getStylesheets());
            ventana.setScene(escena);
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                refrescar();
            }
        } catch (IOException e) {
            Alertas.error("Error de interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }
}
