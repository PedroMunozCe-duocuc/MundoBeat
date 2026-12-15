package cl.mundobeat;

import javafx.application.Application;

/**
 * Punto de entrada para ejecutar el programa desde IntelliJ.
 *
 * Esta clase NO extiende Application a proposito: cuando JavaFX se carga desde
 * el classpath (como ocurre en las configuraciones "Application" del IDE), la
 * JVM aborta con "Error: JavaFX runtime components are missing..." si la clase
 * main hereda de Application. Desde aqui se delega el arranque a Main.
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }
}
