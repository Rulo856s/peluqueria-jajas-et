package cl.duoc.jajas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la ventana principal definida en principal.fxml.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/principal.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Peluquería JAJAS — Gestión de citas");
        stage.setScene(scene);
        stage.show();
    }
}
