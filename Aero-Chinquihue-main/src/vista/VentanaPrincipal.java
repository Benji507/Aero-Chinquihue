package vista;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import controlador.ControladorAerolinea;

public class VentanaPrincipal extends BorderPane {

    private final ControladorAerolinea controlador;
    private final Runnable alCerrarSesion;   // vuelve al login

    // estos dos cambian segun la seccion en la que estoy
    private final Label lblTitulo = new Label();
    private final Label lblSubtitulo = new Label();
    private final Label lblSesion = new Label();
    private final Label lblRol = new Label();   // etiqueta de color que muestra el rol de quien inicio sesion
    private final Label lblEmergencia = new Label("ESTADO DE EMERGENCIA ACTIVO");

    private final Button btnInicio = new Button("Inicio");
    private final Button btnPasajes = new Button("Pasajes");
    private final Button btnEncomiendas = new Button("Encomiendas");
    private final Button btnVuelos = new Button("Vuelos");
    private final Button btnDestinos = new Button("Destinos");
    private final Button btnAviones = new Button("Aviones");
    private final Button btnClientes = new Button("Clientes");
    private final Button btnVentas = new Button("Ventas");
    private final Button btnCerrar = new Button("Cerrar Sesión");
    private final ToggleButton btnEmergencia = new ToggleButton("Emergencia: apagada");

    public VentanaPrincipal(ControladorAerolinea controlador, Stage stage, Runnable alCerrarSesion){
        this.controlador = controlador;
        this.alCerrarSesion = alCerrarSesion;
        construirUI();
        conectarEventos();
        mostrarInicio();
    }

    private void construirUI(){
        lblTitulo.setFont(Font.font(null, FontWeight.BOLD, 22));
        // quien inicio sesion y su rol, el rol va en una etiqueta de color para distinguirlo rapido
        boolean gerente = controlador.esGerente();
        lblSesion.setText("Sesión: " + controlador.getUsuarioActual().getNombre());
        lblRol.setText(gerente ? "GERENTE" : "ASISTENTE");
        lblRol.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 2 10 2 10; -fx-background-radius: 10; "
                + "-fx-background-color: " + (gerente ? "#1a237e" : "#2e7d32") + ";");
        HBox sesion = new HBox(8, lblSesion, lblRol);
        sesion.setAlignment(Pos.CENTER_LEFT);
        lblEmergencia.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
        VBox cabecera = new VBox(5, lblTitulo, lblSubtitulo, sesion, lblEmergencia);
        cabecera.setPadding(new Insets(16));
        setTop(cabecera);

        // menu de la izquierda, los botones arriba y cerrar sesion abajo
        Label nombre = new Label("AeroChinquihue");
        nombre.setFont(Font.font(null, FontWeight.BOLD, 16));

        btnInicio.setMaxWidth(Double.MAX_VALUE);
        btnPasajes.setMaxWidth(Double.MAX_VALUE);
        btnEncomiendas.setMaxWidth(Double.MAX_VALUE);
        btnVuelos.setMaxWidth(Double.MAX_VALUE);
        btnDestinos.setMaxWidth(Double.MAX_VALUE);
        btnAviones.setMaxWidth(Double.MAX_VALUE);
        btnClientes.setMaxWidth(Double.MAX_VALUE);
        btnVentas.setMaxWidth(Double.MAX_VALUE);
        btnCerrar.setMaxWidth(Double.MAX_VALUE);
        btnEmergencia.setMaxWidth(Double.MAX_VALUE);

        // solo el gerente activa la emergencia y administra destinos (precios) y aviones
        // para el asistente estos controles no aparecen (no basta con deshabilitarlos)
        btnEmergencia.setVisible(gerente);
        btnEmergencia.setManaged(gerente);
        btnDestinos.setVisible(gerente);
        btnDestinos.setManaged(gerente);
        btnAviones.setVisible(gerente);
        btnAviones.setManaged(gerente);
        actualizarEmergencia();

        Label panel = new Label(gerente ? "Panel del gerente" : "Panel del asistente");
        VBox opciones = new VBox(10, nombre, panel, btnInicio, btnPasajes, btnEncomiendas, btnVuelos, btnDestinos, btnAviones, btnClientes, btnVentas);

        BorderPane menu = new BorderPane();
        menu.setTop(opciones);
        menu.setBottom(new VBox(10, btnEmergencia, btnCerrar));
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
        // cerrar sesion vuelve a la pantalla de login
        btnCerrar.setOnAction(e -> alCerrarSesion.run());
        btnEmergencia.setOnAction(e -> cambiarEmergencia());
    }

    // el gerente activa o desactiva el estado de emergencia desde el menu
    private void cambiarEmergencia(){
        if (!controlador.cambiarEstadoEmergencia(btnEmergencia.isSelected())){
            btnEmergencia.setSelected(controlador.isEstadoEmergencia());   // no tiene permiso
            return;
        }
        actualizarEmergencia();
        // si esta abierta la pantalla de pasajes se vuelve a armar para habilitar o bloquear la casilla de emergencia
        if (getCenter() instanceof PasajeView){
            mostrarPasajes();
        }
    }

    // deja el boton y el aviso del encabezado segun el estado de emergencia del controlador
    private void actualizarEmergencia(){
        boolean activo = controlador.isEstadoEmergencia();
        btnEmergencia.setSelected(activo);
        btnEmergencia.setText(activo ? "Emergencia: ACTIVA" : "Emergencia: apagada");
        lblEmergencia.setVisible(activo);
        lblEmergencia.setManaged(activo);
    }

    private void mostrarInicio(){
        lblTitulo.setText("Bienvenido a AeroChinquihue");
        lblSubtitulo.setText("Sistema de Gestión Aeropuerto");
        setCenter(new InicioView(controlador.getUsuarioActual().getNombre(), controlador.esGerente()));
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
        setCenter(new VentaView(controlador, controlador.esGerente()));   // el resumen diario es solo del gerente
    }

    private void mostrarClientes(){
        lblTitulo.setText("Clientes");
        lblSubtitulo.setText("Registro y consulta de clientes");
        setCenter(new ClienteView(controlador));
    }
}
