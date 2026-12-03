// Integrantes: Benjamin Espinoza, Benjamin Paredes, Camilo Bustamante, Francisco Velasquez
package vista;

import controlador.ControladorAerolinea;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.nio.file.Paths;
import persistencia.Persistencia;

public class Main extends Application {

    @Override
    public void start(Stage stage){
        ControladorAerolinea controlador = new ControladorAerolinea();
        controlador.poblarDatos();
        // carga lo guardado en la carpeta datos
        Persistencia persistencia = new Persistencia(Paths.get("datos"));
        persistencia.cargar(controlador);
        persistencia.guardar(controlador);   // crea la carpeta datos apenas se abre
        System.out.println("Los datos se guardan en: " + Paths.get("datos").toAbsolutePath());
        // guarda cada 3 segundos y al cerrar, asi no depende de como se cierre el programa
        Timeline autoguardado = new Timeline(new KeyFrame(Duration.seconds(3), e -> persistencia.guardar(controlador)));
        autoguardado.setCycleCount(Timeline.INDEFINITE);
        autoguardado.play();
        stage.setOnHiding(e -> persistencia.guardar(controlador));
        // parte con la ventana principal que tiene el menu, no directo con PasajeView
        stage.setScene(new Scene(new VentanaPrincipal(controlador, stage), 1000, 700));
        stage.setTitle("AeroChinquihue");
        stage.show();
    }

    public static void main(String[] args){
        launch(args);
    }
}
