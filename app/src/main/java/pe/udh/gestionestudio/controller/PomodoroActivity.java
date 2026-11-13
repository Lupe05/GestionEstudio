package pe.udh.gestionestudio.controller;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import pe.udh.gestionestudio.R;

import java.util.Locale;

public class PomodoroActivity extends AppCompatActivity {

    private TextView tvTiempo;
    private TextView tvEstado;
    private TextView tvSesiones;

    private Button btnIniciar;
    private Button btnPausar;
    private Button btnReiniciar;

    private CountDownTimer temporizador;

    private static final long TIEMPO_TRABAJO = 25 * 60 * 1000;
    private static final long DESCANSO_CORTO = 5 * 60 * 1000;
    private static final long DESCANSO_LARGO = 15 * 60 * 1000;

    private long tiempoRestante = TIEMPO_TRABAJO;

    private int sesionesCompletadas = 0;

    private boolean enDescanso = false;
    private boolean descansoLargo = false;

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

        actualizarInterfaz();

        btnIniciar.setOnClickListener(v -> iniciarTemporizador());

        btnPausar.setOnClickListener(v -> pausarTemporizador());

        btnReiniciar.setOnClickListener(v -> reiniciarTemporizador());
    }

    private void iniciarTemporizador() {

        if (temporizador != null) {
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

                    // El descanso comienza automáticamente.
                    iniciarTemporizador();

                } else {

                    enDescanso = false;
                    descansoLargo = false;
                    tiempoRestante = TIEMPO_TRABAJO;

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
    }
}
