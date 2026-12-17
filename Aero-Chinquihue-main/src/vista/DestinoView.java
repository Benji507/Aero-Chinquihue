package vista;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import clases.*;
import controlador.ControladorAerolinea;

public class DestinoView extends VBox {

    private final ControladorAerolinea controlador;

    private final TextField txtNombre = new TextField();
    private final TextField txtPrecioPasaje = new TextField();
    private final TextField txtPrecioKg = new TextField();

    private final Button btnRegistrar = new Button("Registrar");
    private final Button btnConsultar = new Button("Consultar");
    private final Button btnModificar = new Button("Modificar");
    private final Button btnEliminar = new Button("Eliminar");
    private final Button btnLimpiar = new Button("Limpiar");

    // la tabla guarda objetos destino
    private final TableView<Destino> tabla = new TableView<>();

    public DestinoView(ControladorAerolinea controlador){
        this.controlador = controlador;
        construirUI();
        conectarEventos();
        actualizarTabla();
    }

    private void construirUI(){
        setSpacing(10);
        setPadding(new Insets(16));

        Label titulo = new Label("Datos del destino");
        titulo.setFont(Font.font(null, FontWeight.BOLD, 16));

        // formulario con 3 columnas igual que en clientes
        GridPane datos = new GridPane();
        datos.setHgap(20);
        datos.setVgap(6);
        ColumnConstraints c = new ColumnConstraints();
        c.setHgrow(Priority.ALWAYS);
        datos.getColumnConstraints().addAll(c, c, c);
        datos.add(new Label("Nombre"), 0, 0);
        datos.add(new Label("Precio del pasaje (CLP)"), 1, 0);
        datos.add(new Label("Precio por kg de encomienda (CLP)"), 2, 0);
        datos.add(txtNombre, 0, 1);
        datos.add(txtPrecioPasaje, 1, 1);
        datos.add(txtPrecioKg, 2, 1);

        HBox botones = new HBox(12, btnRegistrar, btnConsultar, btnModificar, btnEliminar, btnLimpiar);

        Label tituloTabla = new Label("Destinos registrados");
        tituloTabla.setFont(Font.font(null, FontWeight.BOLD, 16));

        // cada columna busca el getter con el nombre que le pongo 
        TableColumn<Destino, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(250);

        TableColumn<Destino, Integer> colPasaje = new TableColumn<>("Precio pasaje");
        colPasaje.setCellValueFactory(new PropertyValueFactory<>("precioPasaje"));
        colPasaje.setPrefWidth(150);

        TableColumn<Destino, Integer> colKg = new TableColumn<>("Precio por kg");
        colKg.setCellValueFactory(new PropertyValueFactory<>("precioKgEncomienda"));
        colKg.setPrefWidth(150);

        tabla.getColumns().add(colNombre);
        tabla.getColumns().add(colPasaje);
        tabla.getColumns().add(colKg);
        VBox.setVgrow(tabla, Priority.ALWAYS);

        getChildren().addAll(titulo, datos, botones, new Separator(), tituloTabla, tabla);
    }

    private void conectarEventos(){
        btnRegistrar.setOnAction(e -> registrarDestino());
        btnConsultar.setOnAction(e -> actualizarTabla());
        btnModificar.setOnAction(e -> modificarDestino());
        btnEliminar.setOnAction(e -> eliminarDestino());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        // cuando elijo una fila los datos pasan al formulario para poder modificarlos
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> mostrarSeleccionado(b));
    }

    private void mostrarSeleccionado(Destino destino){
        if (destino == null) return;
        txtNombre.setText(destino.getNombre());
        txtPrecioPasaje.setText(String.valueOf(destino.getPrecioPasaje()));
        txtPrecioKg.setText(String.valueOf(destino.getPrecioKgEncomienda()));
    }

    // devuelve true si el texto es un numero entero mayor que 0
    private boolean numeroPositivo(String texto){
        try {
            return Integer.parseInt(texto.trim()) > 0;
        } catch (NumberFormatException ex){
            return false;
        }
    }

    // revisa los 3 campos si algo esta mal muestra el aviso y devuelve false
    private boolean datosValidos(){
        if (txtNombre.getText().trim().isEmpty()){
            aviso("Ingrese el nombre del destino.");
            return false;
        }
        if (!numeroPositivo(txtPrecioPasaje.getText())){
            aviso("El precio del pasaje debe ser un número entero mayor que 0.");
            return false;
        }
        if (!numeroPositivo(txtPrecioKg.getText())){
            aviso("El precio por kg debe ser un número entero mayor que 0.");
            return false;
        }
        return true;
    }

    private void registrarDestino(){
        if (!datosValidos()) return;

        String nombre = txtNombre.getText().trim();
        if (controlador.buscarDestino(nombre) != null){
            aviso("Ya existe un destino con ese nombre.");
            return;
        }

        controlador.registrarDestino(nombre,
                Integer.parseInt(txtPrecioPasaje.getText().trim()),
                Integer.parseInt(txtPrecioKg.getText().trim()));
        actualizarTabla();
        limpiarFormulario();
        new Alert(Alert.AlertType.INFORMATION, "Destino registrado.").showAndWait();
    }

    private void modificarDestino(){
        Destino seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            aviso("Seleccione un destino de la tabla.");
            return;
        }
        if (!datosValidos()) return;

        // el nombre puede quedar igual pero no repetido con otro destino
        String nombre = txtNombre.getText().trim();
        Destino otro = controlador.buscarDestino(nombre);
        if (otro != null && otro != seleccionado){
            aviso("Ya existe otro destino con ese nombre.");
            return;
        }

        seleccionado.setNombre(nombre);
        seleccionado.setPrecioPasaje(Integer.parseInt(txtPrecioPasaje.getText().trim()));
        seleccionado.setPrecioKgEncomienda(Integer.parseInt(txtPrecioKg.getText().trim()));
        actualizarTabla();
        limpiarFormulario();
        new Alert(Alert.AlertType.INFORMATION, "Destino modificado.").showAndWait();
    }

    private void eliminarDestino(){
        Destino seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            aviso("Seleccione un destino de la tabla.");
            return;
        }

        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Eliminar destino");
        conf.setHeaderText("Destino: " + seleccionado.getNombre());
        conf.setContentText("¿Confirma que desea eliminarlo?");
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        if (!controlador.eliminarDestino(seleccionado)){
            aviso("No se puede eliminar, hay vuelos que van a ese destino.");
            return;
        }
        actualizarTabla();
        limpiarFormulario();
    }

    // vuelvo a cargar la lista del controlador para que muestre los cambios
    private void actualizarTabla(){
        tabla.setItems(FXCollections.observableArrayList(controlador.getDestinos()));
    }

    private void limpiarFormulario(){
        txtNombre.clear();
        txtPrecioPasaje.clear();
        txtPrecioKg.clear();
        tabla.getSelectionModel().clearSelection();
    }

    private void aviso(String mensaje){
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}