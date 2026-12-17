package persistencia;

import clases.*;
import controlador.ControladorAerolinea;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// guarda y carga los destinos y los aviones
// una linea por cada uno con los datos separados
public class PersistenciaFlota{

    private final Path destinosTxt;
    private final Path avionesTxt;

    public PersistenciaFlota(Path carpeta){
        destinosTxt = carpeta.resolve("destinos.txt");
        avionesTxt = carpeta.resolve("aviones.txt");
    }

    // se llama al abrir despues de poblarDatos y antes de persistencia.cargar
    // porque los vuelos guardados buscan su avion y destino por el nombre
    public void cargar(ControladorAerolinea c){
        List<String> lineasDestinos = leer(destinosTxt);
        List<String> lineasAviones = leer(avionesTxt);

        // si hay destinos guardados reemplazan a los iniciales
        if (!lineasDestinos.isEmpty()){
            c.getDestinos().clear();
            for (String linea : lineasDestinos){
                try{
                    String[] f = linea.split("\\|", -1);
                    c.registrarDestino(f[0], Integer.parseInt(f[1]), Integer.parseInt(f[2]));
                } catch (Exception e){
                    System.err.println("destinos.txt: linea ignorada: " + linea);
                }
            }
        }

        // lo mismo con los aviones
        if (!lineasAviones.isEmpty()){
            c.getAviones().clear();
            for (String linea : lineasAviones){
                try{
                    String[] f = linea.split("\\|", -1);
                    c.registrarAvion(f[0], Integer.parseInt(f[1]), Integer.parseInt(f[2]));
                } catch (Exception e){
                    System.err.println("aviones.txt: linea ignorada: " + linea);
                }
            }
        }

        // los vuelos iniciales de poblarDatos quedaron apuntando a los destinos y aviones viejos
        // asi que los saco, los vuelos de verdad los carga Persistencia desde vuelos.txt
        if (!lineasDestinos.isEmpty() || !lineasAviones.isEmpty()){
            c.getVuelos().clear();
        }
    }

    // se llama cuando se cierra la app
    public void guardar(ControladorAerolinea c){
        List<String> lineasDestinos = new ArrayList<>();
        for (Destino d : c.getDestinos()){
            lineasDestinos.add(String.join("|", limpiar(d.getNombre()),
                    String.valueOf(d.getPrecioPasaje()), String.valueOf(d.getPrecioKgEncomienda())));
        }

        List<String> lineasAviones = new ArrayList<>();
        for (Avion a : c.getAviones()){
            lineasAviones.add(String.join("|", limpiar(a.getModelo()),
                    String.valueOf(a.getCapacidadPasajeros()), String.valueOf(a.getPesoMaximo())));
        }

        try{
            Files.createDirectories(destinosTxt.getParent());
            Files.write(destinosTxt, lineasDestinos, StandardCharsets.UTF_8);
            Files.write(avionesTxt, lineasAviones, StandardCharsets.UTF_8);
        } catch (IOException e){
            System.err.println("no se pudieron guardar destinos y aviones!: " + e.getMessage());
        }
    }

    // saca los caracteres que rompen el archivo
    private String limpiar(String texto){
        return texto.replace('|', ' ').replace('\n', ' ').replace('\r', ' ');
    }

    // lineas del archivo sin las vacias, si no existe devuelve lista vacia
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
            System.err.println("no se pudo leer " + archivo + ": " + e.getMessage());
        }
        return lineas;
    }
}