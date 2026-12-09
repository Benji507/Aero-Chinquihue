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

// EncomiendaView es la vista que permite al usuario enviar, modificar y eliminar encomiendas
// Calcular precio segun el peso + registrar el envio con su medio de pago
public class EncomiendaView extends VBox {

    // Controlador al que la vista le pide las operaciones y los datos
    private final ControladorAerolinea controlador;

    // Campos del formulario
    private final ComboBox<Cliente> cbCliente = new ComboBox<>();
    private final ComboBox<Vuelo> cbVuelo = new ComboBox<>();
    private final ComboBox<String> cbMedioPago = new ComboBox<>();
    private final TextField txtPeso = new TextField();
    private final TextField txtPrecioFinal = new TextField();
    private final TextField txtDescuento = new TextField();
    private final TextField txtFechaEntrega = new TextField();

    // Botones
    private final Button btnCalcular = new Button("Calcular precio");
    private final Button btnRegistrar = new Button("Registrar encomienda");
    private final Button btnModificar = new Button("Modificar");
    private final Button btnEliminar = new Button("Eliminar");
    private final Button btnLimpiar = new Button("Limpiar");

    // Tabla que muestra todas las encomiendas registradas
    private final TableView<Encomienda> tabla = new TableView<>();

    // Constructor que arma la interfaz y conecta los eventos
    public EncomiendaView(ControladorAerolinea controlador){
        this.controlador = controlador;
        construirUI();   // crea y ordena los componentes
        conectarEventos();   // asigna que hace cada boton
        actualizarDatos();   // carga las encomiendas y los vuelos
        limpiarFormulario(); 
    }

    // Arma todos los componentes de la ventana
    private void construirUI(){
        // Espacio entre elementos y margen interior del panel
        setSpacing(10);
        setPadding(new Insets(16));

        Label titulo = new Label("Datos de la encomienda");
        titulo.setFont(Font.font(null, FontWeight.BOLD, 16));

        // ComboBox de clientes, se llena con la lista que devuelve el controlador
        cbCliente.setPromptText("Seleccione un cliente");
        cbCliente.setMaxWidth(Double.MAX_VALUE);   // ocupa todo el ancho disponible
        // observableArrayList convierte la lista normal en una que el ComboBox puede mostrar
        cbCliente.setItems(FXCollections.observableArrayList(controlador.getClientes()));

        // ComboBox de vuelos, muestra la fecha, hora, destino y los kg que quedan libres
        cbVuelo.setPromptText("Seleccione un vuelo");
        cbVuelo.setMaxWidth(Double.MAX_VALUE);
        // StringConverter define que texto se ve en el combo para cada Vuelo
        cbVuelo.setConverter(new javafx.util.StringConverter<>(){
            @Override public String toString(Vuelo v){
                return v == null ? "" : v.getFecha() + " " + v.getHora() + " - " + v.getDestino().getNombre()
                        + " (" + v.cargaDisponible() + " kg libres)";
            }

            @Override public Vuelo fromString(String s){ return null; }
        });

        // ComboBox del medio de pago, usa la lista MEDIOS_PAGO del controlador para que sea la misma en todas las pantallas
        cbMedioPago.setPromptText("Seleccione");
        cbMedioPago.setItems(FXCollections.observableArrayList(ControladorAerolinea.MEDIOS_PAGO));

        txtPeso.setPrefWidth(100);
        txtPeso.setMaxWidth(100);

        // Precio, descuento y fecha de entrega los calcula el sistema, el usuario no los escribe
        txtPrecioFinal.setEditable(false);
        txtDescuento.setEditable(false);
        txtFechaEntrega.setEditable(false);
        txtPrecioFinal.setDisable(true);
        txtDescuento.setDisable(true);
        txtFechaEntrega.setDisable(true);

        // GridPane permite organizar los componentes en filas y columnas
        GridPane datos = new GridPane();
        datos.setHgap(20);   // Horizontal
        datos.setVgap(6);   // Vertical
        // ColumnConstraints hace que las dos columnas se estiren por igual cuando se agranda la ventana
        ColumnConstraints c = new ColumnConstraints();
        c.setHgrow(Priority.ALWAYS);
        datos.getColumnConstraints().addAll(c, c);
        // Se agrega los componentes de la encomienda al GridPane componente, columna, fila
        datos.add(new Label("Cliente"), 0, 0);
        datos.add(new Label("Vuelo (destino)"), 1, 0);
        datos.add(cbCliente, 0, 1);
        datos.add(cbVuelo, 1, 1);
        datos.add(new Label("Peso (kg)"), 0, 2);
        datos.add(txtPeso, 0, 3);
        datos.add(new Label("Medio de pago"), 1, 2);
        datos.add(cbMedioPago, 1, 3);

        // Precio y entrega
        Label tituloPrecio = new Label("Precio y entrega");
        tituloPrecio.setFont(Font.font(null, FontWeight.BOLD, 16));

        // Otro GridPane para el precio final, el descuento y la fecha de entrega
        GridPane precio = new GridPane();
        precio.setHgap(20);
        precio.setVgap(6);
        precio.add(new Label("Precio final"), 0, 0);
        precio.add(new Label("Descuento"), 1, 0);
        precio.add(new Label("Fecha de entrega"), 2, 0);
        precio.add(txtPrecioFinal, 0, 1);
        precio.add(txtDescuento, 1, 1);
        precio.add(txtFechaEntrega, 2, 1);

        // Fila de botones y espacio entre ellos HBox los pone uno al lado del otro
        HBox botones = new HBox(12, btnCalcular, btnRegistrar, btnModificar, btnEliminar, btnLimpiar);

        // Tabla de las encomiendas registradas
        Label tituloTabla = new Label("Encomiendas registradas");
        tituloTabla.setFont(Font.font(null, FontWeight.BOLD, 16));

        // las columnas se arman igual que en la tabla de vuelos
        // Cada columna recibe una funcion (cellValueFactory) que indica
        // que texto mostrar para cada Encomienda (fila).
        // SimpleStringProperty envuelve el texto para que la tabla lo pueda mostrar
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

        // Se agregan las columnas a la tabla
        tabla.getColumns().add(colCliente);
        tabla.getColumns().add(colDestino);
        tabla.getColumns().add(colPeso);
        tabla.getColumns().add(colFecha);
        tabla.getColumns().add(colPrecio);
        tabla.setPrefHeight(150);
        VBox.setVgrow(tabla, Priority.ALWAYS);  

        // Se agregan todos los bloques al panel, en orden de arriba hacia abajo
        getChildren().addAll(titulo, datos, new Separator(), tituloPrecio, precio, botones,
                new Separator(), tituloTabla, tabla);
    }

    // Conecta los eventos de los botones y combos a sus acciones correspondientes
    private void conectarEventos(){
        // si cambia algo del formulario hay que volver a calcular el precio
        // addListener se ejecuta cada vez que cambia el valor del combo o del texto
        // (o = la propiedad, a = valor anterior, b = valor nuevo)
        cbCliente.valueProperty().addListener((o, a, b) -> invalidarCalculo());
        cbVuelo.valueProperty().addListener((o, a, b) -> invalidarCalculo());
        txtPeso.textProperty().addListener((o, a, b) -> invalidarCalculo());

        // Acciones de los botones, setOnAction ejecuta el metodo cuando se hace click
        btnCalcular.setOnAction(e -> calcularPrecio());
        btnRegistrar.setOnAction(e -> registrarEncomienda());
        btnModificar.setOnAction(e -> modificarEncomienda());
        btnEliminar.setOnAction(e -> eliminarEncomienda());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        // Cuando se selecciona una fila de la tabla sus datos pasan al formulario
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> mostrarSeleccionada(b));
    }

    // Borra el precio calculado y deshabilita Registrar, asi obliga a volver a calcular si cambia algun dato
    private void invalidarCalculo(){
        txtPrecioFinal.clear();
        txtDescuento.clear();
        txtFechaEntrega.clear();
        btnRegistrar.setDisable(true);
    }

    // Texto que se muestra en el campo descuento si es 0 dice Sin descuento

    private String textoDescuento(Encomienda encomienda){
        return encomienda.getDescuento() == 0 ? "Sin descuento" : encomienda.getDescuento() + "%";
    }

    // Muestra los datos de la encomienda seleccionada en la tabla
    private void mostrarSeleccionada(Encomienda encomienda){
        if (encomienda == null) return;   // si no hay nada seleccionado no hace nada

        cbCliente.setValue(encomienda.getCliente());
        cbVuelo.setValue(encomienda.getVuelo());
        txtPeso.setText(String.valueOf(encomienda.getPesoKg()));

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

    // Revisa que el peso sea un numero mayor que 0
    private boolean pesoValido(){
        double peso;
        try {
            // Si no es un numero lanza NumberFormatException y se avisa al usuario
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

    // Valida que haya cliente, vuelo y un peso correcto antes de calcular o registrar
    private boolean validarDatos(){
        if (cbCliente.getValue() == null){ aviso("Seleccione un cliente."); return false; }
        if (cbVuelo.getValue() == null)   { aviso("Seleccione un vuelo.");   return false; }
        return pesoValido();
    }

    // Calcula el precio final segun el peso y el destino del vuelo seleccionado
    private void calcularPrecio(){
        if (!validarDatos()) return;

        double peso = Double.parseDouble(txtPeso.getText().trim());

        // el controlador arma la encomienda con su descuento pero no la guarda
        // Encomienda temporal usada solo para obtener el precio, el descuento y la fecha de entrega
        Encomienda prueba = controlador.cotizarEncomienda(cbCliente.getValue(), cbVuelo.getValue(), peso);

        txtPrecioFinal.setText("$" + prueba.getPrecioFinal());
        txtDescuento.setText(textoDescuento(prueba));
        txtFechaEntrega.setText(prueba.getFechaEntrega());
        btnRegistrar.setDisable(false);  
    }

    // Registra el envio de la encomienda en el controlador
    private void registrarEncomienda(){
        // Si hay una fila seleccionada el formulario esta en modo modificar
        // no se permite registrar hasta limpiar para evitar duplicar una encomienda
        if (tabla.getSelectionModel().getSelectedItem() != null){
            aviso("Hay una encomienda seleccionada, presione Limpiar para registrar una nueva.");
            return;
        }
        if (!validarDatos()) return;
        // El medio de pago es obligatorio porque con eso se registra la venta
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
        // showAndWait espera a que el usuario responda
        // Si no presiona OK se cancela todo
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        // El controlador es quien reserva el peso en el vuelo, guarda la encomienda y registra la venta
        Encomienda encomienda = controlador.enviarEncomienda(cliente, vuelo, peso, medioPago);
        // Devuelve null si el peso no cabe en la carga disponible del vuelo
        if (encomienda == null){
            aviso("El vuelo no tiene capacidad para ese peso. Disponible: " + vuelo.cargaDisponible() + " kg.");
            return;
        }

        // Mensaje de que todo salio bien
        new Alert(Alert.AlertType.INFORMATION,
                "Encomienda registrada.\nTotal $" + encomienda.getPrecioFinal()).showAndWait();
        // Se actualiza la tabla y se deja el formulario limpio para el siguiente envio
        actualizarDatos();
        limpiarFormulario();
    }

    // Boton de modificar y solo se puede cambiar el peso
    private void modificarEncomienda(){
        Encomienda seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null){
            aviso("Seleccione una encomienda de la tabla.");
            return;
        }
        if (!pesoValido()) return;

        double peso = Double.parseDouble(txtPeso.getText().trim());
        // El controlador revisa que el nuevo peso quepa en el vuelo y recalcula el precio
        // Si no cabe deja todo como estaba y devuelve false
        if (!controlador.modificarPesoEncomienda(seleccionada, peso)){
            aviso("El vuelo no tiene capacidad para ese nuevo peso.");
            return;
        }

        actualizarDatos();
        limpiarFormulario();
        new Alert(Alert.AlertType.INFORMATION, "Encomienda modificada.").showAndWait();
    }

    // Boton de eliminar encomienda
    private void eliminarEncomienda(){
        Encomienda seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null){
            aviso("Seleccione una encomienda de la tabla.");
            return;
        }

        // Confirmacion antes de borrar
        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Eliminar encomienda");
        conf.setHeaderText("Encomienda de " + seleccionada.getCliente().getNombre()
                + " a " + seleccionada.getDestino().getNombre());
        conf.setContentText("¿Confirma que desea eliminarla?");
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        // El controlador la saca de la lista y libera el peso que ocupaba en el vuelo
        controlador.eliminarEncomienda(seleccionada);
        actualizarDatos();
        limpiarFormulario();
    }

    // vuelvo a cargar la tabla y los vuelos para que se vea la carga libre al dia
    private void actualizarDatos(){
        // setItems cambia lo que muestra la tabla por la lista actual del controlador
        tabla.setItems(FXCollections.observableArrayList(controlador.getEncomiendas()));
        tabla.refresh();   // fuerza a la tabla a redibujar precio y peso
        cbVuelo.setItems(FXCollections.observableArrayList(controlador.getVuelos()));
    }

    // Limpia los datos y deja la vista lista para registrar una nueva encomienda
    private void limpiarFormulario(){
        tabla.getSelectionModel().clearSelection();
        cbCliente.getSelectionModel().clearSelection();
        cbVuelo.getSelectionModel().clearSelection();
        txtPeso.clear();
        // Se reactivan los combos que mostrarSeleccionada() habia bloqueado
        cbCliente.setDisable(false);
        cbVuelo.setDisable(false);
        cbMedioPago.setValue(null);
        cbMedioPago.setDisable(false);
        invalidarCalculo();
    }

    // Muestra un mensaje de advertencia en una ventana modal
    private void aviso(String mensaje){
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}
