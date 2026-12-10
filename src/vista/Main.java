package vista;

import controlador.ControladorAerolinea;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import persistencia.Persistencia;
import java.nio.file.Path;
import persistencia.PersistenciaFlota;

public class Main extends Application {

    @Override
    public void start(Stage stage){
        ControladorAerolinea controlador = new ControladorAerolinea();
        controlador.poblarDatos();

        // primero se cargan los destinos y aviones y despues los vuelos, porque los vuelos los usan
        PersistenciaFlota flota = new PersistenciaFlota(Path.of("datos"));
        flota.cargar(controlador);
        Persistencia persistencia = new Persistencia(Path.of("datos"));
        persistencia.cargar(controlador);

        // parte con la ventana principal que tiene el menu
        stage.setScene(new Scene(new VentanaPrincipal(controlador, stage), 1000, 700));
        stage.setTitle("AeroChinquihue");

                stage.setOnHidden(e -> {
            flota.guardar(controlador);
            persistencia.guardar(controlador);
        });
        stage.show();
    }

    public static void main(String[] args){
        launch(args);
    }
}
