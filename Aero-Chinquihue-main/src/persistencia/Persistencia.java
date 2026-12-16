package persistencia;

import clases.*;
import controlador.ControladorAerolinea;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// guarda y carga vuelos
// en pasajes y encomiendas el vuelo se indica con su linea dentro de vuelos.txt!!
public class Persistencia{

    private final Path vuelosTxt;
    private final Path pasajesTxt;
    private final Path encomiendasTxt;
    private final Path ventasTxt;

    public Persistencia(Path carpeta){
        vuelosTxt = carpeta.resolve("vuelos.txt");
        pasajesTxt = carpeta.resolve("pasajes.txt");
        encomiendasTxt = carpeta.resolve("encomiendas.txt");
        ventasTxt = carpeta.resolve("ventas.txt");
    }

    // Se llama al abrir, despues de poblarDatos. sii hay vuelos guardados reemplazan a los iniciales. asi no se duplican Si no hay archivos o estan vacios, quedan los vuelos iniciales.
    public void cargar(ControladorAerolinea c){
        // las ventas se cargan primero: no dependen de los vuelos
        c.getVentas().clear();
        for (String linea : leer(ventasTxt)){
            try{
                String[] f = linea.split("\\|", -1);
                c.getVentas().add(new Venta(f[0], f[1], Integer.parseInt(f[2]), f[3]));
            } catch (Exception e){
                System.err.println("ventas.txt: linea ignorada: " + linea);
            }
        }

        List<String> lineasVuelos = leer(vuelosTxt);
        if (lineasVuelos.isEmpty()){
            return;
        }

        // si una linea falla se deja un null para que las posiciones no se pongan mal
        List<Vuelo> vuelos = new ArrayList<>();
        for (String linea : lineasVuelos){
            try{
                String[] f = linea.split("\\|", -1);
                Vuelo v = new Vuelo(f[0], f[1], buscarAvion(c, f[2]), buscarDestino(c, f[3]), Boolean.parseBoolean(f[4]));
                double carga = Double.parseDouble(f[5]);
                if (carga > 0){
                    v.agregarCarga(carga);
                }
                for (String numero : f[6].split(",")){
                    if (!numero.isBlank()){
                        v.buscarAsiento(Integer.parseInt(numero.trim())).ocupar();
                    }
                }
                vuelos.add(v);
            } catch (Exception e){
                System.err.println("vuelos.txt: linea ignorada: " + linea);
                vuelos.add(null);
            }
        }

        for (String linea : leer(pasajesTxt)){
            try{
                String[] f = linea.split("\\|", -1);
                Vuelo vuelo = vuelos.get(Integer.parseInt(f[0]));
                Asiento asiento = vuelo.buscarAsiento(Integer.parseInt(f[1]));
                Cliente cliente = clientePorRut(c, f[2], f[3], f[4]);
                if (!asiento.estaOcupado()){
                    asiento.ocupar();
                }
                c.getPasajes().add(new Pasaje(cliente, vuelo, asiento, leerDescuento(f[5])));
            } catch (Exception e){
                System.err.println("pasajes.txt: linea ignorada: " + linea);
            }
        }

        for (String linea : leer(encomiendasTxt)){
            try{
                String[] f = linea.split("\\|", -1);
                Vuelo vuelo = vuelos.get(Integer.parseInt(f[0]));
                Cliente cliente = clientePorRut(c, f[1], f[2], f[3]);
                Encomienda e = new Encomienda(cliente, vuelo, Double.parseDouble(f[4]));
                double descuento = Double.parseDouble(f[5]);
                if (descuento > 0){
                    e.aplicarDescuento(descuento);
                }
                c.getEncomiendas().add(e);
            } catch (Exception e){
                System.err.println("encomiendas.txt: linea ignorada: " + linea);
            }
        }

        c.getVuelos().clear();
        for (Vuelo v : vuelos){
            if (v != null){
                c.getVuelos().add(v);
            }
        }
    }

    // se llama cuando se cierra la app.
    public void guardar(ControladorAerolinea c){
        List<String> lineasVuelos = new ArrayList<>();
        for (Vuelo v : c.getVuelos()){
            StringBuilder ocupados = new StringBuilder();
            for (Asiento a : v.getAsientos()){
                if (a.estaOcupado()){
                    ocupados.append(ocupados.length() > 0 ? "," : "").append(a.getNumero());
                }
            }
            lineasVuelos.add(String.join("|", v.getFecha(), v.getHora(), v.getAvion().getModelo(),
                    v.getDestino().getNombre(), String.valueOf(v.esExtraordinario()),
                    String.valueOf(v.getCargaActualKg()), ocupados.toString()));
        }

        List<String> lineasPasajes = new ArrayList<>();
        for (Pasaje p : c.getPasajes()){
            Cliente cl = p.getCliente();
            lineasPasajes.add(String.join("|", String.valueOf(c.getVuelos().indexOf(p.getVuelo())),
                    String.valueOf(p.getAsiento().getNumero()), limpiar(cl.getRut()), limpiar(cl.getNombre()),
                    limpiar(cl.getTelefono()), textoDescuento(p)));
        }

        List<String> lineasEncomiendas = new ArrayList<>();
        for (Encomienda e : c.getEncomiendas()){
            Cliente cl = e.getCliente();
            lineasEncomiendas.add(String.join("|", String.valueOf(c.getVuelos().indexOf(e.getVuelo())),
                    limpiar(cl.getRut()), limpiar(cl.getNombre()), limpiar(cl.getTelefono()),
                    String.valueOf(e.getPesoKg()), String.valueOf(e.getDescuento())));
        }

        List<String> lineasVentas = new ArrayList<>();
        for (Venta v : c.getVentas()){
            lineasVentas.add(String.join("|", limpiar(v.getServicio()), limpiar(v.getMedioPago()),
                    String.valueOf(v.getMonto()), v.getFecha()));
        }

        try{
            Files.createDirectories(vuelosTxt.getParent());
            Files.write(vuelosTxt, lineasVuelos, StandardCharsets.UTF_8);
            Files.write(pasajesTxt, lineasPasajes, StandardCharsets.UTF_8);
            Files.write(encomiendasTxt, lineasEncomiendas, StandardCharsets.UTF_8);
            Files.write(ventasTxt, lineasVentas, StandardCharsets.UTF_8);
        } catch (IOException e){
            System.err.println("no se pudieron guardar los datos!: " + e.getMessage());
        }
    }

    // el pasaje no entrega su descuento
    private String textoDescuento(Pasaje p){
        int base = p.getVuelo().getDestino().getPrecioPasaje();
        int final_ = p.getPrecioFinal();
        if (final_ == base){
            return "sin";
        } else if (final_ == 0){
            return "emergencia";
        } else if (final_ == new DescuentoFrecuente().aplicar(base)){
            return "frecuente";
        }
        return "gerente:" + (100.0 - final_ * 100.0 / base);
    }

    private Descuento leerDescuento(String texto){
        if (texto.startsWith("gerente:")){
            return new DescuentoGerente(Double.parseDouble(texto.substring(8)));
        } else if (texto.equals("frecuente")){
            return new DescuentoFrecuente();
        } else if (texto.equals("emergencia")){
            return new DescuentoEmergencia();
        }
        return new SinDescuento();
    }

    // los clientes no se guardan en archivo si no q se busca por rut y si no esta se crea con los datos guardados
    private Cliente clientePorRut(ControladorAerolinea c, String rut, String nombre, String telefono){
        Cliente cliente = c.buscarCliente(rut);
        return cliente != null ? cliente : c.registrarCliente(nombre, rut, telefono);
    }

    private Avion buscarAvion(ControladorAerolinea c, String modelo){
        for (Avion a : c.getAviones()){
            if (a.getModelo().equals(modelo)){
                return a;
            }
        }
        return null;
    }

    private Destino buscarDestino(ControladorAerolinea c, String nombre){
        for (Destino d : c.getDestinos()){
            if (d.getNombre().equals(nombre)){
                return d;
            }
        }
        return null;
    }
//poara q no rompa
    private String limpiar(String texto){
        return texto.replace('|', ' ').replace('\n', ' ').replace('\r', ' ');
    }

    // lineas del archivo sin las vacias, si esq no existe devuelve lista vacia
    private List<String> leer(Path archivo){
        List<String> lineas = new ArrayList<>();
        try{
            if (Files.exists(archivo)){
                for (String l : Files.readAllLines(archivo, StandardCharsets.UTF_8)){
                    if (!l.isBlank()){
                        lineas.add(l);
                    }
                }
            }
        } catch (IOException e){
            System.err.println("no se pudo leer!! " + archivo + ": " + e.getMessage());
        }
        return lineas;
    }
}
