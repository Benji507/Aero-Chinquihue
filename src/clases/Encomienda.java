package clases;

public class Encomienda {

    private double pesoKg;
    private Destino destino;
    private int precioFinal;
    private String fechaEntrega;
    private double descuento; // porcentaje 0-100
    private Cliente cliente;
    private Vuelo vuelo;

    public Encomienda(double pesoKg, Destino destino, String fechaEntrega){
        this.pesoKg = pesoKg;
        this.destino = destino;
        this.fechaEntrega = fechaEntrega;
        this.descuento = 0;
        calcularPrecio();
   }

    // este constructor usa el de arriba (como hace Cliente) y le suma el cliente y el vuelo
    public Encomienda(Cliente cliente, Vuelo vuelo, double pesoKg){
        this(pesoKg, vuelo.getDestino(), vuelo.getFecha());
        this.cliente = cliente;
        this.vuelo = vuelo;
   }

    public int calcularPrecio(){
        double base = pesoKg * destino.getPrecioKgEncomienda();
        precioFinal = (int) Math.round(base * (1 - descuento / 100));
        return precioFinal;
   }
   // Calc 10%
    public void aplicarDescuento(double porcentaje){
        if (porcentaje >= 0 && porcentaje <= 100){
            descuento = porcentaje;
            calcularPrecio();
       }
   }

    public double getPesoKg(){
        return pesoKg;}
    public Destino getDestino(){
        return destino;}
    public int getPrecioFinal(){
        return precioFinal;}
    public String getFechaEntrega(){
        return fechaEntrega;}
    public double getDescuento(){
        return descuento;}
    public Cliente getCliente(){
        return cliente;}
    public Vuelo getVuelo(){
        return vuelo;}

    // cambia el peso y vuelve a calcular el precio con el descuento que ya tenia
    public void setPesoKg(double pesoKg){
        this.pesoKg = pesoKg;
        calcularPrecio();
   }

    @Override
    public String toString(){
        return "Encomienda " + pesoKg + " kg a " + destino.getNombre() + " / entrega " + fechaEntrega + " / CLP" + precioFinal;
   }
}
