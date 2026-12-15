package cl.dulceaysen;

/**
 * Punto de entrada alternativo que no extiende Application. Permite ejecutar la
 * aplicación desde un JAR o desde el IDE sin configurar el module-path de JavaFX.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        MainApp.main(args);
    }
}
