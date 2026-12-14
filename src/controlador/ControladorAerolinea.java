package controlador;

import clases.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ControladorAerolinea{

    private List<Vuelo> vuelos = new ArrayList<>();
    private List<Cliente> clientes = new ArrayList<>();
    private List<Venta> ventas = new ArrayList<>();
    private List<Destino> destinos = new ArrayList<>();
    private List<Avion> aviones = new ArrayList<>();
    private List<Pasaje> pasajes = new ArrayList<>();
    private List<Encomienda> encomiendas = new ArrayList<>();
    private boolean estadoEmergencia = false;
    private List<Usuario> usuarios = new ArrayList<>();
    private Usuario usuarioActual;   // null mientras no se ha iniciado sesion

    // medios de pago para pasajes, encomiendas y ventas (una sola lista para todas las pantallas)
    public static final List<String> MEDIOS_PAGO = List.of("Efectivo", "Débito", "Crédito", "Transferencia");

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
    public List<Encomienda> getEncomiendas(){
        return encomiendas;}
    public boolean isEstadoEmergencia(){
        return estadoEmergencia;}
    public void setEstadoEmergencia(boolean e){
        this.estadoEmergencia = e;}

    // carga destinos aviones y vuelos diarios de la aerolinea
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

        // Vuelos diarios desde Aerodromo La Paloma (7 dias a partir de hoy)
        for (int dia = 0; dia < 7; dia++){
            String fecha = LocalDate.now().plusDays(dia).toString();
            for (Destino d : destinos){
                Avion a = d.getPrecioPasaje() <= 20000 ? c310
                        : d.getPrecioPasaje() <= 30000 ? c208 : let;
                vuelos.add(new Vuelo(fecha, "09:00", a, d, false));
            }
        }

        clientes.add(new Cliente("Lionel Messi", "11.677.111-1", "+569111676711"));
        clientes.add(new Cliente("Cristiano Ronaldo", "22.766.252-2", "+56922672677", 12));
        clientes.add(new Cliente("Goku", "10.111.222-3", "+56911112222"));
        clientes.add(new Cliente("Vegeta", "20.333.444-5", "+56933334444", 11));

        // usuarios del sistema para el login (usuario / clave)
        usuarios.add(new Asistente("Tony Stark", "12.444.333-1", "asistente", "123"));
        usuarios.add(new Gerente("Elon Musk", "13.565.213-2", "gerente", "1234"));
    }


    // devuelve true si el usuario y la clave coinciden con algun usuario, y lo deja como usuario actual
    public boolean iniciarSesion(String usuario, String clave){
        for (Usuario u : usuarios){
            if (u.credencialesValidas(usuario, clave)){
                usuarioActual = u;
                return true;
            }
        }
        return false;
    }

    public void cerrarSesion(){
        usuarioActual = null;
    }

    public Usuario getUsuarioActual(){
        return usuarioActual;
    }

    public boolean esGerente(){
        return usuarioActual instanceof Gerente;
    }

    // solo el gerente puede activar o desactivar el estado de emergencia, devuelve false si no puede
    public boolean cambiarEstadoEmergencia(boolean activo){
        if (!esGerente()){
            return false;
        }
        estadoEmergencia = activo;
        return true;
    }

    // vuelos que coinciden con destino y fecha null 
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

    // reserva un asiento con el descuento que corresponde al cliente (frecuente o ninguno)
    public Pasaje reservarPasaje(Cliente cliente, Vuelo vuelo, int numeroAsiento){
        return reservarPasaje(cliente, vuelo, numeroAsiento, elegirDescuento(cliente, false, 0));
    }

    // reserva un asiento con el descuento indicado, devuelve null si el asiento no existe o ya esta ocupado.
    public Pasaje reservarPasaje(Cliente cliente, Vuelo vuelo, int numeroAsiento, Descuento descuento){
        Asiento asiento = vuelo.buscarAsiento(numeroAsiento);
        if (asiento == null || asiento.estaOcupado()){
            return null;
        }

        Pasaje pasaje = new Pasaje(cliente, vuelo, asiento, descuento);

        if (!vuelo.reservarAsiento(asiento)){
            return null;
        }
        pasajes.add(pasaje);
        cliente.incrementarVuelos();   // se cuenta aqui, no en la vista
        registrarVenta("Pasaje", "Sin especificar", pasaje.getPrecioFinal());
        return pasaje;
    }

    // elige el descuento de un pasaje. Prioridad: descuento especial del gerente, emergencia, frecuente, ninguno
    // - porcentajeEspecial solo cuenta si hay un gerente con sesion iniciada y es mayor que 0
    // - personalEmergencia solo cuenta si el estado de emergencia esta activo
    public Descuento elegirDescuento(Cliente cliente, boolean personalEmergencia, double porcentajeEspecial){
        if (porcentajeEspecial > 0 && esGerente()){
            return ((Gerente) usuarioActual).aplicarDescuentoEspecial(porcentajeEspecial);
        }
        if (personalEmergencia && estadoEmergencia){
            return new DescuentoEmergencia();
        }
        return cliente.tieneDescuento() ? new DescuentoFrecuente() : new SinDescuento();
    }

    public Venta registrarVenta(String servicio, String medioPago, int monto){
        Venta venta = new Venta(servicio, medioPago, monto, LocalDate.now().toString());
        ventas.add(venta);
        return venta;
    }

    // busca un cliente por su rut, si no esta devuelve null
    public Cliente buscarCliente(String rut){
        for (Cliente c : clientes){
            if (c.getRut().equals(rut)){
                return c;
            }
        }
        return null;
    }

    public Cliente registrarCliente(String nombre, String rut, String telefono){
        Cliente cliente = new Cliente(nombre, rut, telefono);
        clientes.add(cliente);
        return cliente;
    }

    // si el cliente ya tiene pasajes o encomiendas no se elimina y devuelve false
    public boolean eliminarCliente(Cliente cliente){
        for (Pasaje p : pasajes){
            if (p.getCliente() == cliente){
                return false;
            }
        }
        for (Encomienda e : encomiendas){
            if (e.getCliente() == cliente){
                return false;
            }
        }
        clientes.remove(cliente);
        return true;
    }

    public Vuelo registrarVuelo(String fecha, String hora, Avion avion, Destino destino, boolean extraordinario){
        // los vuelos extraordinarios los crea el gerente
        Vuelo vuelo = (extraordinario && esGerente())
                ? ((Gerente) usuarioActual).crearVueloExtraordinario(fecha, hora, avion, destino)
                : new Vuelo(fecha, hora, avion, destino, extraordinario);
        vuelos.add(vuelo);
        return vuelo;
    }

    // si el vuelo tiene pasajes o carga no se elimina y devuelve false
    public boolean eliminarVuelo(Vuelo vuelo){
        for (Pasaje p : pasajes){
            if (p.getVuelo() == vuelo){
                return false;
            }
        }
        if (vuelo.getCargaActualKg() > 0){
            return false;
        }
        vuelos.remove(vuelo);
        return true;
    }

    // arma la encomienda con su descuento pero no la guarda 
    public Encomienda cotizarEncomienda(Cliente cliente, Vuelo vuelo, double pesoKg){
        Encomienda encomienda = new Encomienda(cliente, vuelo, pesoKg);
        if (cliente.tieneDescuento()){
            encomienda.aplicarDescuento(10);
        }
        return encomienda;
    }

    // reserva el espacio en el vuelo y registra la venta con el medio de pago. null si no cabe el peso.
    public Encomienda enviarEncomienda(Cliente cliente, Vuelo vuelo, double pesoKg, String medioPago){
        if (!vuelo.agregarCarga(pesoKg)){
            return null;
        }
        Encomienda encomienda = cotizarEncomienda(cliente, vuelo, pesoKg);
        encomiendas.add(encomienda);
        registrarVenta("Encomienda", medioPago, encomienda.getPrecioFinal());
        return encomienda;
    }

    // igual que el de arriba pero sin indicar el medio de pago
    public Encomienda enviarEncomienda(Cliente cliente, Vuelo vuelo, double pesoKg){
        return enviarEncomienda(cliente, vuelo, pesoKg, "Sin especificar");
    }

    // saca la carga vieja del vuelo y mete la nueva si no cabe deja todo como estaba
    public boolean modificarPesoEncomienda(Encomienda encomienda, double nuevoPeso){
        Vuelo vuelo = encomienda.getVuelo();
        vuelo.quitarCarga(encomienda.getPesoKg());
        if (!vuelo.agregarCarga(nuevoPeso)){
            vuelo.agregarCarga(encomienda.getPesoKg());
            return false;
        }
        encomienda.setPesoKg(nuevoPeso);
        return true;
    }

    public void eliminarEncomienda(Encomienda encomienda){
        encomienda.getVuelo().quitarCarga(encomienda.getPesoKg());
        encomiendas.remove(encomienda);
    }

    // cambia el asiento de un pasaje por otro libre del mismo vuelo
    public boolean cambiarAsiento(Pasaje pasaje, int numeroAsiento){
        Asiento nuevo = pasaje.getVuelo().buscarAsiento(numeroAsiento);
        if (nuevo == null || nuevo.estaOcupado()){
            return false;
        }
        pasaje.getAsiento().liberar();
        nuevo.ocupar();
        pasaje.setAsiento(nuevo);
        return true;
    }

    // libera el asiento, le resta un vuelo al cliente y saca el pasaje de la lista
    public void eliminarPasaje(Pasaje pasaje){
        pasaje.getAsiento().liberar();
        pasaje.getCliente().decrementarVuelos();
        pasajes.remove(pasaje);
    }

    public List<Venta> ventasPorFecha(String fecha){
        List<Venta> resultado = new ArrayList<>();
        for (Venta v : ventas){
            if (v.getFecha().equals(fecha)){
                resultado.add(v);
            }
        }
        return resultado;
    }

    // cantidad de ventas y total del dia, separado por pasajes y encomiendas
    public ResumenDiario resumenDiario(String fecha){
        int cantPasajes = 0, totalPasajes = 0, cantEncomiendas = 0, totalEncomiendas = 0;
        for (Venta v : ventasPorFecha(fecha)){
            if (v.getServicio().equals("Pasaje")){
                cantPasajes++;
                totalPasajes += v.getMonto();
            } else if (v.getServicio().equals("Encomienda")){
                cantEncomiendas++;
                totalEncomiendas += v.getMonto();
            }
        }
        return new ResumenDiario(fecha, cantPasajes, totalPasajes, cantEncomiendas, totalEncomiendas);
    }

    public void eliminarVenta(Venta venta){
        ventas.remove(venta);
    }

        // busca un destino por su nombre si no esta devuelve null
    public Destino buscarDestino(String nombre){
        for (Destino d : destinos){
            if (d.getNombre().equalsIgnoreCase(nombre)){
                return d;
            }
        }
        return null;
    }

    public Destino registrarDestino(String nombre, int precioPasaje, int precioKgEncomienda){
        Destino destino = new Destino(nombre, precioPasaje, precioKgEncomienda);
        destinos.add(destino);
        return destino;
    }

    // si hay vuelos que van a ese destino no se elimina y devuelve false
    public boolean eliminarDestino(Destino destino){
        for (Vuelo v : vuelos){
            if (v.getDestino() == destino){
                return false;
            }
        }
        destinos.remove(destino);
        return true;
    }

    // busca un avion por su modelo si no esta devuelve null
    public Avion buscarAvion(String modelo){
        for (Avion a : aviones){
            if (a.getModelo().equalsIgnoreCase(modelo)){
                return a;
            }
        }
        return null;
    }

    public Avion registrarAvion(String modelo, int capacidadPasajeros, int pesoMaximo){
        Avion avion = new Avion(modelo, capacidadPasajeros, pesoMaximo);
        aviones.add(avion);
        return avion;
    }

    // dice si hay algun vuelo que use ese avion
    public boolean avionEnUso(Avion avion){
        for (Vuelo v : vuelos){
            if (v.getAvion() == avion){
                return true;
            }
        }
        return false;
    }

    // si hay vuelos que usan el avion no se elimina y devuelve false
    public boolean eliminarAvion(Avion avion){
        if (avionEnUso(avion)){
            return false;
        }
        aviones.remove(avion);
        return true;
    }

    // dice si ya existe un vuelo al mismo destino, en la misma fecha y hora
    public boolean existeVuelo(String fecha, String hora, Destino destino, Vuelo ignorar){
        for (Vuelo v : vuelos){
            if (v != ignorar && v.getDestino() == destino
                    && v.getFecha().equals(fecha) && v.getHora().equals(hora)){
                return true;
            }
        }
        return false;
    }

    // dice si el vuelo tiene encomiendas, la encomienda guarda la fecha del vuelo cuando se crea
    public boolean vueloTieneEncomiendas(Vuelo vuelo){
        for (Encomienda e : encomiendas){
            if (e.getVuelo() == vuelo){
                return true;
            }
        }
        return false;
    }

    public boolean fechaValida(String fecha){
        try{
            LocalDate.parse(fecha);
            return true;
        } catch (DateTimeParseException e){
            return false;
        }
    }

    // revisa que la hora venga como hh:mm
    public boolean horaValida(String hora){
        try{
            LocalTime.parse(hora);
            return true;
        } catch (DateTimeParseException e){
            return false;
        }
    }
}
