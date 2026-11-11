package pe.udh.gestionestudio.model;

public class Tarea {
    private int idTarea;
    private String titulo;
    private String descripcion;
    private String asignatura;
    private String fechaLimite;
    private String prioridad;
    private String estado;
    public Tarea(int idTarea, String titulo,
                 String descripcion, String asignatura,
                 String fechaLimite, String prioridad,
                 String estado) {

        this.idTarea = idTarea;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.asignatura = asignatura;
        this.fechaLimite = fechaLimite;
        this.prioridad = prioridad;
        this.estado = estado;
    }

    public int getIdTarea() {
        return idTarea;
    }
    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion()
    {
        return descripcion;
    }
    public String getAsignatura() {
        return asignatura;
    }

    public String getFechaLimite() {
        return fechaLimite;
    }
    public String getPrioridad() {
        return prioridad;
    }
    public String getEstado() {
        return estado;
    }
}
