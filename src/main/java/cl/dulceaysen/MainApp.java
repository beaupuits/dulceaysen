package cl.dulceaysen;

import cl.dulceaysen.controller.PrincipalController;
import cl.dulceaysen.dao.ClienteDAO;
import cl.dulceaysen.dao.EncargoDAO;
import cl.dulceaysen.dao.impl.ClienteDAOMySQL;
import cl.dulceaysen.dao.impl.EncargoDAOMySQL;
import cl.dulceaysen.exception.PersistenciaException;
import cl.dulceaysen.repository.ClienteRepository;
import cl.dulceaysen.repository.EncargoRepository;
import cl.dulceaysen.util.Alertas;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Clase de inicio de la aplicación JavaFX. Arma las capas (DAO concreto → Repository)
 * y carga la vista principal inyectando los repositorios en su controlador.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage escenario) throws IOException {
        ClienteDAO clienteDAO = new ClienteDAOMySQL();
        EncargoDAO encargoDAO = new EncargoDAOMySQL();
        ClienteRepository clienteRepository = new ClienteRepository(clienteDAO);
        EncargoRepository encargoRepository = new EncargoRepository(encargoDAO);

        try {
            clienteRepository.cargar();
            encargoRepository.cargar();
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
            return;
        }

        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/cl/dulceaysen/view/principal.fxml"));
        cargador.setControllerFactory(tipo -> new PrincipalController(encargoRepository, clienteRepository));
        Parent raiz = cargador.load();

        Scene escena = new Scene(raiz, 1100, 680);
        escena.getStylesheets().add(getClass().getResource("/cl/dulceaysen/css/estilos.css").toExternalForm());
        escenario.setTitle("Pastelería Dulce Aysén - Gestión de encargos");
        escenario.setScene(escena);
        escenario.setMinWidth(900);
        escenario.setMinHeight(520);
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
