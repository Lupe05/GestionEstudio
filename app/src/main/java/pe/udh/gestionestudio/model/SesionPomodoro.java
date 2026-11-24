package pe.udh.gestionestudio.model;

public class SesionPomodoro {

    private int idSesion;
    private String fecha;
    private int duracion;
    private String tipo;
    private String estado;

    public SesionPomodoro(int idSesion, String fecha,
                          int duracion, String tipo, String estado) {
        this.idSesion = idSesion;
        this.fecha = fecha;
        this.duracion = duracion;
        this.tipo = tipo;
        this.estado = estado;
    }

    public int getIdSesion() {
        return idSesion;
    }

    public String getFecha() {
        return fecha;
    }

    public int getDuracion() {
        return duracion;
    }

    public String getTipo() {
        return tipo;
    }

    public String getEstado() {
        return estado;
    }

    public void setIdSesion(int idSesion) {
        this.idSesion = idSesion;
    }
}
