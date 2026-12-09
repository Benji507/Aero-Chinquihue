// Integrantes: Benjamin Espinoza, Benjamin Paredes, Camilo Bustamante, Francisco Velasquez
package vista;

import controlador.ControladorAerolinea;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import persistencia.Persistencia;
import java.nio.file.Path;

public class Main extends Application {

    @Override
    public void start(Stage stage){
        ControladorAerolinea controlador = new ControladorAerolinea();
        controlador.poblarDatos();

        // los archivos se guardan en la carpeta "datos"
        // cargar va despues de poblarDatos si hay vuelos guardados reemplazan a los iniciales
        Persistencia persistencia = new Persistencia(Path.of("datos"));
        persistencia.cargar(controlador);

        // parte con la ventana principal que tiene el menu
        stage.setScene(new Scene(new VentanaPrincipal(controlador, stage), 1000, 700));
        stage.setTitle("AeroChinquihue");

        // uso setOnHidden y no setOnCloseRequest porque el boton Cerrar Sesion llama a stage.close()
        // y close() no pasa por CloseRequest, asi guarda con la X y con el boton
        stage.setOnHidden(e -> persistencia.guardar(controlador));
        stage.show();
    }

    public static void main(String[] args){
        launch(args);
    }
}