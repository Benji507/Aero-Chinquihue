package vista;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class InicioView extends BorderPane {

    // el texto de inicio cambia segun el rol para que se note quien tiene la sesion abierta
    public InicioView(String nombre, boolean gerente){
        Label saludo = new Label("Hola, " + nombre);
        saludo.setFont(Font.font(null, FontWeight.BOLD, 18));
        Label rol = new Label(gerente
                ? "Rol: Gerente. Además de las funciones del asistente puede activar la emergencia, "
                  + "aplicar descuentos especiales, crear vuelos extraordinarios, administrar destinos y aviones "
                  + "y ver el resumen diario de ventas."
                : "Rol: Asistente. Puede reservar pasajes, enviar encomiendas, consultar vuelos, "
                  + "registrar clientes y registrar ventas.");
        rol.setWrapText(true);
        rol.setMaxWidth(520);
        Label ayuda = new Label("Seleccione una opción del menú");

        VBox centro = new VBox(12, saludo, rol, ayuda);
        centro.setAlignment(Pos.CENTER);
        setCenter(centro);
    }
}
