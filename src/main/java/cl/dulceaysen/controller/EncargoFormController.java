package cl.dulceaysen.controller;

import cl.dulceaysen.exception.PersistenciaException;
import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.model.Cliente;
import cl.dulceaysen.model.Cobertura;
import cl.dulceaysen.model.Cupcakes;
import cl.dulceaysen.model.Encargo;
import cl.dulceaysen.model.EstadoEncargo;
import cl.dulceaysen.model.GalletasDecoradas;
import cl.dulceaysen.model.Sabor;
import cl.dulceaysen.model.TamanoGalleta;
import cl.dulceaysen.model.Tematica;
import cl.dulceaysen.model.TipoEncargo;
import cl.dulceaysen.model.Torta;
import cl.dulceaysen.repository.ClienteRepository;
import cl.dulceaysen.repository.EncargoRepository;
import cl.dulceaysen.util.Alertas;
import cl.dulceaysen.util.Formato;
import cl.dulceaysen.util.Validaciones;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Formulario modal para crear o editar un encargo. Recibe los repositorios y el encargo
 * a editar (o null para uno nuevo) desde el controlador principal y le informa, mediante
 * {@link #isGuardado()}, si el usuario guardó los cambios.
 */
public class EncargoFormController {

    private EncargoRepository encargoRepository;
    private Encargo encargoEnEdicion;
    private boolean guardado;

    @FXML private Label lblTitulo;
    @FXML private ComboBox<TipoEncargo> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private Button btnSugerir;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<Sabor> cmbSabor;
    @FXML private TextField txtDias;

    @FXML private VBox panelTorta;
    @FXML private TextField txtPorciones;
    @FXML private TextField txtPisos;
    @FXML private TextField txtMensaje;

    @FXML private VBox panelCupcakes;
    @FXML private TextField txtCantidadCupcakes;
    @FXML private ComboBox<Cobertura> cmbCobertura;

    @FXML private VBox panelGalletas;
    @FXML private TextField txtCantidadGalletas;
    @FXML private ComboBox<TamanoGalleta> cmbTamano;
    @FXML private ComboBox<Tematica> cmbTematica;

    @FXML private Label lblPrecio;
    @FXML private Label lblError;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoEncargo.values()));
        cmbSabor.setItems(FXCollections.observableArrayList(Sabor.values()));
        cmbCobertura.setItems(FXCollections.observableArrayList(Cobertura.values()));
        cmbTamano.setItems(FXCollections.observableArrayList(TamanoGalleta.values()));
        cmbTematica.setItems(FXCollections.observableArrayList(Tematica.values()));

        mostrarPanel(null);
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> alCambiarTipo(nuevo));

        // El precio estimado se recalcula con cada cambio de datos.
        txtDias.textProperty().addListener((obs, a, n) -> actualizarPrecio());
        txtPorciones.textProperty().addListener((obs, a, n) -> actualizarPrecio());
        txtPisos.textProperty().addListener((obs, a, n) -> actualizarPrecio());
        txtMensaje.textProperty().addListener((obs, a, n) -> actualizarPrecio());
        txtCantidadCupcakes.textProperty().addListener((obs, a, n) -> actualizarPrecio());
        cmbCobertura.valueProperty().addListener((obs, a, n) -> actualizarPrecio());
        txtCantidadGalletas.textProperty().addListener((obs, a, n) -> actualizarPrecio());
        cmbTamano.valueProperty().addListener((obs, a, n) -> actualizarPrecio());
        cmbTematica.valueProperty().addListener((obs, a, n) -> actualizarPrecio());
        cmbCliente.valueProperty().addListener((obs, a, n) -> actualizarPrecio());
        cmbSabor.valueProperty().addListener((obs, a, n) -> actualizarPrecio());
        txtCodigo.textProperty().addListener((obs, a, n) -> actualizarPrecio());
    }

    /**
     * Recibe los datos del controlador principal.
     *
     * @param aEditar encargo a modificar, o null para crear uno nuevo
     */
    public void inicializar(EncargoRepository encargoRepository, ClienteRepository clienteRepository,
                            Encargo aEditar) {
        this.encargoRepository = encargoRepository;
        this.encargoEnEdicion = aEditar;
        cmbCliente.setItems(FXCollections.observableArrayList(clienteRepository.listar()));

        if (aEditar == null) {
            lblTitulo.setText("Nuevo encargo");
        } else {
            lblTitulo.setText("Editar encargo " + aEditar.getCodigo());
            cargarEncargo(aEditar);
        }
        actualizarPrecio();
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void cargarEncargo(Encargo e) {
        cmbTipo.setValue(e.getTipo());
        cmbTipo.setDisable(true);          // el tipo no cambia una vez registrado
        txtCodigo.setText(e.getCodigo());
        txtCodigo.setDisable(true);        // el código no se puede editar (regla C5)
        btnSugerir.setDisable(true);
        cmbCliente.setValue(e.getCliente());
        cmbSabor.setValue(e.getSabor());
        txtDias.setText(String.valueOf(e.getDiasAnticipacion()));

        if (e instanceof Torta) {
            Torta torta = (Torta) e;
            txtPorciones.setText(String.valueOf(torta.getPorciones()));
            txtPisos.setText(String.valueOf(torta.getPisos()));
            txtMensaje.setText(torta.getMensaje());
        } else if (e instanceof Cupcakes) {
            Cupcakes cupcakes = (Cupcakes) e;
            txtCantidadCupcakes.setText(String.valueOf(cupcakes.getCantidad()));
            cmbCobertura.setValue(cupcakes.getCobertura());
        } else if (e instanceof GalletasDecoradas) {
            GalletasDecoradas galletas = (GalletasDecoradas) e;
            txtCantidadGalletas.setText(String.valueOf(galletas.getCantidad()));
            cmbTamano.setValue(galletas.getTamano());
            cmbTematica.setValue(galletas.getTematica());
        }
    }

    private void alCambiarTipo(TipoEncargo tipo) {
        mostrarPanel(tipo);
        if (encargoEnEdicion == null && tipo != null) {
            String texto = txtCodigo.getText() == null ? "" : txtCodigo.getText();
            // Si el código está vacío o solo tiene un prefijo de otro tipo, se deja el prefijo correcto.
            if (texto.isEmpty() || texto.matches("^[A-Z]{3}-$")) {
                txtCodigo.setText(tipo.getPrefijo() + "-");
            }
        }
        actualizarPrecio();
    }

    private void mostrarPanel(TipoEncargo tipo) {
        mostrar(panelTorta, tipo == TipoEncargo.TORTA);
        mostrar(panelCupcakes, tipo == TipoEncargo.CUPCAKES);
        mostrar(panelGalletas, tipo == TipoEncargo.GALLETAS);
    }

    private void mostrar(VBox panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }

    // ------------------------------------------------------------------ acciones

    @FXML
    private void onSugerirCodigo() {
        if (cmbTipo.getValue() == null) {
            mostrarError("Primero selecciona el tipo de encargo.");
            return;
        }
        try {
            txtCodigo.setText(encargoRepository.siguienteCodigo(cmbTipo.getValue()));
            ocultarError();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            Encargo encargo = construirEncargo();
            if (encargoEnEdicion == null) {
                encargoRepository.agregar(encargo);
            } else {
                encargoRepository.actualizar(encargo);
            }
            guardado = true;
            cerrar();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    // ------------------------------------------------------------------ apoyo

    /** Lee y valida los campos del formulario y construye el subtipo de Encargo correspondiente. */
    private Encargo construirEncargo() throws ValidacionException {
        TipoEncargo tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Selecciona el tipo de encargo.");
        }
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
        Validaciones.validarCodigo(codigo, tipo);
        Cliente cliente = cmbCliente.getValue();
        if (cliente == null) {
            throw new ValidacionException("Selecciona el cliente del encargo.");
        }
        Sabor sabor = cmbSabor.getValue();
        if (sabor == null) {
            throw new ValidacionException("Selecciona el sabor.");
        }
        int dias = Validaciones.parsearEntero(txtDias.getText(), "Días de anticipación");
        EstadoEncargo estado = encargoEnEdicion == null ? EstadoEncargo.SOLICITADO : encargoEnEdicion.getEstado();

        switch (tipo) {
            case TORTA:
                return new Torta(codigo, sabor, dias, estado, cliente,
                        Validaciones.parsearEntero(txtPorciones.getText(), "Porciones"),
                        Validaciones.parsearEntero(txtPisos.getText(), "Pisos"),
                        txtMensaje.getText());
            case CUPCAKES:
                return new Cupcakes(codigo, sabor, dias, estado, cliente,
                        Validaciones.parsearEntero(txtCantidadCupcakes.getText(), "Cantidad de unidades"),
                        cmbCobertura.getValue());
            default:
                return new GalletasDecoradas(codigo, sabor, dias, estado, cliente,
                        Validaciones.parsearEntero(txtCantidadGalletas.getText(), "Cantidad de galletas"),
                        cmbTamano.getValue(), cmbTematica.getValue());
        }
    }

    /** Muestra el precio estimado si los datos ya son válidos; si no, deja un guion. */
    private void actualizarPrecio() {
        try {
            lblPrecio.setText(Formato.pesos(construirEncargo().calcularPrecio()));
            ocultarError();
        } catch (ValidacionException e) {
            lblPrecio.setText("—");
        }
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void ocultarError() {
        lblError.setVisible(false);
        lblError.setManaged(false);
    }

    private void cerrar() {
        ((Stage) lblTitulo.getScene().getWindow()).close();
    }
}
