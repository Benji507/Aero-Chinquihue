package vista;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import clases.*;
import controlador.ControladorAerolinea;

/**
 * Pantalla "Pasajes - Reserva de pasajes" (según mockup).
 *
 * Integrantes del equipo: (completar nombres aquí)
 *
 * Eventos:
 *  1. Cambiar cliente / vuelo / asiento -> invalida el cálculo anterior.
 *  2. "Calcular precio"   -> valida y muestra Precio final y Descuento.
 *  3. "Registrar reserva" -> confirma, llama al controlador y limpia el formulario.
 */
public class PasajeView extends VBox {

    private final ControladorAerolinea controlador;

    private final ComboBox<Cliente> cbCliente = new ComboBox<>();
    private final ComboBox<Vuelo> cbVuelo = new ComboBox<>();
    private final TextField txtAsiento = new TextField();
    private final TextField txtPrecioFinal = new TextField();
    private final TextField txtDescuento = new TextField();
    private final Button btnCalcular = new Button("Calcular precio");
    private final Button btnRegistrar = new Button("Registrar reserva");

    public PasajeView(ControladorAerolinea controlador) {
        this.controlador = controlador;
        construirUI();
        conectarEventos();
        limpiarFormulario();
    }

    // ------------------------------------------------------------------ UI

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

        HBox botones = new HBox(12, btnCalcular, btnRegistrar);

        getChildren().addAll(titulo, datos, new Separator(), tituloPrecio, precio, botones);
    }

    // ------------------------------------------------------------- Eventos

    private void conectarEventos() {
        cbCliente.valueProperty().addListener((o, a, b) -> invalidarCalculo());
        cbVuelo.valueProperty().addListener((o, a, b) -> invalidarCalculo());
        txtAsiento.textProperty().addListener((o, a, b) -> invalidarCalculo());

        btnCalcular.setOnAction(e -> calcularPrecio());
        btnRegistrar.setOnAction(e -> registrarReserva());
    }

    private void invalidarCalculo() {
        txtPrecioFinal.clear();
        txtDescuento.clear();
        btnRegistrar.setDisable(true);
    }

    /** Valida el formulario. Devuelve el Asiento elegido o null (ya avisó al usuario). */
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
    }

    // ------------------------------------------------------------- Helpers

    private void limpiarFormulario() {
        cbCliente.getSelectionModel().clearSelection();
        cbVuelo.getSelectionModel().clearSelection();
        txtAsiento.clear();
        invalidarCalculo();
    }

    private void aviso(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}
