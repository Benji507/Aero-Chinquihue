package clases;

// Resumen de las ventas de un dia: cantidad y total por servicio
public class ResumenDiario{

    private final String fecha;
    private final int cantidadPasajes;
    private final int totalPasajes;
    private final int cantidadEncomiendas;
    private final int totalEncomiendas;

    public ResumenDiario(String fecha, int cantidadPasajes, int totalPasajes,
                         int cantidadEncomiendas, int totalEncomiendas){
        this.fecha = fecha;
        this.cantidadPasajes = cantidadPasajes;
        this.totalPasajes = totalPasajes;
        this.cantidadEncomiendas = cantidadEncomiendas;
        this.totalEncomiendas = totalEncomiendas;
   }

    public String getFecha(){
        return fecha;}
    public int getCantidadPasajes(){
        return cantidadPasajes;}
    public int getTotalPasajes(){
        return totalPasajes;}
    public int getCantidadEncomiendas(){
        return cantidadEncomiendas;}
    public int getTotalEncomiendas(){
        return totalEncomiendas;}
    public int getCantidadVentas(){
        return cantidadPasajes + cantidadEncomiendas;}
    public int getTotal(){
        return totalPasajes + totalEncomiendas;}
}
