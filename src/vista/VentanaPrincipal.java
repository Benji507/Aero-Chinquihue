package vista;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import controlador.ControladorAerolinea;

public class VentanaPrincipal extends BorderPane {

    private final ControladorAerolinea controlador;
    private final Stage stage;

    // estos dos cambian segun la seccion en la que estoy
    private final Label lblTitulo = new Label();
    private final Label lblSubtitulo = new Label();

    private final Button btnInicio = new Button("Inicio");
    private final Button btnPasajes = new Button("Pasajes");
    private final Button btnEncomiendas = new Button("Encomiendas");
    private final Button btnVuelos = new Button("Vuelos");
    private final Button btnDestinos = new Button("Destinos");
    private final Button btnAviones = new Button("Aviones");
    private final Button btnClientes = new Button("Clientes");
    private final Button btnVentas = new Button("Ventas");
    private final Button btnCerrar = new Button("Cerrar Sesión");

    public VentanaPrincipal(ControladorAerolinea controlador, Stage stage){
        this.controlador = controlador;
        this.stage = stage;
        construirUI();
        conectarEventos();
        mostrarInicio();
    }

    private void construirUI(){
        lblTitulo.setFont(Font.font(null, FontWeight.BOLD, 22));
        VBox cabecera = new VBox(5, lblTitulo, lblSubtitulo);
        cabecera.setPadding(new Insets(16));
        setTop(cabecera);

        // menu de la izquierda, los botones arriba y cerrar sesion abajo
        Label nombre = new Label("AeroChinquihue");
        nombre.setFont(Font.font(null, FontWeight.BOLD, 16));

        btnInicio.setMaxWidth(Double.MAX_VALUE);
        btnPasajes.setMaxWidth(Double.MAX_VALUE);
        btnEncomiendas.setMaxWidth(Double.MAX_VALUE);
        btnVuelos.setMaxWidth(Double.MAX_VALUE);
        btnDestinos.setMaxwidth(Double.MAX_VALUE);
        btnAviones.setMaxWidth(Double.MAX_VALUE);
        btnClientes.setMaxWidth(Double.MAX_VALUE);
        btnVentas.setMaxWidth(Double.MAX_VALUE);
        btnCerrar.setMaxWidth(Double.MAX_VALUE);

        VBox opciones = new VBox(10, nombre, btnInicio, btnPasajes, btnEncomiendas, btnVuelos, btnDestinos, btnAviones, btnClientes, btnVentas);

        BorderPane menu = new BorderPane();
        menu.setTop(opciones);
        menu.setBottom(btnCerrar);
        menu.setPadding(new Insets(16));
        menu.setPrefWidth(170);
        setLeft(menu);
    }

    private void conectarEventos(){
        btnInicio.setOnAction(e -> mostrarInicio());
        btnPasajes.setOnAction(e -> mostrarPasajes());
        btnEncomiendas.setOnAction(e -> mostrarEncomiendas());
        btnVuelos.setOnAction(e -> mostrarVuelos());
        btnClientes.setOnAction(e -> mostrarClientes());
        btnDestinos.setOnAction(e -> mostrarDestinos());
        btnAviones.setOnAction(e -> mostrarAviones());
        btnVentas.setOnAction(e -> mostrarVentas());
        // cerrar sesion por ahora solo cierra la ventana, no hay login
        btnCerrar.setOnAction(e -> stage.close());
    }

    private void mostrarInicio(){
        lblTitulo.setText("Bienvenido a AeroChinquihue");
        lblSubtitulo.setText("Sistema de Gestión Aeropuerto");
        setCenter(new InicioView());
    }

    private void mostrarPasajes(){
        lblTitulo.setText("Pasajes");
        lblSubtitulo.setText("Reserva de pasajes");
        setCenter(new PasajeView(controlador));
    }

    private void mostrarEncomiendas(){
        lblTitulo.setText("Encomiendas");
        lblSubtitulo.setText("Envío de encomiendas");
        setCenter(new EncomiendaView(controlador));
    }

    private void mostrarVuelos(){
        lblTitulo.setText("Vuelos");
        lblSubtitulo.setText("Consulta de vuelos");
        setCenter(new VueloView(controlador));
    }

        private void mostrarDestinos(){
        lblTitulo.setText("Destinos");
        lblSubtitulo.setText("Registro de destinos y precios");
        setCenter(new DestinoView(controlador));
    }

    private void mostrarAviones(){
        lblTitulo.setText("Aviones");
        lblSubtitulo.setText("Registro de aviones");
        setCenter(new AvionView(controlador));
    }

    private void mostrarVentas(){
        lblTitulo.setText("Ventas");
        lblSubtitulo.setText("Registro de ventas");
        setCenter(new VentaView(controlador));
    }

    private void mostrarClientes(){
        lblTitulo.setText("Clientes");
        lblSubtitulo.setText("Registro y consulta de clientes");
        setCenter(new ClienteView(controlador));
    }
}
