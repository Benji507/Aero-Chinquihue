package vista;

import controlador.ControladorAerolinea;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage){
        ControladorAerolinea controlador = new ControladorAerolinea();
        controlador.poblarDatos();
        stage.setScene(new Scene(new PasajeView(controlador), 900, 600));
        stage.setTitle("AeroChinquihue");
        stage.show();
    }

    public static void main(String[] args){
        launch(args);
    }
}