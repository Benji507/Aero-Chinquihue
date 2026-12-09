package vista;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import clases.*;
import controlador.ControladorAerolinea;

public class EncomiendaView extends VBox {

    private final ControladorAerolinea controlador;

    private final ComboBox<Cliente> cbCliente = new ComboBox<>();
    private final ComboBox<Vuelo> cbVuelo = new ComboBox<>();
    private final ComboBox<String> cbMedioPago = new ComboBox<>();
    private final TextField txtPeso = new TextField();
    private final TextField txtPrecioFinal = new TextField();
    private final TextField txtDescuento = new TextField();
    private final TextField txtFechaEntrega = new TextField();

    private final Button btnCalcular = new Button("Calcular precio");
    private final Button btnRegistrar = new Button("Registrar encomienda");
    private final Button btnModificar = new Button("Modificar");
    private final Button btnEliminar = new Button("Eliminar");
    private final Button btnLimpiar = new Button("Limpiar");

    private final TableView<Encomienda> tabla = new TableView<>();

    public EncomiendaView(ControladorAerolinea controlador){
        this.controlador = controlador;
        construirUI();
        conectarEventos();
        actualizarDatos();
        limpiarFormulario();
    }

    private void construirUI(){
        setSpacing(10);
        setPadding(new Insets(16));

        Label titulo = new Label("Datos de la encomienda");
        titulo.setFont(Font.font(null, FontWeight.BOLD, 16));

        cbCliente.setPromptText("Seleccione un cliente");
        cbCliente.setMaxWidth(Double.MAX_VALUE);
        cbCliente.setItems(FXCollections.observableArrayList(controlador.getClientes()));

        cbVuelo.setPromptText("Seleccione un vuelo");
        cbVuelo.setMaxWidth(Double.MAX_VALUE);
        cbVuelo.setConverter(new javafx.util.StringConverter<>(){
            @Override public String toString(Vuelo v){
                return v == null ? "" : v.getFecha() + " " + v.getHora() + " - " + v.getDestino().getNombre()
                        + " (" + v.cargaDisponible() + " kg libres)";
            }
            @Override public Vuelo fromString(String s){ return null; }
        });

        cbMedioPago.setPromptText("Seleccione");
        cbMedioPago.setItems(FXCollections.observableArrayList(ControladorAerolinea.MEDIOS_PAGO));

        txtPeso.setPrefWidth(100);
        txtPeso.setMaxWidth(100);

        txtPrecioFinal.setEditable(false);
        txtDescuento.setEditable(false);
        txtFechaEntrega.setEditable(false);
        txtPrecioFinal.setDisable(true);
        txtDescuento.setDisable(true);
        txtFechaEntrega.setDisable(true);

        GridPane datos = new GridPane();
        datos.setHgap(20);
        datos.setVgap(6);
        ColumnConstraints c = new ColumnConstraints();
        c.setHgrow(Priority.ALWAYS);
        datos.getColumnConstraints().addAll(c, c);
        datos.add(new Label("Cliente"), 0, 0);
        datos.add(new Label("Vuelo (destino)"), 1, 0);
        datos.add(cbCliente, 0, 1);
        datos.add(cbVuelo, 1, 1);
        datos.add(new Label("Peso (kg)"), 0, 2);
        datos.add(txtPeso, 0, 3);
        datos.add(new Label("Medio de pago"), 1, 2);
        datos.add(cbMedioPago, 1, 3);

        Label tituloPrecio = new Label("Precio y entrega");
        tituloPrecio.setFont(Font.font(null, FontWeight.BOLD, 16));

        GridPane precio = new GridPane();
        precio.setHgap(20);
        precio.setVgap(6);
        precio.add(new Label("Precio final"), 0, 0);
        precio.add(new Label("Descuento"), 1, 0);
        precio.add(new Label("Fecha de entrega"), 2, 0);
        precio.add(txtPrecioFinal, 0, 1);
        precio.add(txtDescuento, 1, 1);
        precio.add(txtFechaEntrega, 2, 1);

        HBox botones = new HBox(12, btnCalcular, btnRegistrar, btnModificar, btnEliminar, btnLimpiar);

        Label tituloTabla = new Label("Encomiendas registradas");
        tituloTabla.setFont(Font.font(null, FontWeight.BOLD, 16));

        // las columnas se arman igual que en la tabla de vuelos
        TableColumn<Encomienda, String> colCliente = new TableColumn<>("Cliente");
        colCliente.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCliente().getNombre()));
        colCliente.setPrefWidth(180);

        TableColumn<Encomienda, String> colDestino = new TableColumn<>("Destino");
        colDestino.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getDestino().getNombre()));
        colDestino.setPrefWidth(130);

        TableColumn<Encomienda, String> colPeso = new TableColumn<>("Peso (kg)");
        colPeso.setCellValueFactory(fila -> new SimpleStringProperty(String.valueOf(fila.getValue().getPesoKg())));
        colPeso.setPrefWidth(80);

        TableColumn<Encomienda, String> colFecha = new TableColumn<>("Fecha de entrega");
        colFecha.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getFechaEntrega()));
        colFecha.setPrefWidth(120);

        TableColumn<Encomienda, String> colPrecio = new TableColumn<>("Precio final");
        colPrecio.setCellValueFactory(fila -> new SimpleStringProperty("$" + fila.getValue().getPrecioFinal()));
        colPrecio.setPrefWidth(100);

        tabla.getColumns().addAll(colCliente, colDestino, colPeso, colFecha, colPrecio);
        tabla.setPrefHeight(150);
        VBox.setVgrow(tabla, Priority.ALWAYS);

        getChildren().addAll(titulo, datos, new Separator(), tituloPrecio, precio, botones,
                new Separator(), tituloTabla, tabla);
    }

    private void conectarEventos(){
        // si cambia algo del formulario hay que volver a calcular el precio
        cbCliente.valueProperty().addListener((o, a, b) -> invalidarCalculo());
        cbVuelo.valueProperty().addListener((o, a, b) -> invalidarCalculo());
        txtPeso.textProperty().addListener((o, a, b) -> invalidarCalculo());

        btnCalcular.setOnAction(e -> calcularPrecio());
        btnRegistrar.setOnAction(e -> registrarEncomienda());
        btnModificar.setOnAction(e -> modificarEncomienda());
        btnEliminar.setOnAction(e -> eliminarEncomienda());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> mostrarSeleccionada(b));
    }

    private void invalidarCalculo(){
        txtPrecioFinal.clear();
        txtDescuento.clear();
        txtFechaEntrega.clear();
        btnRegistrar.setDisable(true);
    }

    private String textoDescuento(Encomienda encomienda){
        return encomienda.getDescuento() == 0 ? "Sin descuento" : encomienda.getDescuento() + "%";
    }

    private void mostrarSeleccionada(Encomienda encomienda){
        if (encomienda == null) return;

        cbCliente.setValue(encomienda.getCliente());
        cbVuelo.setValue(encomienda.getVuelo());
        txtPeso.setText(String.valueOf(encomienda.getPesoKg()));

        // los precios van despues porque al cambiar los datos se borran solos
        txtPrecioFinal.setText("$" + encomienda.getPrecioFinal());
        txtDescuento.setText(textoDescuento(encomienda));
        txtFechaEntrega.setText(encomienda.getFechaEntrega());

        // al modificar solo se puede cambiar el peso, el cliente y el vuelo quedan fijos
        cbCliente.setDisable(true);
        cbVuelo.setDisable(true);
        // el medio de pago solo se elige al registrar el envio
        cbMedioPago.setValue(null);
        cbMedioPago.setDisable(true);
    }

    private boolean pesoValido(){
        double peso;
        try {
            peso = Double.parseDouble(txtPeso.getText().trim());
        } catch (NumberFormatException ex){
            aviso("El peso debe ser un número (con punto si tiene decimales).");
            return false;
        }
        if (peso <= 0){
            aviso("El peso debe ser mayor que 0.");
            return false;
        }
        return true;
    }

    private boolean validarDatos(){
        if (cbCliente.getValue() == null){ aviso("Seleccione un cliente."); return false; }
        if (cbVuelo.getValue() == null)   { aviso("Seleccione un vuelo.");   return false; }
        return pesoValido();
    }

    private void calcularPrecio(){
        if (!validarDatos()) return;

        double peso = Double.parseDouble(txtPeso.getText().trim());

        // el controlador arma la encomienda con su descuento pero no la guarda
        Encomienda prueba = controlador.cotizarEncomienda(cbCliente.getValue(), cbVuelo.getValue(), peso);

        txtPrecioFinal.setText("$" + prueba.getPrecioFinal());
        txtDescuento.setText(textoDescuento(prueba));
        txtFechaEntrega.setText(prueba.getFechaEntrega());
        btnRegistrar.setDisable(false);
    }

    private void registrarEncomienda(){
        if (tabla.getSelectionModel().getSelectedItem() != null){
            aviso("Hay una encomienda seleccionada, presione Limpiar para registrar una nueva.");
            return;
        }
        if (!validarDatos()) return;
        if (cbMedioPago.getValue() == null){ aviso("Seleccione un medio de pago."); return; }

        Cliente cliente = cbCliente.getValue();
        Vuelo vuelo = cbVuelo.getValue();
        String medioPago = cbMedioPago.getValue();
        double peso = Double.parseDouble(txtPeso.getText().trim());

        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Confirmar encomienda");
        conf.setHeaderText("Envío a " + vuelo.getDestino().getNombre() + ", " + peso + " kg");
        conf.setContentText("Total a pagar: " + txtPrecioFinal.getText() + " (" + medioPago + ")"
                + "\n¿Confirma el envío?");
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        Encomienda encomienda = controlador.enviarEncomienda(cliente, vuelo, peso, medioPago);
        if (encomienda == null){
            aviso("El vuelo no tiene capacidad para ese peso. Disponible: " + vuelo.cargaDisponible() + " kg.");
            return;
        }

        new Alert(Alert.AlertType.INFORMATION,
                "Encomienda registrada.\nTotal $" + encomienda.getPrecioFinal()).showAndWait();
        actualizarDatos();
        limpiarFormulario();
    }

    private void modificarEncomienda(){
        Encomienda seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null){
            aviso("Seleccione una encomienda de la tabla.");
            return;
        }
        if (!pesoValido()) return;

        double peso = Double.parseDouble(txtPeso.getText().trim());
        if (!controlador.modificarPesoEncomienda(seleccionada, peso)){
            aviso("El vuelo no tiene capacidad para ese nuevo peso.");
            return;
        }

        actualizarDatos();
        limpiarFormulario();
        new Alert(Alert.AlertType.INFORMATION, "Encomienda modificada.").showAndWait();
    }

    private void eliminarEncomienda(){
        Encomienda seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null){
            aviso("Seleccione una encomienda de la tabla.");
            return;
        }

        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Eliminar encomienda");
        conf.setHeaderText("Encomienda de " + seleccionada.getCliente().getNombre()
                + " a " + seleccionada.getDestino().getNombre());
        conf.setContentText("¿Confirma que desea eliminarla?");
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        controlador.eliminarEncomienda(seleccionada);
        actualizarDatos();
        limpiarFormulario();
    }

    // vuelvo a cargar la tabla y los vuelos para que se vea la carga libre al dia
    private void actualizarDatos(){
        tabla.setItems(FXCollections.observableArrayList(controlador.getEncomiendas()));
        cbVuelo.setItems(FXCollections.observableArrayList(controlador.getVuelos()));
    }

    private void limpiarFormulario(){
        tabla.getSelectionModel().clearSelection();
        cbCliente.getSelectionModel().clearSelection();
        cbVuelo.getSelectionModel().clearSelection();
        txtPeso.clear();
        cbCliente.setDisable(false);
        cbVuelo.setDisable(false);
        cbMedioPago.setValue(null);
        cbMedioPago.setDisable(false);
        invalidarCalculo();
    }

    private void aviso(String mensaje){
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}
