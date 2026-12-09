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

public class VentaView extends VBox {

    private final ControladorAerolinea controlador;

    private final TextField txtFechaConsulta = new TextField();
    private final Button btnConsultar = new Button("Consultar");
    private final Button btnResumen = new Button("Resumen del día");
    private final Label lblResumen = new Label();
    private final boolean esGerente;

    private final ComboBox<String> cbServicio = new ComboBox<>();
    private final ComboBox<String> cbMedioPago = new ComboBox<>();
    private final TextField txtMonto = new TextField();

    private final Button btnRegistrar = new Button("Registrar venta");
    private final Button btnModificar = new Button("Modificar medio de pago");
    private final Button btnEliminar = new Button("Eliminar venta");
    private final Button btnLimpiar = new Button("Limpiar");

    private final TableView<Venta> tabla = new TableView<>();

    // por ahora no hay login, asi que el resumen se muestra siempre
    public VentaView(ControladorAerolinea controlador){
        this(controlador, true);
    }

    // el resumen diario es solo para el Gerente: cuando exista el login, la ventana principal pasa el rol aqui
    public VentaView(ControladorAerolinea controlador, boolean esGerente){
        this.controlador = controlador;
        this.esGerente = esGerente;
        construirUI();
        conectarEventos();
        actualizarTabla();
    }

    private void construirUI(){
        setSpacing(10);
        setPadding(new Insets(16));

        Label tituloConsulta = new Label("Consulta de ventas");
        tituloConsulta.setFont(Font.font(null, FontWeight.BOLD, 16));

        txtFechaConsulta.setPromptText("aaaa-mm-dd");

        GridPane consulta = new GridPane();
        consulta.setHgap(20);
        consulta.setVgap(6);
        consulta.add(new Label("Fecha"), 0, 0);
        consulta.add(txtFechaConsulta, 0, 1);
        consulta.add(btnConsultar, 1, 1);
        consulta.add(btnResumen, 2, 1);

        btnResumen.setVisible(esGerente);
        btnResumen.setManaged(esGerente);
        lblResumen.setVisible(esGerente);
        lblResumen.setManaged(esGerente);

        Label tituloTabla = new Label("Registro de ventas");
        tituloTabla.setFont(Font.font(null, FontWeight.BOLD, 16));

        // las columnas se arman igual que en las otras tablas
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

        tabla.getColumns().addAll(colServicio, colMedioPago, colMonto, colFecha);
        tabla.setPrefHeight(200);
        VBox.setVgrow(tabla, Priority.ALWAYS);

        Label tituloDatos = new Label("Datos de la venta");
        tituloDatos.setFont(Font.font(null, FontWeight.BOLD, 16));

        cbServicio.setPromptText("Seleccione");
        cbServicio.getItems().addAll("Pasaje", "Encomienda");

        cbMedioPago.setPromptText("Seleccione");
        cbMedioPago.getItems().add("Sin especificar");
        cbMedioPago.getItems().addAll(ControladorAerolinea.MEDIOS_PAGO);

        GridPane datos = new GridPane();
        datos.setHgap(20);
        datos.setVgap(6);
        datos.add(new Label("Servicio"), 0, 0);
        datos.add(new Label("Medio de pago"), 1, 0);
        datos.add(new Label("Monto"), 2, 0);
        datos.add(cbServicio, 0, 1);
        datos.add(cbMedioPago, 1, 1);
        datos.add(txtMonto, 2, 1);

        HBox botones = new HBox(12, btnRegistrar, btnModificar, btnEliminar, btnLimpiar);

        getChildren().addAll(tituloConsulta, consulta, lblResumen, new Separator(), tituloTabla, tabla,
                new Separator(), tituloDatos, datos, botones);
    }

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

    private void mostrarSeleccionada(Venta venta){
        if (venta == null) return;

        cbServicio.setValue(venta.getServicio());
        cbMedioPago.setValue(venta.getMedioPago());
        txtMonto.setText(String.valueOf(venta.getMonto()));

        // al modificar solo se cambia el medio de pago
        cbServicio.setDisable(true);
        txtMonto.setDisable(true);
    }

    private void consultar(){
        String fecha = txtFechaConsulta.getText().trim();

        // si dejo la fecha vacia muestra todas las ventas
        if (fecha.isEmpty()){
            actualizarTabla();
            return;
        }
        if (!controlador.fechaValida(fecha)){
            aviso("La fecha debe tener el formato aaaa-mm-dd.");
            return;
        }
        tabla.setItems(FXCollections.observableArrayList(controlador.ventasPorFecha(fecha)));
    }

    // resumen de la fecha escrita (si esta vacia, el de hoy): cantidad y total por servicio
    private void mostrarResumen(){
        String fecha = txtFechaConsulta.getText().trim();
        if (fecha.isEmpty()){
            fecha = java.time.LocalDate.now().toString();
        } else if (!controlador.fechaValida(fecha)){
            aviso("La fecha debe tener el formato aaaa-mm-dd.");
            return;
        }

        ResumenDiario r = controlador.resumenDiario(fecha);
        lblResumen.setText("Resumen del " + r.getFecha() + ":  " + r.getCantidadVentas() + " ventas, total $" + r.getTotal()
                + "   |   Pasajes: " + r.getCantidadPasajes() + " ($" + r.getTotalPasajes() + ")"
                + "   |   Encomiendas: " + r.getCantidadEncomiendas() + " ($" + r.getTotalEncomiendas() + ")");
    }

    private void registrarVenta(){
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

        controlador.registrarVenta(cbServicio.getValue(), cbMedioPago.getValue(), monto);
        limpiarFormulario();
        new Alert(Alert.AlertType.INFORMATION, "Venta registrada.").showAndWait();
    }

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

        seleccionada.setMedioPago(cbMedioPago.getValue());
        limpiarFormulario();
        new Alert(Alert.AlertType.INFORMATION, "Medio de pago modificado.").showAndWait();
    }

    private void eliminarVenta(){
        Venta seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null){
            aviso("Seleccione una venta de la tabla.");
            return;
        }

        Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
        conf.setTitle("Eliminar venta");
        conf.setHeaderText(seleccionada.getServicio() + " del " + seleccionada.getFecha()
                + " por $" + seleccionada.getMonto());
        conf.setContentText("¿Confirma que desea eliminarla?");
        if (conf.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        controlador.eliminarVenta(seleccionada);
        limpiarFormulario();
    }

    private void actualizarTabla(){
        tabla.setItems(FXCollections.observableArrayList(controlador.getVentas()));
    }

    // deja el formulario y la consulta vacios y muestra todas las ventas de nuevo
    private void limpiarFormulario(){
        tabla.getSelectionModel().clearSelection();
        cbServicio.setValue(null);
        cbMedioPago.setValue(null);
        txtMonto.clear();
        txtFechaConsulta.clear();
        lblResumen.setText("");
        cbServicio.setDisable(false);
        txtMonto.setDisable(false);
        actualizarTabla();
    }

    private void aviso(String mensaje){
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}
