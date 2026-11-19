package pe.udh.gestionestudio.service;

import pe.udh.gestionestudio.DatabaseHelper;

public class ServicioAsignatura {

    public static final long ERROR_NOMBRE = -2;
    public static final long ERROR_DESCRIPCION = -3;
    public static final long ERROR_TIPO = -4;
    public static final long ERROR_FECHA = -5;

    public static final int ERROR_ID = -6;

    private final DatabaseHelper databaseHelper;

    public ServicioAsignatura(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    // REGISTRAR ASIGNATURA
    public long registrarAsignatura(
            String nombre,
            String descripcion,
            String tipo,
            String fecha
    ) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return ERROR_NOMBRE;
        }

        if (descripcion == null || descripcion.trim().isEmpty()) {
            return ERROR_DESCRIPCION;
        }

        if (tipo == null || tipo.trim().isEmpty()
                || tipo.equals("Seleccionar tipo")) {
            return ERROR_TIPO;
        }

        if (fecha == null || fecha.trim().isEmpty()) {
            return ERROR_FECHA;
        }

        return databaseHelper.insertarAsignatura(
                nombre.trim(),
                descripcion.trim(),
                tipo.trim(),
                fecha.trim()
        );
    }

    // ACTUALIZAR ASIGNATURA
    public int actualizarAsignatura(
            int id,
            String nombre,
            String descripcion,
            String tipo,
            String fecha
    ) {
        if (id <= 0) {
            return ERROR_ID;
        }

        if (nombre == null || nombre.trim().isEmpty()) {
            return (int) ERROR_NOMBRE;
        }

        return databaseHelper.actualizarAsignatura(
                id,
                nombre.trim(),
                descripcion == null ? "" : descripcion.trim(),
                tipo == null ? "" : tipo.trim(),
                fecha == null ? "" : fecha.trim()
        );
    }

    // ELIMINAR ASIGNATURA
    public int eliminarAsignatura(int id) {

        if (id <= 0) {
            return ERROR_ID;
        }

        // DatabaseHelper devuelve -1 si existen tareas asociadas.
        return databaseHelper.eliminarAsignatura(id);
    }
}