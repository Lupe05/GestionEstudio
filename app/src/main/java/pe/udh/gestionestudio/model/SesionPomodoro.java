package pe.udh.gestionestudio.model;

public class SesionPomodoro {

    private int idSesion;
    private String fecha;
    private int duracion;
    private String tipo;
    private String estado;
    private int idTarea;

    // Constructor anterior para mantener compatibilidad.
    public SesionPomodoro(int idSesion, String fecha,
                          int duracion, String tipo, String estado) {
        this(idSesion, fecha, duracion, tipo, estado, -1);
    }

    // Constructor nuevo con tarea asociada.
    public SesionPomodoro(int idSesion, String fecha,
                          int duracion, String tipo, String estado,
                          int idTarea) {
        this.idSesion = idSesion;
        this.fecha = fecha;
        this.duracion = duracion;
        this.tipo = tipo;
        this.estado = estado;
        this.idTarea = idTarea;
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

    public int getIdTarea() {
        return idTarea;
    }

    public void setIdSesion(int idSesion) {
        this.idSesion = idSesion;
    }

    public void setIdTarea(int idTarea) {
        this.idTarea = idTarea;
    }
}
