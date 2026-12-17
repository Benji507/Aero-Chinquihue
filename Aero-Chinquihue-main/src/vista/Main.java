package vista;

import controlador.ControladorAerolinea;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import persistencia.Persistencia;
import java.nio.file.Path;
import persistencia.PersistenciaFlota;

public class Main extends Application {

    @Override
    public void start(Stage stage){
        ControladorAerolinea controlador = new ControladorAerolinea();
        controlador.poblarDatos();

        // primero se cargan los destinos y aviones y despues los vuelos porque los vuelos los usan
        PersistenciaFlota flota = new PersistenciaFlota(Path.of("datos"));
        flota.cargar(controlador);
        Persistencia persistencia = new Persistencia(Path.of("datos"));
        persistencia.cargar(controlador);

        stage.setTitle("AeroChinquihue");
        // parte con el login y despues pasa a la ventana principal que tiene el menu
        mostrarLogin(stage, controlador);

        stage.setOnHidden(new EventHandler<WindowEvent>() {
            @Override
            public void handle(WindowEvent event) {
                flota.guardar(controlador);
                persistencia.guardar(controlador);
            }
        });
        stage.show();
    }

    private void mostrarLogin(Stage stage, ControladorAerolinea controlador){
        stage.setScene(new Scene(new LoginView(controlador, new Runnable() {
            @Override
            public void run() {
                mostrarPrincipal(stage, controlador);
            }
        }), 1000, 700));
    }

    // al cerrar sesion se vuelve al login sin cerrar el programa
    private void mostrarPrincipal(Stage stage, ControladorAerolinea controlador){
        Runnable cerrarSesion = new Runnable() {
            @Override
            public void run() {
                controlador.cerrarSesion();
                mostrarLogin(stage, controlador);
            }
        };
        stage.setScene(new Scene(new VentanaPrincipal(controlador, stage, cerrarSesion), 1000, 700));
    }

    public static void main(String[] args){
        launch(args);
    }
}
