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

<<<<<<< HEAD
=======
        // primero se cargan los destinos y aviones y despues los vuelos, porque los vuelos los usan
        PersistenciaFlota flota = new PersistenciaFlota(Path.of("datos"));
        flota.cargar(controlador);
>>>>>>> e2c0aab6b33ac9a4b71df00b8e23d9fa37538a9c
        Persistencia persistencia = new Persistencia(Path.of("datos"));
        persistencia.cargar(controlador);

        stage.setTitle("AeroChinquihue");
        // parte con el login y despues pasa a la ventana principal que tiene el menu
        mostrarLogin(stage, controlador);

<<<<<<< HEAD
        stage.setOnHidden(e -> {
=======
                stage.setOnHidden(e -> {
            flota.guardar(controlador);
>>>>>>> e2c0aab6b33ac9a4b71df00b8e23d9fa37538a9c
            persistencia.guardar(controlador);
        });
        stage.show();
    }

    private void mostrarLogin(Stage stage, ControladorAerolinea controlador){
        stage.setScene(new Scene(new LoginView(controlador, () -> mostrarPrincipal(stage, controlador)), 1000, 700));
    }

    // al cerrar sesion se vuelve al login sin cerrar el programa
    private void mostrarPrincipal(Stage stage, ControladorAerolinea controlador){
        Runnable cerrarSesion = () -> {
            controlador.cerrarSesion();
            mostrarLogin(stage, controlador);
        };
        stage.setScene(new Scene(new VentanaPrincipal(controlador, stage, cerrarSesion), 1000, 700));
    }

    public static void main(String[] args){
        launch(args);
    }
}
