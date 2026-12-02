// Integrantes: Benjamin Espinoza, Benjamin Paredes, Camilo Bustamante, Francisco Velasquez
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
        // parte con la ventana principal que tiene el menu, no directo con PasajeView
        stage.setScene(new Scene(new VentanaPrincipal(controlador, stage), 1000, 700));
        stage.setTitle("AeroChinquihue");
        stage.show();
    }

    public static void main(String[] args){
        launch(args);
    }
}