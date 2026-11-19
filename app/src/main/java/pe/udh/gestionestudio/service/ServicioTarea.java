package pe.udh.gestionestudio.service;

import pe.udh.gestionestudio.DatabaseHelper;

public class ServicioTarea {

    public static final long ERROR_TITULO = -2;
    public static final long ERROR_DESCRIPCION = -3;
    public static final long ERROR_ASIGNATURA = -4;
    public static final long ERROR_FECHA = -5;
    public static final long ERROR_PRIORIDAD = -6;

    public static final int ERROR_ID = -7;
    public static final int ERROR_ESTADO = -8;

    private final DatabaseHelper databaseHelper;

    public ServicioTarea(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    // REGISTRAR TAREA
    public long registrarTarea(
            String titulo,
            String descripcion,
            String asignatura,
            String fecha,
            String prioridad
    ) {
        if (titulo == null || titulo.trim().isEmpty()) {
            return ERROR_TITULO;
        }

        if (descripcion == null || descripcion.trim().isEmpty()) {
            return ERROR_DESCRIPCION;
        }

        if (asignatura == null || asignatura.trim().isEmpty()
                || asignatura.equals("Seleccionar asignatura")) {
            return ERROR_ASIGNATURA;
        }

        if (fecha == null || fecha.trim().isEmpty()) {
            return ERROR_FECHA;
        }

        if (!"Alta".equals(prioridad)
                && !"Media".equals(prioridad)
                && !"Baja".equals(prioridad)) {
            return ERROR_PRIORIDAD;
        }

        return databaseHelper.insertarTarea(
                titulo.trim(),
                descripcion.trim(),
                asignatura,
                fecha,
                prioridad,
                "Pendiente"
        );
    }

    // ACTUALIZAR TAREA
    public int actualizarTarea(
            int id,
            String titulo,
            String descripcion,
            String asignatura,
            String fecha,
            String prioridad,
            String estado
    ) {
        if (id <= 0) {
            return ERROR_ID;
        }

        if (titulo == null || titulo.trim().isEmpty()) {
            return (int) ERROR_TITULO;
        }

        if (asignatura == null || asignatura.trim().isEmpty()
                || fecha == null || fecha.trim().isEmpty()
                || prioridad == null || prioridad.trim().isEmpty()) {
            return (int) ERROR_ASIGNATURA;
        }

        if (estado == null || estado.trim().isEmpty()) {
            return ERROR_ESTADO;
        }

        return databaseHelper.actualizarTarea(
                id,
                titulo.trim(),
                descripcion == null ? "" : descripcion.trim(),
                asignatura.trim(),
                fecha.trim(),
                prioridad.trim(),
                estado.trim()
        );
    }

    // ELIMINAR TAREA
    public int eliminarTarea(int id) {

        if (id <= 0) {
            return ERROR_ID;
        }

        return databaseHelper.eliminarTarea(id);
    }
}
