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

public class AvionView extends VBox {

    private final ControladorAerolinea controlador;

    private final TextField txtModelo = new TextField();
    private final TextField txtCapacidad = new TextField();
    private final TextField txtPesoMaximo = new TextField();

    private final Button btnRegistrar = new Button("Registrar");
    private final Button btnConsultar = new Button("Consultar");
    private final Button btnModificar = new Button("Modificar");
    private final Button btnEliminar = new Button("Eliminar");
    private final Button btnLimpiar = new Button("Limpiar");

    // la tabla guarda objetos Avion, cada fila es un avion
    private final TableView<Avion> tabla = new TableView<>();

    public AvionView(ControladorAerolinea controlador){
        this.controlador = controlador;
        construirUI();
        conectarEventos();
        actualizarTabla();
    }

    private void construirUI(){
        setSpacing(10);
        setPadding(new Insets(16));

        Label titulo = new Label("Datos del avión");
        titulo.setFont(Font.font(null, FontWeight.BOLD, 16));

        // formulario con 3 columnas igual que en clientes
        GridPane datos = new GridPane();
        datos.setHgap(20);
        datos.setVgap(6);
        ColumnConstraints c = new ColumnConstraints();
        c.setHgrow(Priority.ALWAYS);
        datos.getColumnConstraints().addAll(c, c, c);
        datos.add(new Label("Modelo"), 0, 0);
        datos.add(new Label("Capacidad de pasajeros"), 1, 0);
        datos.add(new Label("Peso máximo (kg)"), 2, 0);
        datos.add(txtModelo, 0, 1);
        datos.add(txtCapacidad, 1, 1);
        datos.add(txtPesoMaximo, 2, 1);

        HBox botones = new HBox(12, btnRegistrar, btnConsultar, btnModificar, btnEliminar, btnLimpiar);

        Label tituloTabla = new Label("Aviones registrados");
        tituloTabla.setFont(Font.font(null, FontWeight.BOLD, 16));

        // cada columna busca el getter con el nombre que le pongo (pesoMaximo -> getPesoMaximo)
        TableColumn<Avion, String> colModelo = new TableColumn<>("Modelo");
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colModelo.setPrefWidth(250);

        TableColumn<Avion, Integer> colCapacidad = new TableColumn<>("Capacidad de pasajeros");
        colCapacidad.setCellValueFactory(new PropertyValueFactory<>("capacidadPasajeros"));
        colCapacidad.setPrefWidth(170);

        TableColumn<Avion, Integer> colPeso = new TableColumn<>("Peso máximo (kg)");
        colPeso.setCellValueFactory(new PropertyValueFactory<>("pesoMaximo"));
        colPeso.setPrefWidth(150);

        tabla.getColumns().add(colModelo);
        tabla.getColumns().add(colCapacidad);
        tabla.getColumns().add(colPeso);
        VBox.setVgrow(tabla, Priority.ALWAYS);

        getChildren().addAll(titulo, datos, botones, new Separator(), tituloTabla, tabla);
    }

    private void conectarEventos(){
        btnRegistrar.setOnAction(e -> registrarAvion());
        btnConsultar.setOnAction(e -> actualizarTabla());
        btnModificar.setOnAction(e -> modificarAvion());
        btnEliminar.setOnAction(e -> eliminarAvion());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        // cuando elijo una fila los datos pasan al formulario para poder modificarlos
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> mostrarSeleccionado(b));
    }

    private void mostrarSeleccionado(Avion avion){
        if (avion == null) return;
        txtModelo.setText(avion.getModelo());
        txtCapacidad.setText(String.valueOf(avion.getCapacidadPasajeros()));
        txtPesoMaximo.setText(String.valueOf(avion.getPesoMaximo()));
    }

    // devuelve true si el texto es un numero entero mayor que 0
    private boolean numeroPositivo(String texto){
        try {
            return Integer.parseInt(texto.trim()) > 0;
        } catch (NumberFormatException ex){
            return false;
        }
    }

    // revisa los 3 campos, si algo esta mal muestra el aviso y devuelve false
    private boolean datosValidos(){
        if (txtModelo.getText().trim().isEmpty()){
            aviso("Ingrese el modelo del avión.");
            return false;
        }
        if (!numeroPositivo(txtCapacidad.getText())){
            aviso("La capacidad debe ser un número entero mayor que 0.");
            return false;
        }
        if (!numeroPositivo(txtPesoMaximo.getText())){
            aviso("El peso máximo debe ser un número entero mayor que 0.");
            return false;
        }
        return true;
    }

    private void registrarAvion(){
        if (!datosValidos()) return;

        String modelo = txtModelo.getText().trim();
        if (controlador.buscarAvion(modelo) != null){
            aviso("Ya existe un avión con ese modelo.");
            return;
        }

        controlador.registrarAvion(modelo,
                Integer.parseInt(txtCapacidad.getText().trim()),
                Integer.parseInt(txtPesoMaximo.getText().trim()));
        actualizarTabla();
        limpiarFormulario();
        new Alert(Alert.AlertType.INFORMATION, "Avión registrado.").showAndWait();
    }

    private void modificarAvion(){
        Avion seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            aviso("Seleccione un avión de la tabla.");
            return;
        }
        if (!datosValidos()) return;

        // el modelo puede quedar igual pero no repetido con otro avion
        String modelo = txtModelo.getText().trim();
        Avion otro = controlador.buscarAvion(modelo);
        if (otro != null && otro != seleccionado){
            aviso("Ya existe otro avión con ese modelo.");
            return;
        }

        int capacidad = Integer.parseInt(txtCapacidad.getText().trim());
        int pesoMaximo = Integer.parseInt(txtPesoMaximo.getText().trim());

        // si ya hay vuelos con este avion no se puede cambiar la capacidad ni el peso porque los asientos ya estan creados
        if (controlador.avionEnUso(seleccionado)
                && (capacidad != seleccionado.getCapacidadPasajeros() || pesoMaximo != seleccionado.getPesoMaximo())){
            aviso("Hay vuelos que usan este avión, solo se puede cambiar el modelo.");
            return;
        }

        seleccionado.setModelo(modelo);
        seleccionado.setCapacidadPasajeros(capacidad);
        seleccionado.setPesoMaximo(pesoMaximo);
        actualizarTabla();
        limpiarFormulario();
        new Alert(Alert.AlertType.INFORMATION, "Avión modificado.").showAndWait();
    }

    private void eliminarAvion(){
        Avion seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            aviso("Seleccione un avión de la tabla.");
            return;
        }

        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Eliminar avión");
        conf.setHeaderText("Avión: " + seleccionado.getModelo());
        conf.setContentText("¿Confirma que desea eliminarlo?");
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        if (!controlador.eliminarAvion(seleccionado)){
            aviso("No se puede eliminar, hay vuelos que usan este avión.");
            return;
        }
        actualizarTabla();
        limpiarFormulario();
    }

    // vuelvo a cargar la lista del controlador para que muestre los cambios
    private void actualizarTabla(){
        tabla.setItems(FXCollections.observableArrayList(controlador.getAviones()));
    }

    private void limpiarFormulario(){
        txtModelo.clear();
        txtCapacidad.clear();
        txtPesoMaximo.clear();
        tabla.getSelectionModel().clearSelection();
    }

    private void aviso(String mensaje){
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}