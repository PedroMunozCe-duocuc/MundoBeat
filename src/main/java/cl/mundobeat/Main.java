package cl.mundobeat;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        AppData.cargarDatosDemo();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/mundobeat/view/productos-view.fxml"));
        Scene scene = new Scene(loader.load(), 1050, 680);
        stage.setTitle("MundoBeat | Gestión de productos");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
