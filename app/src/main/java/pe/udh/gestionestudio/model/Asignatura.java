package pe.udh.gestionestudio.model;

public class Asignatura {
    private int idAsignatura;
    private String nombre;
    private String descripcion;
    private String tipo;
    private String fechaCreacion;
    public Asignatura(int idAsignatura, String nombre,
                      String descripcion, String tipo,
                      String fechaCreacion) {

        this.idAsignatura = idAsignatura;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.fechaCreacion = fechaCreacion;
    }
    public int getIdAsignatura() {
        return idAsignatura;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getTipo() {
        return tipo;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }
}
