package pe.udh.gestionestudio.model;

public class Usuario {
    private int idUsuario;
    private String nombre;
    private String correo;
    private String contrasena;
    public Usuario(int idUsuario, String nombre,
                   String correo, String contrasena) {

        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.correo = correo;
        this.contrasena = contrasena;
    }
    public int getIdUsuario()
    {
        return idUsuario;
    }
    public String getNombre()
    {
        return nombre;
    }
    public String getCorreo()
    {
        return correo;
    }
    public String getContrasena()
    {
        return contrasena;
    }
    public void setNombre(String nombre)
    {
        this.nombre = nombre;
    }
    public void setCorreo(String correo)
    {
        this.correo = correo;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}
