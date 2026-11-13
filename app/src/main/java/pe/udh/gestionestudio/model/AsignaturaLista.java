package pe.udh.gestionestudio.model;

import java.util.ArrayList;

public class AsignaturaLista {

    private static ArrayList<Asignatura> listaAsignaturas = new ArrayList<>();

    private static int siguienteId = 1;

    public static void agregar(Asignatura asignatura) {
        listaAsignaturas.add(asignatura);
    }

    public static ArrayList<Asignatura> obtenerTodas() {
        return listaAsignaturas;
    }

    public static Asignatura obtenerPorId(int id) {

        for (Asignatura asignatura : listaAsignaturas) {

            if (asignatura.getIdAsignatura() == id) {
                return asignatura;
            }
        }

        return null;
    }

    public static int generarId() {
        return siguienteId++;
    }
}

