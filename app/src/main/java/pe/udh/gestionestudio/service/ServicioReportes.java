package pe.udh.gestionestudio.service;

import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.model.SesionPomodoro;
import pe.udh.gestionestudio.model.Tarea;
import pe.udh.gestionestudio.model.Objetivo;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class ServicioReportes {

    private final DatabaseHelper dbHelper;

    private final SimpleDateFormat formatoFecha =
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    public ServicioReportes(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    // Obtener el tiempo total de concentración de una semana.
    public int obtenerMinutosSemanales(Date fecha) {

        int total = 0;

        Calendar inicio = obtenerInicioSemana(fecha);
        Calendar fin = (Calendar) inicio.clone();
        fin.add(Calendar.DAY_OF_MONTH, 7);

        ArrayList<SesionPomodoro> sesiones =
                dbHelper.obtenerSesionesPomodoro();

        for (SesionPomodoro sesion : sesiones) {

            if (!"Concentración".equalsIgnoreCase(sesion.getTipo())
                    || !"Completada".equalsIgnoreCase(sesion.getEstado())) {
                continue;
            }

            try {
                Date fechaSesion = formatoFecha.parse(sesion.getFecha());

                if (fechaSesion != null
                        && !fechaSesion.before(inicio.getTime())
                        && fechaSesion.before(fin.getTime())) {

                    total += sesion.getDuracion();
                }

            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        return total;
    }

    // Obtener minutos semanales agrupados por asignatura.
    public Map<String, Integer> obtenerMinutosPorAsignatura(Date fecha) {

        Map<String, Integer> resultados = new LinkedHashMap<>();

        Calendar inicio = obtenerInicioSemana(fecha);
        Calendar fin = (Calendar) inicio.clone();
        fin.add(Calendar.DAY_OF_MONTH, 7);

        ArrayList<SesionPomodoro> sesiones =
                dbHelper.obtenerSesionesPomodoro();

        for (SesionPomodoro sesion : sesiones) {

            if (!"Concentración".equalsIgnoreCase(sesion.getTipo())
                    || !"Completada".equalsIgnoreCase(sesion.getEstado())
                    || sesion.getIdTarea() <= 0) {
                continue;
            }

            try {
                Date fechaSesion = formatoFecha.parse(sesion.getFecha());

                if (fechaSesion == null
                        || fechaSesion.before(inicio.getTime())
                        || !fechaSesion.before(fin.getTime())) {
                    continue;
                }

                Tarea tarea =
                        dbHelper.obtenerTareaPorId(sesion.getIdTarea());

                if (tarea != null) {

                    String asignatura = tarea.getAsignatura();

                    if (asignatura == null || asignatura.trim().isEmpty()) {
                        asignatura = "Sin asignatura";
                    }

                    int minutosActuales = resultados.containsKey(asignatura)
                            ? resultados.get(asignatura) : 0;

                    resultados.put(
                            asignatura,
                            minutosActuales + sesion.getDuracion()
                    );
                }

            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        return resultados;
    }

    // Obtener minutos semanales agrupados por tarea.
    public Map<String, Integer> obtenerMinutosPorTarea(Date fecha) {

        Map<String, Integer> resultados = new LinkedHashMap<>();

        Calendar inicio = obtenerInicioSemana(fecha);
        Calendar fin = (Calendar) inicio.clone();
        fin.add(Calendar.DAY_OF_MONTH, 7);

        ArrayList<SesionPomodoro> sesiones =
                dbHelper.obtenerSesionesPomodoro();

        for (SesionPomodoro sesion : sesiones) {

            if (!"Concentración".equalsIgnoreCase(sesion.getTipo())
                    || !"Completada".equalsIgnoreCase(sesion.getEstado())
                    || sesion.getIdTarea() <= 0) {
                continue;
            }

            try {
                Date fechaSesion = formatoFecha.parse(sesion.getFecha());

                if (fechaSesion == null
                        || fechaSesion.before(inicio.getTime())
                        || !fechaSesion.before(fin.getTime())) {
                    continue;
                }

                Tarea tarea =
                        dbHelper.obtenerTareaPorId(sesion.getIdTarea());

                if (tarea != null) {

                    String nombreTarea = tarea.getTitulo();

                    int minutosActuales = resultados.containsKey(nombreTarea)
                            ? resultados.get(nombreTarea) : 0;

                    resultados.put(
                            nombreTarea,
                            minutosActuales + sesion.getDuracion()
                    );
                }

            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        return resultados;
    }

    // Obtener el cumplimiento de los objetivos semanales por asignatura.
    public Map<String, String> obtenerCumplimientoObjetivos(Date fecha) {

        Map<String, String> resultados = new LinkedHashMap<>();

        ArrayList<Objetivo> objetivos = dbHelper.obtenerObjetivos();

        Map<String, Integer> minutosPorAsignatura =
                obtenerMinutosPorAsignatura(fecha);

        for (Objetivo objetivo : objetivos) {

            String asignatura = objetivo.getNombreAsignatura();

            if (asignatura == null || asignatura.trim().isEmpty()) {
                asignatura = "Asignatura sin nombre";
            }

            int minutosReales = minutosPorAsignatura.containsKey(asignatura)
                    ? minutosPorAsignatura.get(asignatura) : 0;

            int minutosObjetivo =
                    (int) Math.round(objetivo.getHorasSemanales() * 60);

            double porcentaje = minutosObjetivo > 0
                    ? (minutosReales * 100.0) / minutosObjetivo : 0;

            int minutosFaltantes =
                    Math.max(0, minutosObjetivo - minutosReales);

            String resultado =
                    "Meta: " + objetivo.getHorasSemanales() + " horas"
                            + "\nEstudiado: " + (minutosReales / 60) + " h "
                            + (minutosReales % 60) + " min"
                            + "\nFaltante: " + (minutosFaltantes / 60) + " h "
                            + (minutosFaltantes % 60) + " min"
                            + "\nCumplimiento: " + String.format(
                            Locale.getDefault(),
                            "%.1f%%",
                            porcentaje
                    );

            if (porcentaje >= 100) {
                resultado += "\n¡Objetivo alcanzado!";
            }

            resultados.put(asignatura, resultado);
        }

        return resultados;
    }

    // Calcular el inicio de la semana (lunes a las 00:00).
    private Calendar obtenerInicioSemana(Date fecha) {

        Calendar inicio = Calendar.getInstance();
        inicio.setTime(fecha);
        inicio.setFirstDayOfWeek(Calendar.MONDAY);
        inicio.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        inicio.set(Calendar.HOUR_OF_DAY, 0);
        inicio.set(Calendar.MINUTE, 0);
        inicio.set(Calendar.SECOND, 0);
        inicio.set(Calendar.MILLISECOND, 0);

        return inicio;
    }
}
