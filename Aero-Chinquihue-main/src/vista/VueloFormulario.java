package vista;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import clases.*;
import controlador.ControladorAerolinea;

public class VueloFormulario extends VBox {

    private final ControladorAerolinea controlador;
    private final VueloView vistaVuelos;
    private final Vuelo vuelo;      // si es null estoy creando un vuelo nuevo
    private final Stage ventana;

    private final TextField txtFecha = new TextField();
    private final TextField txtHora = new TextField();
    private final ComboBox<Avion> cbAvion = new ComboBox<>();
    private final ComboBox<Destino> cbDestino = new ComboBox<>();
    private final CheckBox chkExtraordinario = new CheckBox("Vuelo extraordinario");
    private final Button btnGuardar = new Button("Guardar");
    private final Button btnCancelar = new Button("Cancelar");

    public VueloFormulario(ControladorAerolinea controlador, VueloView vistaVuelos, Vuelo vuelo, Stage ventana){
        this.controlador = controlador;
        this.vistaVuelos = vistaVuelos;
        this.vuelo = vuelo;
        this.ventana = ventana;
        construirUI();
        conectarEventos();
        if (vuelo != null) cargarDatos();
    }

    private void construirUI(){
        setSpacing(10);
        setPadding(new Insets(16));

        txtFecha.setPromptText("aaaa-mm-dd");
        txtHora.setPromptText("hh:mm");

        cbAvion.setPromptText("Seleccione un avión");
        cbAvion.setMaxWidth(Double.MAX_VALUE);
        cbAvion.setItems(FXCollections.observableArrayList(controlador.getAviones()));

        cbDestino.setPromptText("Seleccione un destino");
        cbDestino.setMaxWidth(Double.MAX_VALUE);
        cbDestino.setItems(FXCollections.observableArrayList(controlador.getDestinos()));

        GridPane datos = new GridPane();
        datos.setHgap(20);
        datos.setVgap(10);
        ColumnConstraints c0 = new ColumnConstraints();
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        datos.getColumnConstraints().addAll(c0, c1);
        datos.add(new Label("Fecha"), 0, 0);
        datos.add(txtFecha, 1, 0);
        datos.add(new Label("Hora"), 0, 1);
        datos.add(txtHora, 1, 1);
        datos.add(new Label("Avión"), 0, 2);
        datos.add(cbAvion, 1, 2);
        datos.add(new Label("Destino"), 0, 3);
        datos.add(cbDestino, 1, 3);
        // solo el gerente puede crear vuelos extraordinarios, al asistente ni le aparece la casilla
        if (controlador.esGerente()){
            datos.add(chkExtraordinario, 1, 4);
        }

        HBox botones = new HBox(12, btnGuardar, btnCancelar);

        getChildren().addAll(datos, botones);
    }

    private void conectarEventos(){
        btnGuardar.setOnAction(e -> guardar());
        btnCancelar.setOnAction(e -> ventana.close());
    }

    private void cargarDatos(){
        txtFecha.setText(vuelo.getFecha());
        txtHora.setText(vuelo.getHora());
        cbAvion.setValue(vuelo.getAvion());
        cbDestino.setValue(vuelo.getDestino());
        chkExtraordinario.setSelected(vuelo.esExtraordinario());

        // al modificar solo se cambia fecha y hora
        cbAvion.setDisable(true);
        cbDestino.setDisable(true);
        chkExtraordinario.setDisable(true);
    }

        private void guardar(){
        String fecha = txtFecha.getText().trim();
        String hora = txtHora.getText().trim();

        if (!controlador.fechaValida(fecha)){
            aviso("La fecha debe tener el formato aaaa-mm-dd.");
            return;
        }
        if (!controlador.horaValida(hora)){
            aviso("La hora debe tener el formato hh:mm.");
            return;
        }

        String mensaje;
        if (vuelo == null){
            Avion avion = cbAvion.getValue();
            Destino destino = cbDestino.getValue();
            if (avion == null){
                aviso("Seleccione un avión.");
                return;
            }
            if (destino == null){
                aviso("Seleccione un destino.");
                return;
            }
            // no se crean vuelos en fechas que ya pasaron
            if (LocalDate.parse(fecha).isBefore(LocalDate.now())){
                aviso("La fecha no puede ser anterior a hoy.");
                return;
            }
            // no puede haber dos vuelos al mismo destino en la misma fecha y hora
            if (controlador.existeVuelo(fecha, hora, destino, null)){
                aviso("Ya existe un vuelo a ese destino en esa fecha y hora.");
                return;
            }
            controlador.registrarVuelo(fecha, hora, avion, destino, chkExtraordinario.isSelected());
            mensaje = "Vuelo registrado.";
        } else {
            // la encomienda guarda la fecha del vuelo cuando se crea, por eso no se cambia la fecha si ya tiene
            if (!fecha.equals(vuelo.getFecha()) && controlador.vueloTieneEncomiendas(vuelo)){
                aviso("Este vuelo tiene encomiendas, solo se puede cambiar la hora.");
                return;
            }
            if (controlador.existeVuelo(fecha, hora, vuelo.getDestino(), vuelo)){
                aviso("Ya existe un vuelo a ese destino en esa fecha y hora.");
                return;
            }
            vuelo.setFecha(fecha);
            vuelo.setHora(hora);
            mensaje = "Vuelo modificado.";
        }

        vistaVuelos.actualizarTabla();
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
        ventana.close();
    }

    private void aviso(String mensaje){
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}
