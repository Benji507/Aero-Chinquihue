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

        Persistencia persistencia = new Persistencia(Path.of("datos"));
        persistencia.cargar(controlador);

        stage.setTitle("AeroChinquihue");
        // parte con el login y despues pasa a la ventana principal que tiene el menu
        mostrarLogin(stage, controlador);

        stage.setOnHidden(e -> {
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
