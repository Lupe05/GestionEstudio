package pe.udh.gestionestudio.service;

import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.model.SesionPomodoro;

import java.util.ArrayList;

public class ServicioPomodoro {

    private final DatabaseHelper dbHelper;

    public ServicioPomodoro(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    public boolean registrarSesion(
            String fecha,
            int duracion,
            String tipo,
            String estado) {

        return registrarSesion(fecha, duracion, tipo, estado, -1);
    }

    public boolean registrarSesion(
            String fecha,
            int duracion,
            String tipo,
            String estado,
            int idTarea) {

        if (fecha == null || fecha.trim().isEmpty()) {
            return false;
        }

        if (duracion <= 0) {
            return false;
        }

        if (tipo == null || tipo.trim().isEmpty()) {
            return false;
        }

        if (estado == null || estado.trim().isEmpty()) {
            return false;
        }

        long resultado = dbHelper.insertarSesionPomodoro(
                fecha,
                duracion,
                tipo,
                estado,
                idTarea
        );

        return resultado != -1;
    }

    public ArrayList<SesionPomodoro> obtenerHistorial() {
        return dbHelper.obtenerSesionesPomodoro();
    }
}