package vista;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import controlador.ControladorAerolinea;

// Pantalla de inicio de sesion. Si el usuario y la clave son correctos llama a alIngresar
// y la ventana principal se arma segun el rol (asistente o gerente).
public class LoginView extends VBox {

    private final ControladorAerolinea controlador;
    private final Runnable alIngresar;

    private final TextField txtUsuario = new TextField();
    private final PasswordField txtClave = new PasswordField();
    private final Button btnIngresar = new Button("Ingresar");
    private final Label lblError = new Label();

    public LoginView(ControladorAerolinea controlador, Runnable alIngresar){
        this.controlador = controlador;
        this.alIngresar = alIngresar;
        construirUI();
        conectarEventos();
    }

    private void construirUI(){
        setAlignment(Pos.CENTER);
        setSpacing(12);
        setPadding(new Insets(40));

        Label titulo = new Label("AeroChinquihue");
        titulo.setFont(Font.font(null, FontWeight.BOLD, 28));
        Label subtitulo = new Label("Inicio de sesión");

        txtUsuario.setPromptText("Usuario");
        txtClave.setPromptText("Clave");
        txtUsuario.setMaxWidth(260);
        txtClave.setMaxWidth(260);
        btnIngresar.setDefaultButton(true);   // Enter tambien ingresa
        btnIngresar.setPrefWidth(260);
        lblError.setStyle("-fx-text-fill: #b00020;");

        getChildren().addAll(titulo, subtitulo, txtUsuario, txtClave, btnIngresar, lblError);
    }

    private void conectarEventos(){
        btnIngresar.setOnAction(e -> ingresar());
    }

    private void ingresar(){
        String usuario = txtUsuario.getText().trim();
        String clave = txtClave.getText();
        if (usuario.isEmpty() || clave.isEmpty()){
            lblError.setText("Escriba el usuario y la clave.");
            return;
        }
        if (!controlador.iniciarSesion(usuario, clave)){
            lblError.setText("Usuario o clave incorrectos.");
            txtClave.clear();
            return;
        }
        alIngresar.run();
    }
}
