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

public class ClienteView extends VBox {

    private final ControladorAerolinea controlador;

    private final TextField txtNombre = new TextField();
    private final TextField txtRut = new TextField();
    private final TextField txtTelefono = new TextField();

    private final Button btnRegistrar = new Button("Registrar");
    private final Button btnConsultar = new Button("Consultar");
    private final Button btnModificar = new Button("Modificar");
    private final Button btnEliminar = new Button("Eliminar");
    private final Button btnLimpiar = new Button("Limpiar");

    // la tabla guarda objeto cliente
    private final TableView<Cliente> tabla = new TableView<>();

    public ClienteView(ControladorAerolinea controlador){
        this.controlador = controlador;
        construirUI();
        conectarEventos();
        actualizarTabla();
    }

    private void construirUI(){
        setSpacing(10);
        setPadding(new Insets(16));

        Label titulo = new Label("Datos del cliente");
        titulo.setFont(Font.font(null, FontWeight.BOLD, 16));

        // formulario con 3 columnas 
        GridPane datos = new GridPane();
        datos.setHgap(20);
        datos.setVgap(6);
        ColumnConstraints c = new ColumnConstraints();
        c.setHgrow(Priority.ALWAYS);
        datos.getColumnConstraints().addAll(c, c, c);
        datos.add(new Label("Nombre"), 0, 0);
        datos.add(new Label("RUT"), 1, 0);
        datos.add(new Label("Teléfono"), 2, 0);
        datos.add(txtNombre, 0, 1);
        datos.add(txtRut, 1, 1);
        datos.add(txtTelefono, 2, 1);

        HBox botones = new HBox(12, btnRegistrar, btnConsultar, btnModificar, btnEliminar, btnLimpiar);

        Label tituloTabla = new Label("Clientes registrados");
        tituloTabla.setFont(Font.font(null, FontWeight.BOLD, 16));

        // cada columna busca el getter con el nombre
        TableColumn<Cliente, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(250);

        TableColumn<Cliente, String> colRut = new TableColumn<>("RUT");
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colRut.setPrefWidth(150);

        TableColumn<Cliente, String> colTelefono = new TableColumn<>("Teléfono");
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colTelefono.setPrefWidth(150);

        TableColumn<Cliente, Integer> colVuelos = new TableColumn<>("Vuelos realizados");
        colVuelos.setCellValueFactory(new PropertyValueFactory<>("vuelosRealizados"));
        colVuelos.setPrefWidth(150);

        tabla.getColumns().add(colNombre);
        tabla.getColumns().add(colRut);
        tabla.getColumns().add(colTelefono);
        tabla.getColumns().add(colVuelos);

        getChildren().addAll(titulo, datos, botones, new Separator(), tituloTabla, tabla);
    }

    private void conectarEventos(){
        btnRegistrar.setOnAction(e -> registrarCliente());
        btnConsultar.setOnAction(e -> actualizarTabla());
        btnModificar.setOnAction(e -> modificarCliente());
        btnEliminar.setOnAction(e -> eliminarCliente());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        // los datos pasan al formulario para poder modificarlos
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> mostrarSeleccionado(b));
    }

    private void mostrarSeleccionado(Cliente cliente){
        if (cliente == null) return;
        txtNombre.setText(cliente.getNombre());
        txtRut.setText(cliente.getRut());
        txtTelefono.setText(cliente.getTelefono());
    }

    private boolean camposCompletos(){
        if (txtNombre.getText().trim().isEmpty()
                || txtRut.getText().trim().isEmpty()
                || txtTelefono.getText().trim().isEmpty()){
            aviso("Complete nombre, RUT y teléfono.");
            return false;
        }
        return true;
    }

    private void registrarCliente(){
        if (!camposCompletos()) return;

        String rut = txtRut.getText().trim();
        if (controlador.buscarCliente(rut) != null){
            aviso("Ya existe un cliente con ese RUT.");
            return;
        }

        controlador.registrarCliente(txtNombre.getText().trim(), rut, txtTelefono.getText().trim());
        actualizarTabla();
        limpiarFormulario();
        new Alert(Alert.AlertType.INFORMATION, "Cliente registrado.").showAndWait();
    }

    private void modificarCliente(){
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            aviso("Seleccione un cliente de la tabla.");
            return;
        }
        if (!camposCompletos()) return;

        // el rut puede quedar igual, pero no repetido con otro cliente
        String rut = txtRut.getText().trim();
        Cliente otro = controlador.buscarCliente(rut);
        if (otro != null && otro != seleccionado){
            aviso("Ya existe otro cliente con ese RUT.");
            return;
        }

        seleccionado.setNombre(txtNombre.getText().trim());
        seleccionado.setRut(rut);
        seleccionado.setTelefono(txtTelefono.getText().trim());
        actualizarTabla();
        limpiarFormulario();
        new Alert(Alert.AlertType.INFORMATION, "Cliente modificado.").showAndWait();
    }

    private void eliminarCliente(){
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            aviso("Seleccione un cliente de la tabla.");
            return;
        }

        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Eliminar cliente");
        conf.setHeaderText("Cliente: " + seleccionado.getNombre());
        conf.setContentText("¿Confirma que desea eliminarlo?");
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        if (!controlador.eliminarCliente(seleccionado)){
            aviso("No se puede eliminar, el cliente tiene pasajes o encomiendas registradas.");
            return;
        }
        actualizarTabla();
        limpiarFormulario();
    }

    // para que la tabla muestre los cambios
    private void actualizarTabla(){
        tabla.setItems(FXCollections.observableArrayList(controlador.getClientes()));
    }

    private void limpiarFormulario(){
        txtNombre.clear();
        txtRut.clear();
        txtTelefono.clear();
        tabla.getSelectionModel().clearSelection();
    }

    private void aviso(String mensaje){
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}
