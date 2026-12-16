package vista;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import clases.*;
import controlador.ControladorAerolinea;

public class VueloView extends VBox {

    private final ControladorAerolinea controlador;

    private final ComboBox<Destino> cbDestino = new ComboBox<>();
    private final TextField txtFecha = new TextField();

    private final Button btnBuscar = new Button("Buscar");
    private final Button btnLimpiar = new Button("Limpiar");
    private final Button btnNuevo = new Button("Nuevo vuelo");
    private final Button btnModificar = new Button("Modificar vuelo");
    private final Button btnEliminar = new Button("Eliminar vuelo");

    private final TableView<Vuelo> tabla = new TableView<>();

    public VueloView(ControladorAerolinea controlador){
        this.controlador = controlador;
        construirUI();
        conectarEventos();
        actualizarTabla();
    }

    private void construirUI(){
        setSpacing(10);
        setPadding(new Insets(16));

        Label tituloBusqueda = new Label("Búsqueda de vuelos");
        tituloBusqueda.setFont(Font.font(null, FontWeight.BOLD, 16));

        // si no elijo destino ni fecha se muestran todos los vuelos
        cbDestino.setPromptText("Todos");
        cbDestino.setItems(FXCollections.observableArrayList(controlador.getDestinos()));
        cbDestino.setPrefWidth(250);
        txtFecha.setPromptText("aaaa-mm-dd");

        GridPane busqueda = new GridPane();
        busqueda.setHgap(20);
        busqueda.setVgap(6);
        busqueda.add(new Label("Destino"), 0, 0);
        busqueda.add(new Label("Fecha"), 1, 0);
        busqueda.add(cbDestino, 0, 1);
        busqueda.add(txtFecha, 1, 1);
        busqueda.add(new HBox(12, btnBuscar, btnLimpiar), 2, 1);

        Label tituloTabla = new Label("Vuelos");
        tituloTabla.setFont(Font.font(null, FontWeight.BOLD, 16));

        // en esta tabla las columnas se arman a mano porque hay datos que no son un getter directo
        TableColumn<Vuelo, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getFecha()));
        colFecha.setPrefWidth(90);

        TableColumn<Vuelo, String> colHora = new TableColumn<>("Hora");
        colHora.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getHora()));
        colHora.setPrefWidth(60);

        TableColumn<Vuelo, String> colAvion = new TableColumn<>("Avión");
        colAvion.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getAvion().getModelo()));
        colAvion.setPrefWidth(120);

        TableColumn<Vuelo, String> colDestino = new TableColumn<>("Destino");
        colDestino.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getDestino().getNombre()));
        colDestino.setPrefWidth(100);

        TableColumn<Vuelo, String> colExtra = new TableColumn<>("Extraordinario");
        colExtra.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().esExtraordinario() ? "Sí" : "No"));
        colExtra.setPrefWidth(90);

        // asientos ocupados = total de asientos menos los que quedan libres
        TableColumn<Vuelo, String> colOcupados = new TableColumn<>("Asientos ocupados");
        colOcupados.setCellValueFactory(fila -> new SimpleStringProperty(
                String.valueOf(fila.getValue().getAsientos().size() - fila.getValue().asientosDisponibles())));
        colOcupados.setPrefWidth(110);

        TableColumn<Vuelo, String> colLibres = new TableColumn<>("Asientos libres");
        colLibres.setCellValueFactory(fila -> new SimpleStringProperty(
                String.valueOf(fila.getValue().asientosDisponibles())));
        colLibres.setPrefWidth(100);

        TableColumn<Vuelo, String> colCarga = new TableColumn<>("Carga actual (kg)");
        colCarga.setCellValueFactory(fila -> new SimpleStringProperty(String.valueOf(fila.getValue().getCargaActualKg())));
        colCarga.setPrefWidth(110);

        TableColumn<Vuelo, String> colCargaLibre = new TableColumn<>("Carga libre (kg)");
        colCargaLibre.setCellValueFactory(fila -> new SimpleStringProperty(
                String.valueOf(fila.getValue().cargaDisponible())));
        colCargaLibre.setPrefWidth(110);

        tabla.getColumns().addAll(java.util.Arrays.asList(
            colFecha, colHora, colAvion, colDestino, colExtra,
            colOcupados, colLibres, colCarga, colCargaLibre));
        VBox.setVgrow(tabla, Priority.ALWAYS);

        HBox botones = new HBox(12, btnNuevo, btnModificar, btnEliminar);

        getChildren().addAll(tituloBusqueda, busqueda, new Separator(), tituloTabla, tabla, botones);
    }

    private void conectarEventos(){
        btnBuscar.setOnAction(e -> buscar());
        btnLimpiar.setOnAction(e -> actualizarTabla());
        btnNuevo.setOnAction(e -> abrirFormulario(null));
        btnModificar.setOnAction(e -> modificarVuelo());
        btnEliminar.setOnAction(e -> eliminarVuelo());
    }

    private void buscar(){
        Destino destino = cbDestino.getValue();   // null quiere decir todos los destinos
        String fecha = txtFecha.getText().trim();

        if (fecha.isEmpty()){
            fecha = null;
        } else if (!controlador.fechaValida(fecha)){
            aviso("La fecha debe tener el formato aaaa-mm-dd.");
            return;
        }

        // el filtro ya lo hace con buscarVuelo
        tabla.setItems(FXCollections.observableArrayList(controlador.buscarVuelos(destino, fecha)));
        tabla.refresh();
    }

    // deja los filtros vacios y muestra todos los vuelos
    public void actualizarTabla(){
        cbDestino.getSelectionModel().clearSelection();
        txtFecha.clear();
        tabla.setItems(FXCollections.observableArrayList(controlador.getVuelos()));
        tabla.refresh();
    }

    // abre una ventana nueva con el formulario si vuelo es null crea uno nuevo
    private void abrirFormulario(Vuelo vuelo){
        Stage ventana = new Stage();
        VueloFormulario formulario = new VueloFormulario(controlador, this, vuelo, ventana);
        ventana.setScene(new Scene(formulario, 400, 330));
        ventana.setTitle(vuelo == null ? "Nuevo vuelo" : "Modificar vuelo");
        ventana.show();
    }

    private void modificarVuelo(){
        Vuelo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            aviso("Seleccione un vuelo de la tabla.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    private void eliminarVuelo(){
        Vuelo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            aviso("Seleccione un vuelo de la tabla.");
            return;
        }

        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Eliminar vuelo");
        conf.setHeaderText("Vuelo a " + seleccionado.getDestino().getNombre() + " el "
                + seleccionado.getFecha() + " " + seleccionado.getHora());
        conf.setContentText("¿Confirma que desea eliminarlo?");
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        if (!controlador.eliminarVuelo(seleccionado)){
            aviso("No se puede eliminar, el vuelo tiene pasajes o carga registrada.");
            return;
        }
        actualizarTabla();
    }

    private void aviso(String mensaje){
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}
