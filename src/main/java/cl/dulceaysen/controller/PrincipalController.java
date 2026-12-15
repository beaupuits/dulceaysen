package cl.dulceaysen.controller;

import cl.dulceaysen.exception.PersistenciaException;
import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.model.Encargo;
import cl.dulceaysen.model.EstadoEncargo;
import cl.dulceaysen.model.Personalizable;
import cl.dulceaysen.model.TipoEncargo;
import cl.dulceaysen.repository.ClienteRepository;
import cl.dulceaysen.repository.EncargoRepository;
import cl.dulceaysen.util.Alertas;
import cl.dulceaysen.util.Formato;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Controlador de la vista principal: tabla de encargos con filtrado dinámico y
 * acciones de crear, editar, eliminar y avanzar de estado. Solo conversa con los
 * repositorios; nunca con los DAO ni con SQL.
 */
public class PrincipalController {

    private static final String TODOS = "Todos";

    private final EncargoRepository encargoRepository;
    private final ClienteRepository clienteRepository;

    private final ObservableList<Encargo> encargos = FXCollections.observableArrayList();
    private FilteredList<Encargo> encargosFiltrados;

    @FXML private TextField txtFiltro;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private TableView<Encargo> tblEncargos;
    @FXML private TableColumn<Encargo, String> colCodigo;
    @FXML private TableColumn<Encargo, String> colTipo;
    @FXML private TableColumn<Encargo, String> colCliente;
    @FXML private TableColumn<Encargo, String> colSabor;
    @FXML private TableColumn<Encargo, String> colDetalle;
    @FXML private TableColumn<Encargo, Integer> colDias;
    @FXML private TableColumn<Encargo, String> colEstado;
    @FXML private TableColumn<Encargo, Integer> colPrecio;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnPersonalizacion;
    @FXML private Label lblResumen;

    public PrincipalController(EncargoRepository encargoRepository, ClienteRepository clienteRepository) {
        this.encargoRepository = encargoRepository;
        this.clienteRepository = clienteRepository;
    }

    /** Configura el estado inicial de la vista: columnas, filtros, selección y datos. */
    @FXML
    private void initialize() {
        configurarColumnas();
        configurarFiltros();
        configurarSeleccion();
        refrescar();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo().getEtiqueta()));
        colCliente.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCliente().getNombre()));
        colSabor.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getSabor().getEtiqueta()));
        colDetalle.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDetalle()));
        colDias.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getDiasAnticipacion()));
        colEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEstado().getEtiqueta()));
        // El precio se obtiene por polimorfismo: cada subtipo aplica su propia regla.
        colPrecio.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().calcularPrecio()));
        colPrecio.setCellFactory(columna -> new TableCell<Encargo, Integer>() {
            @Override
            protected void updateItem(Integer precio, boolean vacio) {
                super.updateItem(precio, vacio);
                setText(vacio || precio == null ? null : Formato.pesos(precio));
                setStyle("-fx-alignment: CENTER-RIGHT;");
            }
        });
    }

    private void configurarFiltros() {
        cmbFiltroTipo.getItems().add(TODOS);
        for (TipoEncargo tipo : TipoEncargo.values()) {
            cmbFiltroTipo.getItems().add(tipo.getEtiqueta());
        }
        cmbFiltroEstado.getItems().add(TODOS);
        for (EstadoEncargo estado : EstadoEncargo.values()) {
            cmbFiltroEstado.getItems().add(estado.getEtiqueta());
        }
        cmbFiltroTipo.getSelectionModel().selectFirst();
        cmbFiltroEstado.getSelectionModel().selectFirst();

        encargosFiltrados = new FilteredList<>(encargos, e -> true);
        SortedList<Encargo> ordenados = new SortedList<>(encargosFiltrados);
        ordenados.comparatorProperty().bind(tblEncargos.comparatorProperty());
        tblEncargos.setItems(ordenados);

        // El filtro se recalcula con cada tecla o cambio de combo, sin botón de confirmación.
        txtFiltro.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cmbFiltroEstado.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
    }

    private void configurarSeleccion() {
        tblEncargos.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> actualizarBotones(actual));
        tblEncargos.setRowFactory(tabla -> {
            javafx.scene.control.TableRow<Encargo> fila = new javafx.scene.control.TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !fila.isEmpty()) {
                    onEditar();
                }
            });
            return fila;
        });
        actualizarBotones(null);
    }

    private void actualizarBotones(Encargo seleccionado) {
        boolean sinSeleccion = seleccionado == null;
        btnEditar.setDisable(sinSeleccion || seleccionado.getEstado().esFinal());
        btnEliminar.setDisable(sinSeleccion);
        btnAvanzar.setDisable(sinSeleccion || seleccionado.getEstado().esFinal());
        btnPersonalizacion.setDisable(sinSeleccion);
    }

    private void aplicarFiltro() {
        String texto = txtFiltro.getText() == null ? "" : txtFiltro.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();
        String estado = cmbFiltroEstado.getValue();

        encargosFiltrados.setPredicate(encargo -> {
            boolean coincideTipo = tipo == null || TODOS.equals(tipo) || tipo.equals(encargo.getTipo().getEtiqueta());
            boolean coincideEstado = estado == null || TODOS.equals(estado)
                    || estado.equals(encargo.getEstado().getEtiqueta());
            if (!coincideTipo || !coincideEstado) {
                return false;
            }
            if (texto.isEmpty()) {
                return true;
            }
            String contenido = (encargo.getCodigo() + " " + encargo.getCliente().getNombre() + " "
                    + encargo.getCliente().getRut() + " " + encargo.getSabor().getEtiqueta() + " "
                    + encargo.getDetalle()).toLowerCase();
            return contenido.contains(texto);
        });
        actualizarResumen();
    }

    /** Vuelve a leer la colección del repositorio y la refleja en la tabla. */
    private void refrescar() {
        Encargo seleccionado = tblEncargos.getSelectionModel().getSelectedItem();
        String codigoSeleccionado = seleccionado == null ? null : seleccionado.getCodigo();
        encargos.setAll(encargoRepository.listar());
        if (codigoSeleccionado != null) {
            for (Encargo encargo : tblEncargos.getItems()) {
                if (encargo.getCodigo().equals(codigoSeleccionado)) {
                    tblEncargos.getSelectionModel().select(encargo);
                    break;
                }
            }
        }
        actualizarBotones(tblEncargos.getSelectionModel().getSelectedItem());
        actualizarResumen();
    }

    private void actualizarResumen() {
        Map<EstadoEncargo, Integer> conteo = encargoRepository.contarPorEstado();
        StringBuilder texto = new StringBuilder();
        texto.append("Mostrando ").append(encargosFiltrados.size()).append(" de ").append(encargos.size())
                .append(" encargos   |   ");
        for (Map.Entry<EstadoEncargo, Integer> entrada : conteo.entrySet()) {
            texto.append(entrada.getKey().getEtiqueta()).append(": ").append(entrada.getValue()).append("   ");
        }
        texto.append("|   Valor total: ").append(Formato.pesos(encargoRepository.calcularTotal()));
        lblResumen.setText(texto.toString());
    }

    // ------------------------------------------------------------------ acciones

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Encargo seleccionado = seleccionado();
        if (seleccionado == null) {
            return;
        }
        if (seleccionado.getEstado().esFinal()) {
            Alertas.advertencia("Encargo entregado", "Un encargo entregado ya no se puede modificar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Encargo seleccionado = seleccionado();
        if (seleccionado == null) {
            return;
        }
        if (!Alertas.confirmar("Eliminar encargo", "¿Eliminar el encargo " + seleccionado.getCodigo()
                + " de " + seleccionado.getCliente().getNombre() + "? Esta acción no se puede deshacer.")) {
            return;
        }
        try {
            encargoRepository.eliminar(seleccionado.getCodigo());
            refrescar();
        } catch (ValidacionException e) {
            Alertas.advertencia("No se pudo eliminar", e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onAvanzar() {
        Encargo seleccionado = seleccionado();
        if (seleccionado == null) {
            return;
        }
        try {
            EstadoEncargo siguiente = seleccionado.getEstado().siguiente();
            if (!Alertas.confirmar("Avanzar estado", "El encargo " + seleccionado.getCodigo() + " pasará de \""
                    + seleccionado.getEstado().getEtiqueta() + "\" a \"" + siguiente.getEtiqueta() + "\".")) {
                return;
            }
            encargoRepository.avanzarEstado(seleccionado.getCodigo());
            refrescar();
            aplicarFiltro();
        } catch (ValidacionException e) {
            Alertas.advertencia("No se pudo avanzar", e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onPersonalizacion() {
        Encargo seleccionado = seleccionado();
        if (seleccionado == null) {
            return;
        }
        if (seleccionado instanceof Personalizable) {
            Alertas.informacion("Personalización de " + seleccionado.getCodigo(),
                    ((Personalizable) seleccionado).getDetallePersonalizacion());
        } else {
            Alertas.informacion("Personalización de " + seleccionado.getCodigo(),
                    "Este tipo de encargo (" + seleccionado.getTipo().getEtiqueta()
                            + ") no lleva personalización individual.");
        }
    }

    @FXML
    private void onHojaDecoracion() {
        List<String> lineas = encargoRepository.hojaDeDecoracion();
        if (lineas.isEmpty()) {
            Alertas.informacion("Hoja de decoración", "No hay encargos pendientes con personalización.");
        } else {
            Alertas.informacion("Hoja de decoración (encargos pendientes)", String.join("\n", lineas));
        }
    }

    @FXML
    private void onClientes() {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/cl/dulceaysen/view/clientes.fxml"));
            Parent raiz = cargador.load();
            ClientesController controlador = cargador.getController();
            controlador.inicializar(clienteRepository, encargoRepository);
            abrirModal(raiz, "Clientes");
            // Los datos de los clientes pudieron cambiar: se recargan los encargos para ver los nombres al día.
            encargoRepository.cargar();
            refrescar();
        } catch (IOException e) {
            Alertas.error("Error de interfaz", "No se pudo abrir la ventana de clientes: " + e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onLimpiarFiltros() {
        txtFiltro.clear();
        cmbFiltroTipo.getSelectionModel().selectFirst();
        cmbFiltroEstado.getSelectionModel().selectFirst();
    }

    // ------------------------------------------------------------------ apoyo

    private Encargo seleccionado() {
        Encargo seleccionado = tblEncargos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.advertencia("Sin selección", "Selecciona un encargo de la tabla.");
        }
        return seleccionado;
    }

    /** Abre el formulario modal pasándole los datos necesarios y refresca si el usuario guardó. */
    private void abrirFormulario(Encargo aEditar) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/cl/dulceaysen/view/encargo-form.fxml"));
            Parent raiz = cargador.load();
            EncargoFormController controlador = cargador.getController();
            controlador.inicializar(encargoRepository, clienteRepository, aEditar);
            abrirModal(raiz, aEditar == null ? "Nuevo encargo" : "Editar encargo " + aEditar.getCodigo());
            if (controlador.isGuardado()) {
                refrescar();
            }
        } catch (IOException e) {
            Alertas.error("Error de interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void abrirModal(Parent raiz, String titulo) {
        Stage ventana = new Stage();
        ventana.initOwner(tblEncargos.getScene().getWindow());
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.setTitle(titulo);
        Scene escena = new Scene(raiz);
        escena.getStylesheets().addAll(tblEncargos.getScene().getStylesheets());
        ventana.setScene(escena);
        ventana.showAndWait();
    }
}
