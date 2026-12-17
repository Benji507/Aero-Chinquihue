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

// PasajeView es la vista que permite al usuario registrar, modificar y eliminar pasajes
// Calcular precio + registrar reserva

public class PasajeView extends VBox {

    // Controlador al que la vista le pide las operaciones y los datos
    private final ControladorAerolinea controlador;

    
    private final ComboBox<Cliente> cbCliente = new ComboBox<>();   // lista de clientes
    private final ComboBox<Vuelo> cbVuelo = new ComboBox<>();       // lista de vuelos
    private final TextField txtAsiento = new TextField();           // numero de asiento
    private final TextField txtPrecioFinal = new TextField();       // resultado del cálculo
    private final TextField txtDescuento = new TextField();         // descuento aplicado
    private final CheckBox chkEmergencia = new CheckBox("Personal de emergencias (pasaje liberado)");
    private final TextField txtDescEspecial = new TextField();      // descuento especial en %, solo el gerente

    // Botones 
    private final Button btnCalcular = new Button("Calcular precio");
    private final Button btnRegistrar = new Button("Registrar reserva");
    private final Button btnModificar = new Button("Modificar asiento");
    private final Button btnEliminar = new Button("Eliminar reserva");
    private final Button btnLimpiar = new Button("Limpiar");

    // Tabla que muestra todos los pasajes registrados
    private final TableView<Pasaje> tabla = new TableView<>();

    // Constructor que arma la interfaz y conecta los eventos
    public PasajeView(ControladorAerolinea controlador){
        this.controlador = controlador;
        construirUI();          // crea y ordena los componentes
        conectarEventos();      // asigna que hace cada boton
        actualizarTabla();      // arga los pasajes existentes en la tabla
        limpiarFormulario();    // estado inicial (campos vacíos, "Registrar" deshabilitado)
    }

    // Vista de las ventanas de la app

    private void construirUI(){
        // Espacio entre elementos y margen interior del panel
        setSpacing(10);
        setPadding(new Insets(16));

        Label titulo = new Label("Datos del pasaje");
        titulo.setFont(Font.font(null, FontWeight.BOLD, 16));

        // ComboBox de clientes, se llena con la lista que devuelve el controlador

        cbCliente.setPromptText("Seleccione un cliente");
        cbCliente.setMaxWidth(Double.MAX_VALUE);   // ocupa todo el ancho disponible
        cbCliente.setItems(FXCollections.observableArrayList(controlador.getClientes()));

        // ComboBox de vuelos, se llena con la lista que devuelve el controlador
        cbVuelo.setPromptText("Seleccione un vuelo");
        cbVuelo.setMaxWidth(Double.MAX_VALUE);
        cbVuelo.setItems(FXCollections.observableArrayList(controlador.getVuelos()));
        // Se define las fecha, horas y destino
        cbVuelo.setConverter(new javafx.util.StringConverter<>(){
            @Override public String toString(Vuelo v){
                return v == null ? "" : v.getFecha() + " " + v.getHora() + " - " + v.getDestino().getNombre()
                        + " (" + v.asientosDisponibles() + " libres)";
            }
            // No se necesita convertir de texto a Vuelo porque el usuario no escribe en este combo
            @Override public Vuelo fromString(String s){ return null; }
        });

        // El asiento es un numero entero, se limita al avion del vuelo 1 a cantidad de asientos
        txtAsiento.setPrefWidth(100);
        txtAsiento.setMaxWidth(100);

        // Se muestra el precio final y el descuento
        txtPrecioFinal.setEditable(false);
        txtDescuento.setEditable(false);
        txtPrecioFinal.setDisable(true);
        txtDescuento.setDisable(true);

        // GridPane permite organizar los componentes en filas y columnas
        GridPane datos = new GridPane();
        datos.setHgap(20);   // Horizontal
        datos.setVgap(6);    // Vertical
        ColumnConstraints c = new ColumnConstraints();
        c.setHgrow(Priority.ALWAYS);                    // las columnas son horizontales
        datos.getColumnConstraints().addAll(c, c);
        // Se agrega los componentes del pasaje al GridPane
        datos.add(new Label("Cliente"), 0, 0);
        datos.add(new Label("Vuelo"), 1, 0);
        datos.add(cbCliente, 0, 1);
        datos.add(cbVuelo, 1, 1);
        datos.add(new Label("Asiento"), 0, 2);
        datos.add(txtAsiento, 0, 3);

        // El pasaje liberado solo se puede marcar cuando el gerente activo el estado de emergencia
        // si no hay emergencia la casilla no se muestra (ni al asistente ni al gerente)
        boolean emergencia = controlador.isEstadoEmergencia();
        chkEmergencia.setVisible(emergencia);
        chkEmergencia.setManaged(emergencia);
        datos.add(chkEmergencia, 1, 3);

        // El descuento especial solo aparece si inicio sesion el gerente
        if (controlador.esGerente()){
            txtDescEspecial.setPromptText("0 a 100");
            txtDescEspecial.setPrefWidth(100);
            txtDescEspecial.setMaxWidth(100);
            datos.add(new Label("Descuento especial (%)"), 0, 4);
            datos.add(txtDescEspecial, 0, 5);
        }

        // Precio y descuento
        Label tituloPrecio = new Label("Precio");
        tituloPrecio.setFont(Font.font(null, FontWeight.BOLD, 16));

        GridPane precio = new GridPane();
        precio.setHgap(20);
        precio.setVgap(6);
        precio.add(new Label("Precio final"), 0, 0);
        precio.add(new Label("Descuento"), 1, 0);
        precio.add(txtPrecioFinal, 0, 1);
        precio.add(txtDescuento, 1, 1);

        // Fila de botones y espacio entre ellos
        HBox botones = new HBox(12, btnCalcular, btnRegistrar, btnModificar, btnEliminar, btnLimpiar);

        // Tabla de los pasajes registrados
        Label tituloTabla = new Label("Pasajes registrados");
        tituloTabla.setFont(Font.font(null, FontWeight.BOLD, 16));

        // se arma igual que en vuelos y encomiendas
        // Cada columna recibe una funcion (cellValueFactory) que indica
        // que texto mostrar para cada Pasaje (fila).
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

        tabla.getColumns().add(colCliente);
        tabla.getColumns().add(colVuelo);
        tabla.getColumns().add(colAsiento);
        tabla.getColumns().add(colPrecio);
        tabla.setPrefHeight(120);
        VBox.setVgrow(tabla, Priority.ALWAYS);   // la tabla se estira para ocupar el espacio libre

        // Se agregan todos los bloques al panel, en orden de arriba hacia abajo
        getChildren().addAll(titulo, datos, new Separator(), tituloPrecio, precio, botones,
                new Separator(), tituloTabla, tabla);
    }


    // Conecta los eventos de los botones y combos a sus acciones correspondientes

    private void conectarEventos(){
        cbCliente.valueProperty().addListener((o, a, b) -> invalidarCalculo());
        cbVuelo.valueProperty().addListener((o, a, b) -> invalidarCalculo());
        txtAsiento.textProperty().addListener((o, a, b) -> invalidarCalculo());
        chkEmergencia.selectedProperty().addListener((o, a, b) -> invalidarCalculo());
        txtDescEspecial.textProperty().addListener((o, a, b) -> invalidarCalculo());

        // Acciones de los botones
        btnCalcular.setOnAction(e -> calcularPrecio());
        btnRegistrar.setOnAction(e -> registrarReserva());
        btnModificar.setOnAction(e -> modificarAsiento());
        btnEliminar.setOnAction(e -> eliminarReserva());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        // cuando elijo una fila los datos pasan al formulario
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> mostrarSeleccionado(b));
    }

    private void invalidarCalculo(){
        txtPrecioFinal.clear();
        txtDescuento.clear();
        btnRegistrar.setDisable(true);
    }

    // Valida que los datos de pasaje sean correctos y devuelve el asiento correspondiente o null
    private Asiento validarDatos(){
        Cliente cliente = cbCliente.getValue();
        Vuelo vuelo = cbVuelo.getValue();

        if (cliente == null){ aviso("Seleccione un cliente."); return null; }
        if (vuelo == null)   { aviso("Seleccione un vuelo.");   return null; }

        // Convertir el texto del asiento a número
        int numero;
        try {
            numero = Integer.parseInt(txtAsiento.getText().trim());
        } catch (NumberFormatException ex){
            aviso("El asiento debe ser un número entero.");
            return null;
        }

        // Buscar el asiento dentro del vuelo devuelve null si no existe
        Asiento asiento = vuelo.buscarAsiento(numero);
        if (asiento == null){
            aviso("El asiento " + numero + " no existe. Este avión tiene del 1 al "
                    + vuelo.getAsientos().size() + ".");
            return null;
        }
        if (asiento.estaOcupado()){
            aviso("El asiento " + numero + " ya está ocupado.");
            return null;
        }
        return asiento;
    }

    // Arma el descuento segun lo marcado en el formulario devuelve null si el descuento especial no es valido
    private Descuento descuentoElegido(Cliente cliente){
        double porcentaje = 0;
        String texto = txtDescEspecial.getText().trim();
        if (!texto.isEmpty()){
            try {
                porcentaje = Double.parseDouble(texto.replace(',', '.'));
            } catch (NumberFormatException ex){
                aviso("El descuento especial debe ser un número.");
                return null;
            }
            if (porcentaje < 0 || porcentaje > 100){
                aviso("El descuento especial debe estar entre 0 y 100.");
                return null;
            }
        }
        return controlador.elegirDescuento(cliente, chkEmergencia.isSelected(), porcentaje);
    }

    // Calcula el precio final del pasaje segun el cliente, vuelo y asiento seleccionados
    private void calcularPrecio(){
        Asiento asiento = validarDatos();
        if (asiento == null) return;

        Cliente cliente = cbCliente.getValue();
        Vuelo vuelo = cbVuelo.getValue();

        // El controlador elige el descuento: especial del gerente, emergencia, frecuente o ninguno
        Descuento descuento = descuentoElegido(cliente);
        if (descuento == null) return;
        // Pasaje temporal usado solo para obtener el precio final
        Pasaje vista = new Pasaje(cliente, vuelo, asiento, descuento);

        int base = vuelo.getDestino().getPrecioPasaje();   // Precio sin descuento
        int total = vista.getPrecioFinal();                // Precio con descuento

        txtPrecioFinal.setText("$" + total);
        // Si el precio no cambio, no hubo descuento
        txtDescuento.setText(base == total ? "Sin descuento" : "-$" + (base - total));
        btnRegistrar.setDisable(false);
    }

    // Registra la reserva del pasaje en el controlador
    private void registrarReserva(){
        // Si hay una fila seleccionada, el formulario está en modo modificar
        // no se permite registrar hasta limpiar para evitar duplicar un pasaje
        if (tabla.getSelectionModel().getSelectedItem() != null){
            aviso("Hay un pasaje seleccionado, presione Limpiar para registrar uno nuevo.");
            return;
        }
        Asiento asiento = validarDatos();
        if (asiento == null) return;

        Cliente cliente = cbCliente.getValue();
        Vuelo vuelo = cbVuelo.getValue();
        Descuento descuento = descuentoElegido(cliente);
        if (descuento == null) return;

        // Ventana de confirmacion con el resumen de la reserva
        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Confirmar reserva");
        conf.setHeaderText("Vuelo a " + vuelo.getDestino().getNombre() + ", asiento " + asiento.getNumero());
        conf.setContentText("Total a pagar: " + txtPrecioFinal.getText() + "\n¿Confirma la reserva?");
        // Si el usuario no presiona OK, se cancela todo
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        // El controlador es quien realmente reserva el asiento y guarda el pasaje
        Pasaje pasaje = controlador.reservarPasaje(cliente, vuelo, asiento.getNumero(), descuento);
        if (pasaje == null){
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

    // Muestra los datos del pasaje seleccionado en la tabla
    private void mostrarSeleccionado(Pasaje pasaje){
        if (pasaje == null) return;

        cbCliente.setValue(pasaje.getCliente());
        cbVuelo.setValue(pasaje.getVuelo());
        txtAsiento.setText(String.valueOf(pasaje.getAsiento().getNumero()));

        // el precio va despues porque al cambiar los datos de arriba se borra solo
        int base = pasaje.getVuelo().getDestino().getPrecioPasaje();
        int total = pasaje.getPrecioFinal();
        txtPrecioFinal.setText("$" + total);
        txtDescuento.setText(base == total ? "Sin descuento" : "-$" + (base - total));

        // Al modificar solo se puede cambiar el asiento, el cliente y el vuelo quedan fijos
        cbCliente.setDisable(true);
        cbVuelo.setDisable(true);
    }

    // Boton de modificar asiento, valida el nuevo asiento y llama al controlador para hacer el cambio
    private void modificarAsiento(){
        Pasaje seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            aviso("Seleccione un pasaje de la tabla.");
            return;
        }

        // Validar que el nuevo asiento sea un numero
        int numero;
        try {
            numero = Integer.parseInt(txtAsiento.getText().trim());
        } catch (NumberFormatException ex){
            aviso("El asiento debe ser un número entero.");
            return;
        }
        // No puede ser el mismo asiento que ya tenia
        if (numero == seleccionado.getAsiento().getNumero()){
            aviso("Ese ya es el asiento del pasaje, escriba otro.");
            return;
        }

        // El controlador hace la validacion de que el asiento exista y este libre
        if (!controlador.cambiarAsiento(seleccionado, numero)){
            aviso("El asiento " + numero + " no existe o ya está ocupado.");
            return;
        }

        new Alert(Alert.AlertType.INFORMATION, "Asiento modificado.").showAndWait();
        actualizarTabla();
        limpiarFormulario();
    }

    // Boton de eliminar reserva
    private void eliminarReserva(){
        Pasaje seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            aviso("Seleccione un pasaje de la tabla.");
            return;
        }

        // Confirmacion antes de borrar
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

    // Actualiza la tabla con los pasajes que devuelve el controlador
    private void actualizarTabla(){
        tabla.setItems(FXCollections.observableArrayList(controlador.getPasajes()));
    }

    // Limpia el los datos y deja la vista lista para registrar un nuevo pasaje
    private void limpiarFormulario(){
        tabla.getSelectionModel().clearSelection();
        cbCliente.getSelectionModel().clearSelection();
        cbVuelo.getSelectionModel().clearSelection();
        txtAsiento.clear();
        chkEmergencia.setSelected(false);
        txtDescEspecial.clear();
        // Se reactivan los combos que mostrarSeleccionado() había bloqueado
        cbCliente.setDisable(false);
        cbVuelo.setDisable(false);
        invalidarCalculo();
    }

    // Muestra un mensaje de advertencia en una ventana modal
    private void aviso(String mensaje){
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}