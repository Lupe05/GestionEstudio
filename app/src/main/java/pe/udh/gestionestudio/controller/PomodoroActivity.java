package pe.udh.gestionestudio.controller;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.model.Tarea;
import pe.udh.gestionestudio.service.ServicioPomodoro;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class PomodoroActivity extends AppCompatActivity {

    private TextView tvTiempo;
    private TextView tvEstado;
    private TextView tvSesiones;

    private Button btnIniciar;
    private Button btnPausar;
    private Button btnReiniciar;
    private Button btnHistorial;

    private CountDownTimer temporizador;

    private ServicioPomodoro servicioPomodoro;
    private DatabaseHelper dbHelper;

    private static final long TIEMPO_TRABAJO = 25 * 60 * 1000;
    private static final long DESCANSO_CORTO = 5 * 60 * 1000;
    private static final long DESCANSO_LARGO = 15 * 60 * 1000;

    private long tiempoRestante = TIEMPO_TRABAJO;

    private int sesionesCompletadas = 0;

    private boolean enDescanso = false;
    private boolean descansoLargo = false;

    private int idTareaSeleccionada = -1;
    private String nombreTareaSeleccionada = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pomodoro);

        tvTiempo = findViewById(R.id.tvTiempo);
        tvEstado = findViewById(R.id.tvEstado);
        tvSesiones = findViewById(R.id.tvSesiones);

        btnIniciar = findViewById(R.id.btnIniciar);
        btnPausar = findViewById(R.id.btnPausar);
        btnReiniciar = findViewById(R.id.btnReiniciar);
        btnHistorial = findViewById(R.id.btnHistorial);

        dbHelper = new DatabaseHelper(this);
        servicioPomodoro = new ServicioPomodoro(dbHelper);

        actualizarInterfaz();

        btnIniciar.setOnClickListener(v -> iniciarTemporizador());

        btnPausar.setOnClickListener(v -> pausarTemporizador());

        btnReiniciar.setOnClickListener(v -> reiniciarTemporizador());

        btnHistorial.setOnClickListener(v -> {
            Intent intent = new Intent(
                    PomodoroActivity.this,
                    HistorialPomodoroActivity.class
            );
            startActivity(intent);
        });
    }

    private void iniciarTemporizador() {

        if (temporizador != null) {
            return;
        }

        // Durante el descanso no es necesario seleccionar una tarea.
        if (!enDescanso && idTareaSeleccionada == -1) {
            mostrarSeleccionTarea();
            return;
        }

        temporizador = new CountDownTimer(tiempoRestante, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {
                tiempoRestante = millisUntilFinished;
                actualizarInterfaz();
            }

            @Override
            public void onFinish() {

                temporizador = null;
                tiempoRestante = 0;

                if (!enDescanso) {

                    registrarSesion(
                            25,
                            "Concentración",
                            "Completada",
                            idTareaSeleccionada
                    );

                    sesionesCompletadas++;

                    descansoLargo = sesionesCompletadas % 4 == 0;
                    enDescanso = true;

                    tiempoRestante = descansoLargo
                            ? DESCANSO_LARGO
                            : DESCANSO_CORTO;

                    actualizarInterfaz();

                    Toast.makeText(
                            PomodoroActivity.this,
                            descansoLargo
                                    ? "¡Cuatro sesiones completadas! Descanso largo."
                                    : "¡Sesión completada! Hora de descansar.",
                            Toast.LENGTH_LONG
                    ).show();

                    iniciarTemporizador();

                } else {

                    registrarSesion(
                            descansoLargo ? 15 : 5,
                            descansoLargo
                                    ? "Descanso largo"
                                    : "Descanso corto",
                            "Completada",
                            -1
                    );

                    enDescanso = false;
                    descansoLargo = false;
                    tiempoRestante = TIEMPO_TRABAJO;

                    // La siguiente concentración requiere elegir otra tarea.
                    idTareaSeleccionada = -1;
                    nombreTareaSeleccionada = "";

                    actualizarInterfaz();

                    Toast.makeText(
                            PomodoroActivity.this,
                            "Descanso terminado. ¡Listo para estudiar!",
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

        }.start();

        actualizarInterfaz();
    }

    private void mostrarSeleccionTarea() {

        ArrayList<Tarea> tareas = dbHelper.obtenerTareas();

        if (tareas == null || tareas.isEmpty()) {
            Toast.makeText(
                    this,
                    "Primero debes registrar una tarea.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        ArrayList<Tarea> tareasDisponibles = new ArrayList<>();
        ArrayList<String> nombresTareas = new ArrayList<>();

        for (Tarea tarea : tareas) {
            if (!"Completada".equalsIgnoreCase(tarea.getEstado())) {
                tareasDisponibles.add(tarea);
                nombresTareas.add(tarea.getTitulo());
            }
        }

        if (tareasDisponibles.isEmpty()) {
            Toast.makeText(
                    this,
                    "No tienes tareas pendientes para estudiar.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        String[] opciones = nombresTareas.toArray(new String[0]);

        new AlertDialog.Builder(this)
                .setTitle("Selecciona la tarea que estudiarás")
                .setItems(opciones, (dialog, which) -> {

                    Tarea tareaSeleccionada = tareasDisponibles.get(which);

                    idTareaSeleccionada = tareaSeleccionada.getIdTarea();
                    nombreTareaSeleccionada = tareaSeleccionada.getTitulo();

                    Toast.makeText(
                            this,
                            "Tarea seleccionada: " + nombreTareaSeleccionada,
                            Toast.LENGTH_SHORT
                    ).show();

                    iniciarTemporizador();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void registrarSesion(
            int duracion,
            String tipo,
            String estado,
            int idTarea
    ) {

        String fecha = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());

        boolean guardado = servicioPomodoro.registrarSesion(
                fecha,
                duracion,
                tipo,
                estado,
                idTarea
        );

        if (!guardado) {
            Toast.makeText(
                    this,
                    "No se pudo guardar la sesión.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void pausarTemporizador() {

        if (temporizador != null) {
            temporizador.cancel();
            temporizador = null;

            actualizarInterfaz();

            Toast.makeText(
                    this,
                    "Temporizador pausado",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void reiniciarTemporizador() {

        if (temporizador != null) {
            temporizador.cancel();
            temporizador = null;
        }

        tiempoRestante = TIEMPO_TRABAJO;
        sesionesCompletadas = 0;
        enDescanso = false;
        descansoLargo = false;

        idTareaSeleccionada = -1;
        nombreTareaSeleccionada = "";

        actualizarInterfaz();

        Toast.makeText(
                this,
                "Temporizador reiniciado",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void actualizarInterfaz() {

        int minutos = (int) (tiempoRestante / 1000) / 60;
        int segundos = (int) (tiempoRestante / 1000) % 60;

        String tiempo = String.format(
                Locale.getDefault(),
                "%02d:%02d",
                minutos,
                segundos
        );

        tvTiempo.setText(tiempo);

        if (enDescanso) {

            tvEstado.setText(
                    descansoLargo
                            ? "DESCANSO LARGO"
                            : "TIEMPO DE DESCANSO"
            );

        } else if (!nombreTareaSeleccionada.isEmpty()) {

            tvEstado.setText(
                    "CONCENTRACIÓN: " + nombreTareaSeleccionada
            );

        } else {

            tvEstado.setText("TIEMPO DE CONCENTRACIÓN");
        }

        tvSesiones.setText(
                "Sesiones completadas: " + sesionesCompletadas
        );

        btnIniciar.setEnabled(temporizador == null);
        btnPausar.setEnabled(temporizador != null);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (temporizador != null) {
            temporizador.cancel();
            temporizador = null;
        }

        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
