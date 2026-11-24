package pe.udh.gestionestudio.controller;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.model.SesionPomodoro;
import pe.udh.gestionestudio.service.ServicioPomodoro;

import java.util.ArrayList;

public class HistorialPomodoroActivity extends AppCompatActivity {

    private ServicioPomodoro servicioPomodoro;
    private ListView lvHistorial;
    private TextView tvTotalSesiones;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial_pomodoro);

        lvHistorial = findViewById(R.id.lvHistorialPomodoro);
        tvTotalSesiones = findViewById(R.id.tvTotalSesiones);

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        servicioPomodoro = new ServicioPomodoro(dbHelper);

        cargarHistorial();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (servicioPomodoro != null) {
            cargarHistorial();
        }
    }

    private void cargarHistorial() {
        ArrayList<SesionPomodoro> sesiones =
                servicioPomodoro.obtenerHistorial();

        tvTotalSesiones.setText("Registros: " + sesiones.size());

        ArrayList<String> elementos = new ArrayList<>();

        for (SesionPomodoro sesion : sesiones) {
            String registro =
                    "Tipo: " + sesion.getTipo() + "\n" +
                            "Fecha: " + sesion.getFecha() + "\n" +
                            "Duración: " + sesion.getDuracion() + " minutos\n" +
                            "Estado: " + sesion.getEstado();

            elementos.add(registro);
        }

        if (elementos.isEmpty()) {
            elementos.add("Todavía no hay sesiones registradas.");
        }

        ArrayAdapter<String> adaptador = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                elementos
        );

        lvHistorial.setAdapter(adaptador);
    }
}
