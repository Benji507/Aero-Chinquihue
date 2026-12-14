package clases;

public abstract class Usuario{
    private String nombre;
    private String rut;
    private String usuario;
    private String clave;   // clave simple para el inicio de sesion

    public Usuario(String nombre, String rut, String usuario, String clave){
        this.nombre = nombre;
        this.rut = rut;
        this.usuario = usuario;
        this.clave = clave;
   }

    public String getNombre(){
        return nombre;}
    public String getRut(){
        return rut;}
    public String getUsuario(){
        return usuario;}
    public String getClave(){
        return clave;}

    // revisa si el usuario y la clave escritos en el login son los de este usuario
    public boolean credencialesValidas(String usuario, String clave){
        return this.usuario.equals(usuario) && this.clave.equals(clave);
   }
}
