package cl.dulceaysen.controller;

import cl.dulceaysen.exception.PersistenciaException;
import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.model.Cliente;
import cl.dulceaysen.repository.ClienteRepository;
import cl.dulceaysen.util.Alertas;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/** Formulario modal para crear o editar un cliente. El RUT no se puede modificar al editar. */
public class ClienteFormController {

    private ClienteRepository clienteRepository;
    private Cliente clienteEnEdicion;
    private boolean guardado;

    @FXML private Label lblTitulo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Label lblError;

    public void inicializar(ClienteRepository clienteRepository, Cliente aEditar) {
        this.clienteRepository = clienteRepository;
        this.clienteEnEdicion = aEditar;
        if (aEditar == null) {
            lblTitulo.setText("Nuevo cliente");
        } else {
            lblTitulo.setText("Editar cliente");
            txtRut.setText(aEditar.getRut());
            txtRut.setDisable(true);
            txtNombre.setText(aEditar.getNombre());
            txtTelefono.setText(aEditar.getTelefono());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void onGuardar() {
        try {
            Cliente cliente = new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
            if (clienteEnEdicion == null) {
                clienteRepository.agregar(cliente);
            } else {
                clienteRepository.actualizar(cliente);
            }
            guardado = true;
            cerrar();
        } catch (ValidacionException e) {
            lblError.setText(e.getMessage());
            lblError.setVisible(true);
            lblError.setManaged(true);
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) lblTitulo.getScene().getWindow()).close();
    }
}
