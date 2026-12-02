package pe.udh.gestionestudio.controller;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.view.ObjetivosActivity;

public class InicioActivity extends AppCompatActivity {

    private Button btnAsignaturas;
    private Button btnVerAsignaturas;
    private Button btnRegistrarTarea;
    private Button btnVerTareas;
    private Button btnPomodoro;
    private Button btnObjetivos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inicio);

        btnAsignaturas = findViewById(R.id.btnAsignaturas);
        btnVerAsignaturas = findViewById(R.id.btnVerAsignaturas);
        btnRegistrarTarea = findViewById(R.id.btnRegistrarTarea);
        btnVerTareas = findViewById(R.id.btnVerTareas);
        btnPomodoro = findViewById(R.id.btnPomodoro);
        btnObjetivos = findViewById(R.id.btnObjetivos);

        btnAsignaturas.setOnClickListener(v -> {
            Intent intent = new Intent(
                    InicioActivity.this,
                    AsignaturaActivity.class
            );
            startActivity(intent);
        });

        btnVerAsignaturas.setOnClickListener(v -> {
            Intent intent = new Intent(
                    InicioActivity.this,
                    ListaAsignaturasActivity.class
            );
            startActivity(intent);
        });

        btnRegistrarTarea.setOnClickListener(v -> {
            Intent intent = new Intent(
                    InicioActivity.this,
                    TareaActivity.class
            );
            startActivity(intent);
        });

        btnVerTareas.setOnClickListener(v -> {
            Intent intent = new Intent(
                    InicioActivity.this,
                    ListaTareasActivity.class
            );
            startActivity(intent);
        });

        btnPomodoro.setOnClickListener(v -> {
            Intent intent = new Intent(
                    InicioActivity.this,
                    PomodoroActivity.class
            );
            startActivity(intent);
        });

        btnObjetivos.setOnClickListener(v -> {
            Intent intent = new Intent(
                    InicioActivity.this,
                    ObjetivosActivity.class
            );
            startActivity(intent);
        });
    }
}
