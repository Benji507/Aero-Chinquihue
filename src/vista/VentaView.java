package vista;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import clases.*;
import controlador.ControladorAerolinea;

// VentaView es la vista que permite consultar, registrar, modificar y eliminar ventas
// Tambien muestra el total de lo que se esta viendo y el resumen del dia para el gerente
public class VentaView extends VBox {

    // Controlador al que la vista le pide las operaciones y los datos
    private final ControladorAerolinea controlador;

    // Consulta por fecha y resumen del dia
    private final TextField txtFechaConsulta = new TextField();
    private final Button btnConsultar = new Button("Consultar");
    private final Button btnResumen = new Button("Resumen del día");
    private final Label lblResumen = new Label();
    // Solo el gerente puede ver el resumen del dia
    private final boolean esGerente;

    // Campos del formulario (ComboBox, TextField)
    private final ComboBox<String> cbServicio = new ComboBox<>();
    private final ComboBox<String> cbMedioPago = new ComboBox<>();
    private final TextField txtMonto = new TextField();

    // Botones
    private final Button btnRegistrar = new Button("Registrar venta");
    private final Button btnModificar = new Button("Modificar medio de pago");
    private final Button btnEliminar = new Button("Eliminar venta");
    private final Button btnLimpiar = new Button("Limpiar");

    // Tabla que muestra las ventas y label con el total de lo que se ve
    private final TableView<Venta> tabla = new TableView<>();
    private final Label lblTotal = new Label("Total: $0");

    // Este constructor deja el resumen visible y llama al de abajo
    public VentaView(ControladorAerolinea controlador){
        this(controlador, true);
    }
    // Constructor que arma la interfaz y conecta los eventos
    public VentaView(ControladorAerolinea controlador, boolean esGerente){
        this.controlador = controlador;
        this.esGerente = esGerente;
        construirUI();   // crea y ordena los componentes
        conectarEventos();   // asigna que hace cada boton
        actualizarTabla();   // carga las ventas existentes en la tabla
    }

    // Arma todos los componentes de la ventana
    private void construirUI(){
        // Espacio entre elementos y margen interior del panel
        setSpacing(10);
        setPadding(new Insets(16));

        Label tituloConsulta = new Label("Consulta de ventas");
        tituloConsulta.setFont(Font.font(null, FontWeight.BOLD, 16));

        // PromptText es el texto gris que se ve mientras el cuadro esta vacio
        txtFechaConsulta.setPromptText("aaaa-mm-dd");

        // GridPane permite organizar los componentes en filas y columnas
        GridPane consulta = new GridPane();
        consulta.setHgap(20);
        consulta.setVgap(6);
        // Se agrega los componentes de la consulta al GridPane componente, columnab, fila
        consulta.add(new Label("Fecha"), 0, 0);
        consulta.add(txtFechaConsulta, 0, 1);
        consulta.add(btnConsultar, 1, 1);
        consulta.add(btnResumen, 2, 1);

        // Si no es gerente el boton y el resumen se esconden
        // setVisible(false) lo oculta y setManaged(false) hace que ni ocupe espacio
        btnResumen.setVisible(esGerente);
        btnResumen.setManaged(esGerente);
        lblResumen.setVisible(esGerente);
        lblResumen.setManaged(esGerente);

        Label tituloTabla = new Label("Registro de ventas");
        tituloTabla.setFont(Font.font(null, FontWeight.BOLD, 16));

        // las columnas se arman igual que en las otras tablas
        // SimpleStringProperty envuelve el texto para que la tabla lo pueda mostrar
        TableColumn<Venta, String> colServicio = new TableColumn<>("Servicio");
        colServicio.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getServicio()));
        colServicio.setPrefWidth(150);

        TableColumn<Venta, String> colMedioPago = new TableColumn<>("Medio de pago");
        colMedioPago.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getMedioPago()));
        colMedioPago.setPrefWidth(160);

        TableColumn<Venta, String> colMonto = new TableColumn<>("Monto");
        colMonto.setCellValueFactory(fila -> new SimpleStringProperty("$" + fila.getValue().getMonto()));
        colMonto.setPrefWidth(120);

        TableColumn<Venta, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getFecha()));
        colFecha.setPrefWidth(120);

        // Se agregan las columnas a la tabla
        tabla.getColumns().add(colServicio);
        tabla.getColumns().add(colMedioPago);
        tabla.getColumns().add(colMonto);
        tabla.getColumns().add(colFecha);
        tabla.setPrefHeight(200);
        VBox.setVgrow(tabla, Priority.ALWAYS);   // la tabla se estira para ocupar el espacio libre

        Label tituloDatos = new Label("Datos de la venta");
        tituloDatos.setFont(Font.font(null, FontWeight.BOLD, 16));

        // Los servicios que se pueden vender son solo dos
        cbServicio.setPromptText("Seleccione");
        cbServicio.getItems().addAll("Pasaje", "Encomienda");

        cbMedioPago.setPromptText("Seleccione");
        cbMedioPago.getItems().add("Sin especificar");
        // El total va en negrita para que se note
        lblTotal.setFont(Font.font(null, FontWeight.BOLD, 13));

        cbMedioPago.getItems().addAll(ControladorAerolinea.MEDIOS_PAGO);

        // Otro GridPane para el formulario de la venta
        GridPane datos = new GridPane();
        datos.setHgap(20);
        datos.setVgap(6);
        datos.add(new Label("Servicio"), 0, 0);
        datos.add(new Label("Medio de pago"), 1, 0);
        datos.add(new Label("Monto"), 2, 0);
        datos.add(cbServicio, 0, 1);
        datos.add(cbMedioPago, 1, 1);
        datos.add(txtMonto, 2, 1);

        // Fila de botones y espacio entre ellos HBox los pone uno al lado del otro
        HBox botones = new HBox(12, btnRegistrar, btnModificar, btnEliminar, btnLimpiar);

        // Se agregan todos los bloques al panel, en orden de arriba hacia abajo
        getChildren().addAll(tituloConsulta, consulta, lblResumen, new Separator(), tituloTabla, lblTotal, tabla,
                new Separator(), tituloDatos, datos, botones);
    }

    // Conecta los eventos de los botones a sus acciones correspondientes
    // setOnAction ejecuta el metodo cuando se hace click en el boton
    private void conectarEventos(){
        btnConsultar.setOnAction(e -> consultar());
        btnResumen.setOnAction(e -> mostrarResumen());
        btnRegistrar.setOnAction(e -> registrarVenta());
        btnModificar.setOnAction(e -> modificarMedioPago());
        btnEliminar.setOnAction(e -> eliminarVenta());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        // cuando elijo una fila los datos pasan al formulario
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> mostrarSeleccionada(b));
    }

    // Muestra los datos de la venta seleccionada en la tabla
    private void mostrarSeleccionada(Venta venta){
        if (venta == null) return;   // si no hay nada seleccionado no hace nada

        cbServicio.setValue(venta.getServicio());
        cbMedioPago.setValue(venta.getMedioPago());
        txtMonto.setText(String.valueOf(venta.getMonto()));

        // al modificar solo se cambia el medio de pago
        cbServicio.setDisable(true);
        txtMonto.setDisable(true);
    }

    // Filtra la tabla por la fecha escrita, trim() saca los espacios
    private void consultar(){
        String fecha = txtFechaConsulta.getText().trim();

        // si dejo la fecha vacia muestra todas las ventas
        if (fecha.isEmpty()){
            actualizarTabla();
            return;
        }
        // Revisa que la fecha tenga
        if (!controlador.fechaValida(fecha)){
            aviso("La fecha debe tener el formato aaaa-mm-dd.");
            return;
        }
        // El controlador devuelve solo las ventas de esa fecha
        // setItems cambia lo que muestra la tabla y refresh() la vuelve a dibujar
        List<Venta> lista = controlador.ventasPorFecha(fecha);
        tabla.setItems(FXCollections.observableArrayList(lista));
        tabla.refresh();
        mostrarTotal(lista);
    }

    // resumen de la fecha escrita cantidad y total por servicio
    private void mostrarResumen(){
        String fecha = txtFechaConsulta.getText().trim();
        if (fecha.isEmpty()){
            fecha = java.time.LocalDate.now().toString();   // LocalDate.now() es la fecha de hoy
        } else if (!controlador.fechaValida(fecha)){
            aviso("La fecha debe tener el formato aaaa-mm-dd.");
            return;
        }

        // ResumenDiario trae la cantidad y el total de pasajes y encomiendas de ese dia
        ResumenDiario r = controlador.resumenDiario(fecha);
        lblResumen.setText("Resumen del " + r.getFecha() + ":  " + r.getCantidadVentas() + " ventas, total $" + r.getTotal()
                + "   |   Pasajes: " + r.getCantidadPasajes() + " ($" + r.getTotalPasajes() + ")"
                + "   |   Encomiendas: " + r.getCantidadEncomiendas() + " ($" + r.getTotalEncomiendas() + ")");
    }

    // Registra una venta nueva en el controlador
    private void registrarVenta(){
        // Si hay una fila seleccionada el formulario esta en modo modificar
        // no se permite registrar hasta limpiar para evitar duplicar una venta
        if (tabla.getSelectionModel().getSelectedItem() != null){
            aviso("Hay una venta seleccionada, presione Limpiar para registrar una nueva.");
            return;
        }
        if (cbServicio.getValue() == null){
            aviso("Seleccione un servicio.");
            return;
        }
        if (cbMedioPago.getValue() == null){
            aviso("Seleccione un medio de pago.");
            return;
        }

        // El monto tiene que ser un numero entero mayor que 0
        int monto;
        try {
            monto = Integer.parseInt(txtMonto.getText().trim()); 
        } catch (NumberFormatException ex){
            aviso("El monto debe ser un número entero.");
            return;
        }
        if (monto <= 0){
            aviso("El monto debe ser mayor que 0.");
            return;
        }

        // El controlador crea la venta con la fecha de hoy y la guarda
        controlador.registrarVenta(cbServicio.getValue(), cbMedioPago.getValue(), monto);
        limpiarFormulario();
        new Alert(Alert.AlertType.INFORMATION, "Venta registrada.").showAndWait();
    }

    // Boton de modificar de una venta solo se puede cambiar el medio de pago
    private void modificarMedioPago(){
        Venta seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null){
            aviso("Seleccione una venta de la tabla.");
            return;
        }
        if (cbMedioPago.getValue() == null){
            aviso("Seleccione un medio de pago.");
            return;
        }

        // Se cambia directo en la venta seleccionada
        seleccionada.setMedioPago(cbMedioPago.getValue());
        limpiarFormulario();
        new Alert(Alert.AlertType.INFORMATION, "Medio de pago modificado.").showAndWait();
    }

    // Boton de eliminar venta
    private void eliminarVenta(){
        Venta seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null){
            aviso("Seleccione una venta de la tabla.");
            return;
        }

        // showAndWait espera a que el usuario responda
        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Eliminar venta");
        conf.setHeaderText(seleccionada.getServicio() + " del " + seleccionada.getFecha()
                + " por $" + seleccionada.getMonto());
        conf.setContentText("¿Confirma que desea eliminarla?");
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        controlador.eliminarVenta(seleccionada);
        limpiarFormulario();
    }

    // suma los montos de la lista que se esta mostrando
    private void mostrarTotal(List<Venta> lista){
        int total = 0;
        for (Venta v : lista) total += v.getMonto();
        lblTotal.setText("Total: $" + total + "  (" + lista.size() + " ventas)");
    }

    // Muestra todas las ventas del controlador en la tabla y actualiza el total
    private void actualizarTabla(){
        tabla.setItems(FXCollections.observableArrayList(controlador.getVentas()));
        tabla.refresh();
        mostrarTotal(controlador.getVentas());
    }

    // Limpia los datos del formulario y de la consulta
    private void limpiarFormulario(){
        tabla.getSelectionModel().clearSelection();
        cbServicio.setValue(null);
        cbMedioPago.setValue(null);
        txtMonto.clear();
        txtFechaConsulta.clear();
        lblResumen.setText("");
        // Se reactivan los campos que mostrarSeleccionada()
        cbServicio.setDisable(false);
        txtMonto.setDisable(false);
        actualizarTabla();
    }

    // Muestra un mensaje de advertencia en una ventana modal
    private void aviso(String mensaje){
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}
