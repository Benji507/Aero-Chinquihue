package controlador;

import clases.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ControladorAerolinea{

    private List<Vuelo> vuelos = new ArrayList<>();
    private List<Cliente> clientes = new ArrayList<>();
    private List<Venta> ventas = new ArrayList<>();
    private List<Destino> destinos = new ArrayList<>();
    private List<Avion> aviones = new ArrayList<>();
    private List<Pasaje> pasajes = new ArrayList<>(); 
    private boolean estadoEmergencia = false;

    public List<Vuelo> getVuelos(){
        return vuelos;}
    public List<Cliente> getClientes(){
        return clientes;}
    public List<Venta> getVentas(){
        return ventas;}
    public List<Destino> getDestinos(){
        return destinos;}
    public List<Avion> getAviones(){
        return aviones;}
    public List<Pasaje> getPasajes(){                   
        return pasajes;}
    public boolean isEstadoEmergencia(){
        return estadoEmergencia;}
    public void setEstadoEmergencia(boolean e){
        this.estadoEmergencia = e;}

    // Carga destinos, aviones y vuelos diarios de la aerolinea
    public void poblarDatos(){
        Avion c310 = Avion.cessna310();
        Avion c208 = Avion.cessna208Caravan();
        Avion let = Avion.let410();
        aviones.add(c310);
        aviones.add(c208);
        aviones.add(let);

        destinos.add(new Destino("Cochamó", 20000, 5000));
        destinos.add(new Destino("Puelo Bajo", 20000, 5000));
        destinos.add(new Destino("Contao", 20000, 5000));
        destinos.add(new Destino("Rio Negro", 25000, 6000));
        destinos.add(new Destino("Pupelde", 25000, 6000));
        destinos.add(new Destino("Chepu", 30000, 8000));
        destinos.add(new Destino("Ayacara", 30000, 8000));
        destinos.add(new Destino("Pillán", 40000, 12000));
        destinos.add(new Destino("Reñihue", 40000, 12000));
        destinos.add(new Destino("Isla Quenac", 40000, 12000));
        destinos.add(new Destino("Palqui", 40000, 12000));
        destinos.add(new Destino("Chaitén", 50000, 15000));
        destinos.add(new Destino("Santa Bárbara", 50000, 15000));

        // Vuelos diarios desde Aerodromo La Paloma (3 dias)
        String[] fechas = {"2026-11-26", "2026-11-27", "2026-11-28"};
        for (String fecha : fechas){
            for (Destino d : destinos){
                Avion a = d.getPrecioPasaje() <= 20000 ? c310
                        : d.getPrecioPasaje() <= 30000 ? c208 : let;
                vuelos.add(new Vuelo(fecha, "09:00", a, d, false));
            }
        }

        clientes.add(new Cliente("Lionel Messi", "11.677.111-1", "+569111676711", 10));
        clientes.add(new Cliente("Goku", "10.111.222-3", "+56911112222", 3));
        clientes.add(new Cliente("Vegeta", "20.333.444-5", "+56933334444", 9));
        clientes.add(new Cliente("Alexis Sánchez", "15.432.876-3", "+56933445566", 1));
        clientes.add(new Cliente("Arturo Vidal", "13.987.654-K", "+56944556677", 15));
        clientes.add(new Cliente("Cristiano Ronaldo", "22.766.252-2", "+56922672677", 12));
    }

    // Vuelos que coinciden con destino y fecha null = no filtrar por ese campo
    public List<Vuelo> buscarVuelos(Destino destino, String fecha){
        List<Vuelo> resultado = new ArrayList<>();
        for (Vuelo v : vuelos){
            boolean okDestino = (destino == null) || (v.getDestino() == destino);
            boolean okFecha = (fecha == null) || v.getFecha().equals(fecha);
            if (okDestino && okFecha){
                resultado.add(v);
            }
        }
        return resultado;
    }

    // Reserva un asiento y devuelve null si el asiento no existe o ya esta ocupado.
    public Pasaje reservarPasaje(Cliente cliente, Vuelo vuelo, int numeroAsiento){
        Asiento asiento = vuelo.buscarAsiento(numeroAsiento);
        if (asiento == null || asiento.estaOcupado()){
            return null;
        }

        Descuento descuento = cliente.tieneDescuento() ? new DescuentoFrecuente() : new SinDescuento();
        Pasaje pasaje = new Pasaje(cliente, vuelo, asiento, descuento);

        if (!vuelo.reservarAsiento(asiento)){
            return null;
        }
        pasajes.add(pasaje);
        cliente.incrementarVuelos();   // se cuenta aqui, no en la vista
        registrarVenta("Pasaje", "Sin especificar", pasaje.getPrecioFinal());
        return pasaje;
    }

    public Venta registrarVenta(String servicio, String medioPago, int monto){
        Venta venta = new Venta(servicio, medioPago, monto, LocalDate.now().toString());
        ventas.add(venta);
        return venta;
    }
}
