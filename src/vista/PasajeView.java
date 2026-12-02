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

public class PasajeView extends VBox {

    private final ControladorAerolinea controlador;

    private final ComboBox<Cliente> cbCliente = new ComboBox<>();
    private final ComboBox<Vuelo> cbVuelo = new ComboBox<>();
    private final TextField txtAsiento = new TextField();
    private final TextField txtPrecioFinal = new TextField();
    private final TextField txtDescuento = new TextField();
    private final Button btnCalcular = new Button("Calcular precio");
    private final Button btnRegistrar = new Button("Registrar reserva");
    private final Button btnModificar = new Button("Modificar asiento");
    private final Button btnEliminar = new Button("Eliminar reserva");
    private final Button btnLimpiar = new Button("Limpiar");

    private final TableView<Pasaje> tabla = new TableView<>();

    public PasajeView(ControladorAerolinea controlador) {
        this.controlador = controlador;
        construirUI();
        conectarEventos();
        actualizarTabla();
        limpiarFormulario();
    }

    private void construirUI() {
        setSpacing(10);
        setPadding(new Insets(16));

        Label titulo = new Label("Datos del pasaje");
        titulo.setFont(Font.font(null, FontWeight.BOLD, 16));

        cbCliente.setPromptText("Seleccione un cliente");
        cbCliente.setMaxWidth(Double.MAX_VALUE);
        cbCliente.setItems(FXCollections.observableArrayList(controlador.getClientes()));

        cbVuelo.setPromptText("Seleccione un vuelo");
        cbVuelo.setMaxWidth(Double.MAX_VALUE);
        cbVuelo.setItems(FXCollections.observableArrayList(controlador.getVuelos()));
        cbVuelo.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Vuelo v) {
                return v == null ? "" : v.getFecha() + " " + v.getHora() + " - " + v.getDestino().getNombre()
                        + " (" + v.asientosDisponibles() + " libres)";
            }
            @Override public Vuelo fromString(String s) { return null; }
        });

        txtAsiento.setPrefWidth(100);
        txtAsiento.setMaxWidth(100);

        txtPrecioFinal.setEditable(false);
        txtDescuento.setEditable(false);
        txtPrecioFinal.setDisable(true);
        txtDescuento.setDisable(true);

        GridPane datos = new GridPane();
        datos.setHgap(20);
        datos.setVgap(6);
        ColumnConstraints c = new ColumnConstraints();
        c.setHgrow(Priority.ALWAYS);
        datos.getColumnConstraints().addAll(c, c);
        datos.add(new Label("Cliente"), 0, 0);
        datos.add(new Label("Vuelo"), 1, 0);
        datos.add(cbCliente, 0, 1);
        datos.add(cbVuelo, 1, 1);
        datos.add(new Label("Asiento"), 0, 2);
        datos.add(txtAsiento, 0, 3);

        Label tituloPrecio = new Label("Precio");
        tituloPrecio.setFont(Font.font(null, FontWeight.BOLD, 16));

        GridPane precio = new GridPane();
        precio.setHgap(20);
        precio.setVgap(6);
        precio.add(new Label("Precio final"), 0, 0);
        precio.add(new Label("Descuento"), 1, 0);
        precio.add(txtPrecioFinal, 0, 1);
        precio.add(txtDescuento, 1, 1);

        HBox botones = new HBox(12, btnCalcular, btnRegistrar, btnModificar, btnEliminar, btnLimpiar);

        Label tituloTabla = new Label("Pasajes registrados");
        tituloTabla.setFont(Font.font(null, FontWeight.BOLD, 16));

        // se arma igual que en vuelos y encomiendas
        TableColumn<Pasaje, String> colCliente = new TableColumn<>("Cliente");
        colCliente.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCliente().getNombre()));
        colCliente.setPrefWidth(180);

        TableColumn<Pasaje, String> colVuelo = new TableColumn<>("Vuelo");
        colVuelo.setCellValueFactory(fila -> new SimpleStringProperty(
                fila.getValue().getVuelo().getFecha() + " " + fila.getValue().getVuelo().getHora()
                + " - " + fila.getValue().getVuelo().getDestino().getNombre()));
        colVuelo.setPrefWidth(250);

        TableColumn<Pasaje, String> colAsiento = new TableColumn<>("Asiento");
        colAsiento.setCellValueFactory(fila -> new SimpleStringProperty(
                String.valueOf(fila.getValue().getAsiento().getNumero())));
        colAsiento.setPrefWidth(80);

        TableColumn<Pasaje, String> colPrecio = new TableColumn<>("Precio final");
        colPrecio.setCellValueFactory(fila -> new SimpleStringProperty("$" + fila.getValue().getPrecioFinal()));
        colPrecio.setPrefWidth(100);

        tabla.getColumns().addAll(colCliente, colVuelo, colAsiento, colPrecio);
        tabla.setPrefHeight(120);
        VBox.setVgrow(tabla, Priority.ALWAYS);

        getChildren().addAll(titulo, datos, new Separator(), tituloPrecio, precio, botones,
                new Separator(), tituloTabla, tabla);
    }

    private void conectarEventos() {
        cbCliente.valueProperty().addListener((o, a, b) -> invalidarCalculo());
        cbVuelo.valueProperty().addListener((o, a, b) -> invalidarCalculo());
        txtAsiento.textProperty().addListener((o, a, b) -> invalidarCalculo());

        btnCalcular.setOnAction(e -> calcularPrecio());
        btnRegistrar.setOnAction(e -> registrarReserva());
        btnModificar.setOnAction(e -> modificarAsiento());
        btnEliminar.setOnAction(e -> eliminarReserva());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        // cuando elijo una fila los datos pasan al formulario
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> mostrarSeleccionado(b));
    }

    private void invalidarCalculo() {
        txtPrecioFinal.clear();
        txtDescuento.clear();
        btnRegistrar.setDisable(true);
    }

    private Asiento validarDatos() {
        Cliente cliente = cbCliente.getValue();
        Vuelo vuelo = cbVuelo.getValue();

        if (cliente == null) { aviso("Seleccione un cliente."); return null; }
        if (vuelo == null)   { aviso("Seleccione un vuelo.");   return null; }

        int numero;
        try {
            numero = Integer.parseInt(txtAsiento.getText().trim());
        } catch (NumberFormatException ex) {
            aviso("El asiento debe ser un número entero.");
            return null;
        }

        Asiento asiento = vuelo.buscarAsiento(numero);
        if (asiento == null) {
            aviso("El asiento " + numero + " no existe. Este avión tiene del 1 al "
                    + vuelo.getAsientos().size() + ".");
            return null;
        }
        if (asiento.estaOcupado()) {
            aviso("El asiento " + numero + " ya está ocupado.");
            return null;
        }
        return asiento;
    }

    private void calcularPrecio() {
        Asiento asiento = validarDatos();
        if (asiento == null) return;

        Cliente cliente = cbCliente.getValue();
        Vuelo vuelo = cbVuelo.getValue();

        // Pasaje solo calcula el precio; no reserva nada hasta llamar al controlador
        Descuento descuento = cliente.tieneDescuento() ? new DescuentoFrecuente() : new SinDescuento();
        Pasaje vista = new Pasaje(cliente, vuelo, asiento, descuento);

        int base = vuelo.getDestino().getPrecioPasaje();
        int total = vista.getPrecioFinal();

        txtPrecioFinal.setText("$" + total);
        txtDescuento.setText(base == total ? "Sin descuento" : "-$" + (base - total));
        btnRegistrar.setDisable(false);
    }

    private void registrarReserva() {
        if (tabla.getSelectionModel().getSelectedItem() != null) {
            aviso("Hay un pasaje seleccionado, presione Limpiar para registrar uno nuevo.");
            return;
        }
        Asiento asiento = validarDatos();   // revalida: pudo ocuparse mientras tanto
        if (asiento == null) return;

        Cliente cliente = cbCliente.getValue();
        Vuelo vuelo = cbVuelo.getValue();

        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Confirmar reserva");
        conf.setHeaderText("Vuelo a " + vuelo.getDestino().getNombre() + ", asiento " + asiento.getNumero());
        conf.setContentText("Total a pagar: " + txtPrecioFinal.getText() + "\n¿Confirma la reserva?");
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        Pasaje pasaje = controlador.reservarPasaje(cliente, vuelo, asiento.getNumero());
        if (pasaje == null) {
            aviso("No se pudo reservar el asiento. Intente con otro.");
            return;
        }

        new Alert(Alert.AlertType.INFORMATION,
                "Reserva registrada.\nAsiento " + asiento.getNumero()
                + " - Total $" + pasaje.getPrecioFinal()).showAndWait();
        limpiarFormulario();
        cbVuelo.setItems(FXCollections.observableArrayList(controlador.getVuelos())); // refresca cupos
        actualizarTabla();
    }

    private void mostrarSeleccionado(Pasaje pasaje) {
        if (pasaje == null) return;

        cbCliente.setValue(pasaje.getCliente());
        cbVuelo.setValue(pasaje.getVuelo());
        txtAsiento.setText(String.valueOf(pasaje.getAsiento().getNumero()));

        // el precio va despues porque al cambiar los datos de arriba se borra solo
        int base = pasaje.getVuelo().getDestino().getPrecioPasaje();
        int total = pasaje.getPrecioFinal();
        txtPrecioFinal.setText("$" + total);
        txtDescuento.setText(base == total ? "Sin descuento" : "-$" + (base - total));

        // al modificar solo se puede cambiar el asiento, el cliente y el vuelo quedan fijos
        cbCliente.setDisable(true);
        cbVuelo.setDisable(true);
    }

    private void modificarAsiento() {
        Pasaje seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            aviso("Seleccione un pasaje de la tabla.");
            return;
        }

        int numero;
        try {
            numero = Integer.parseInt(txtAsiento.getText().trim());
        } catch (NumberFormatException ex) {
            aviso("El asiento debe ser un número entero.");
            return;
        }
        if (numero == seleccionado.getAsiento().getNumero()) {
            aviso("Ese ya es el asiento del pasaje, escriba otro.");
            return;
        }

        if (!controlador.cambiarAsiento(seleccionado, numero)) {
            aviso("El asiento " + numero + " no existe o ya está ocupado.");
            return;
        }

        new Alert(Alert.AlertType.INFORMATION, "Asiento modificado.").showAndWait();
        actualizarTabla();
        limpiarFormulario();
    }

    private void eliminarReserva() {
        Pasaje seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            aviso("Seleccione un pasaje de la tabla.");
            return;
        }

        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Eliminar reserva");
        conf.setHeaderText("Pasaje de " + seleccionado.getCliente().getNombre()
                + " a " + seleccionado.getVuelo().getDestino().getNombre());
        conf.setContentText("Se libera el asiento " + seleccionado.getAsiento().getNumero() + ".\n¿Confirma que desea eliminarla?");
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        controlador.eliminarPasaje(seleccionado);
        actualizarTabla();
        limpiarFormulario();
        cbVuelo.setItems(FXCollections.observableArrayList(controlador.getVuelos())); // refresca cupos
    }

    // para que la tabla muestre los cambios
    private void actualizarTabla() {
        tabla.setItems(FXCollections.observableArrayList(controlador.getPasajes()));
    }

    private void limpiarFormulario() {
        tabla.getSelectionModel().clearSelection();
        cbCliente.getSelectionModel().clearSelection();
        cbVuelo.getSelectionModel().clearSelection();
        txtAsiento.clear();
        cbCliente.setDisable(false);
        cbVuelo.setDisable(false);
        invalidarCalculo();
    }

    private void aviso(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}
