package pe.udh.gestionestudio.controller;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.service.ServicioReportes;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class ReportesActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ServicioReportes servicioReportes;

    private TextView tvSemanaReporte;
    private TextView tvTotalConcentracion;
    private TextView tvCumplimientoObjetivos;

    private ListView lvReporteAsignaturas;
    private ListView lvReporteTareas;

    private Button btnSemanaAnterior;
    private Button btnSemanaSiguiente;

    private Calendar semanaSeleccionada;

    private SimpleDateFormat formatoFecha =
            new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reportes);

        tvSemanaReporte = findViewById(R.id.tvSemanaReporte);
        tvTotalConcentracion = findViewById(R.id.tvTotalConcentracion);

        lvReporteAsignaturas = findViewById(R.id.lvReporteAsignaturas);
        lvReporteTareas = findViewById(R.id.lvReporteTareas);

        btnSemanaAnterior = findViewById(R.id.btnSemanaAnterior);
        btnSemanaSiguiente = findViewById(R.id.btnSemanaSiguiente);

        dbHelper = new DatabaseHelper(this);
        servicioReportes = new ServicioReportes(dbHelper);

        agregarSeccionCumplimiento();

        semanaSeleccionada = Calendar.getInstance();
        semanaSeleccionada.setFirstDayOfWeek(Calendar.MONDAY);

        btnSemanaAnterior.setOnClickListener(v -> {
            semanaSeleccionada.add(Calendar.WEEK_OF_YEAR, -1);
            cargarReporte();
        });

        btnSemanaSiguiente.setOnClickListener(v -> {

            Calendar semanaActual = Calendar.getInstance();
            semanaActual.setFirstDayOfWeek(Calendar.MONDAY);

            Calendar siguiente =
                    (Calendar) semanaSeleccionada.clone();

            siguiente.add(Calendar.WEEK_OF_YEAR, 1);

            if (siguiente.get(Calendar.YEAR) < semanaActual.get(Calendar.YEAR)
                    || (siguiente.get(Calendar.YEAR) == semanaActual.get(Calendar.YEAR)
                    && siguiente.get(Calendar.WEEK_OF_YEAR)
                    <= semanaActual.get(Calendar.WEEK_OF_YEAR))) {

                semanaSeleccionada = siguiente;
                cargarReporte();
            }
        });

        cargarReporte();
    }

    // Crear visualmente la sección de cumplimiento.
    private void agregarSeccionCumplimiento() {

        ViewGroup contenedor =
                (ViewGroup) tvTotalConcentracion.getParent();

        if (!(contenedor instanceof LinearLayout)) {
            return;
        }

        int posicion = contenedor.indexOfChild(tvTotalConcentracion);

        TextView titulo = new TextView(this);
        titulo.setText("Cumplimiento de objetivos semanales");
        titulo.setTextSize(18);
        titulo.setTextColor(getResources().getColor(
                android.R.color.black
        ));
        titulo.setPadding(0, 25, 0, 10);

        tvCumplimientoObjetivos = new TextView(this);
        tvCumplimientoObjetivos.setTextSize(15);
        tvCumplimientoObjetivos.setTextColor(getResources().getColor(
                android.R.color.black
        ));
        tvCumplimientoObjetivos.setPadding(0, 10, 0, 20);

        contenedor.addView(titulo, posicion + 1);
        contenedor.addView(tvCumplimientoObjetivos, posicion + 2);
    }

    private void cargarReporte() {

        Calendar inicio = (Calendar) semanaSeleccionada.clone();

        inicio.setFirstDayOfWeek(Calendar.MONDAY);
        inicio.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        inicio.set(Calendar.HOUR_OF_DAY, 0);
        inicio.set(Calendar.MINUTE, 0);
        inicio.set(Calendar.SECOND, 0);
        inicio.set(Calendar.MILLISECOND, 0);

        Calendar fin = (Calendar) inicio.clone();
        fin.add(Calendar.DAY_OF_MONTH, 6);

        String textoSemana = "Semana del "
                + formatoFecha.format(inicio.getTime())
                + " al "
                + formatoFecha.format(fin.getTime());

        tvSemanaReporte.setText(textoSemana);

        Date fechaConsulta = semanaSeleccionada.getTime();

        int minutosTotales =
                servicioReportes.obtenerMinutosSemanales(fechaConsulta);

        int horas = minutosTotales / 60;
        int minutos = minutosTotales % 60;

        tvTotalConcentracion.setText(
                horas + " horas " + minutos + " minutos"
        );

        cargarAsignaturas(fechaConsulta);
        cargarTareas(fechaConsulta);
        cargarCumplimientoObjetivos(fechaConsulta);
    }

    private void cargarAsignaturas(Date fecha) {

        Map<String, Integer> resultados =
                servicioReportes.obtenerMinutosPorAsignatura(fecha);

        ArrayList<String> elementos = new ArrayList<>();

        for (Map.Entry<String, Integer> entrada : resultados.entrySet()) {

            elementos.add(
                    entrada.getKey() + "\n"
                            + convertirTiempo(entrada.getValue())
            );
        }

        if (elementos.isEmpty()) {
            elementos.add("No hay tiempo registrado por asignatura.");
        }

        ArrayAdapter<String> adaptador = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                elementos
        );

        lvReporteAsignaturas.setAdapter(adaptador);
        ajustarAlturaLista(lvReporteAsignaturas);
    }

    private void cargarTareas(Date fecha) {

        Map<String, Integer> resultados =
                servicioReportes.obtenerMinutosPorTarea(fecha);

        ArrayList<String> elementos = new ArrayList<>();

        for (Map.Entry<String, Integer> entrada : resultados.entrySet()) {

            elementos.add(
                    entrada.getKey() + "\n"
                            + convertirTiempo(entrada.getValue())
            );
        }

        if (elementos.isEmpty()) {
            elementos.add("No hay tiempo registrado por tarea.");
        }

        ArrayAdapter<String> adaptador = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                elementos
        );

        lvReporteTareas.setAdapter(adaptador);
        ajustarAlturaLista(lvReporteTareas);
    }

    // Mostrar el porcentaje de cumplimiento de cada objetivo.
    private void cargarCumplimientoObjetivos(Date fecha) {

        Map<String, String> resultados =
                servicioReportes.obtenerCumplimientoObjetivos(fecha);

        StringBuilder texto = new StringBuilder();

        if (resultados.isEmpty()) {

            texto.append(
                    "Todavía no tienes objetivos semanales registrados."
            );

        } else {

            for (Map.Entry<String, String> entrada :
                    resultados.entrySet()) {

                texto.append("Asignatura: ")
                        .append(entrada.getKey())
                        .append("\n")
                        .append(entrada.getValue())
                        .append("\n\n");
            }
        }

        tvCumplimientoObjetivos.setText(texto.toString());
    }

    private String convertirTiempo(int minutos) {

        int horas = minutos / 60;
        int minutosRestantes = minutos % 60;

        return horas + " horas " + minutosRestantes + " minutos";
    }

    private void ajustarAlturaLista(ListView lista) {

        ArrayAdapter adaptador =
                (ArrayAdapter) lista.getAdapter();

        if (adaptador == null || adaptador.getCount() == 0) {
            return;
        }

        int alturaTotal = 0;

        for (int i = 0; i < adaptador.getCount(); i++) {

            View elemento = adaptador.getView(i, null, lista);

            elemento.measure(
                    0,
                    View.MeasureSpec.makeMeasureSpec(
                            0,
                            View.MeasureSpec.UNSPECIFIED
                    )
            );

            alturaTotal += elemento.getMeasuredHeight();
        }

        ViewGroup.LayoutParams parametros =
                lista.getLayoutParams();

        parametros.height = alturaTotal
                + (lista.getDividerHeight()
                * (adaptador.getCount() - 1));

        lista.setLayoutParams(parametros);
        lista.requestLayout();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
