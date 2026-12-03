package pe.udh.gestionestudio.service;

import android.content.Context;

import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.model.Objetivo;

import java.util.ArrayList;

public class ServicioObjetivo {

    private final DatabaseHelper db;

    public ServicioObjetivo(Context context) {
        db = new DatabaseHelper(context);
    }

    public long guardarObjetivo(int idAsignatura,
                                double horasSemanales,
                                String fechaCreacion) {

        if (idAsignatura <= 0 || horasSemanales <= 0) {
            return -1;
        }

        if (fechaCreacion == null || fechaCreacion.trim().isEmpty()) {
            return -1;
        }

        return db.insertarObjetivo(
                idAsignatura,
                horasSemanales,
                fechaCreacion
        );
    }

    public ArrayList<Objetivo> listarObjetivos() {
        return db.obtenerObjetivos();
    }

    public int actualizarObjetivo(int idObjetivo,
                                  double horasSemanales) {

        if (idObjetivo <= 0 || horasSemanales <= 0) {
            return 0;
        }

        return db.actualizarObjetivo(
                idObjetivo,
                horasSemanales
        );
    }

    public int eliminarObjetivo(int idObjetivo) {

        if (idObjetivo <= 0) {
            return 0;
        }

        return db.eliminarObjetivo(idObjetivo);
    }
}
