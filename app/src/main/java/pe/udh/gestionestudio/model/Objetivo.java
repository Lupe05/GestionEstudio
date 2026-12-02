package pe.udh.gestionestudio.model;

public class Objetivo {

    private int idObjetivo;
    private int idAsignatura;
    private String nombreAsignatura;
    private double horasSemanales;
    private String fechaCreacion;

    public Objetivo(int idObjetivo, int idAsignatura,
                    String nombreAsignatura, double horasSemanales,
                    String fechaCreacion) {

        this.idObjetivo = idObjetivo;
        this.idAsignatura = idAsignatura;
        this.nombreAsignatura = nombreAsignatura;
        this.horasSemanales = horasSemanales;
        this.fechaCreacion = fechaCreacion;
    }

    public int getIdObjetivo() {
        return idObjetivo;
    }

    public void setIdObjetivo(int idObjetivo) {
        this.idObjetivo = idObjetivo;
    }

    public int getIdAsignatura() {
        return idAsignatura;
    }

    public void setIdAsignatura(int idAsignatura) {
        this.idAsignatura = idAsignatura;
    }

    public String getNombreAsignatura() {
        return nombreAsignatura;
    }

    public void setNombreAsignatura(String nombreAsignatura) {
        this.nombreAsignatura = nombreAsignatura;
    }

    public double getHorasSemanales() {
        return horasSemanales;
    }

    public void setHorasSemanales(double horasSemanales) {
        this.horasSemanales = horasSemanales;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
