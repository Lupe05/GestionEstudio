package pe.udh.gestionestudio.controller;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import pe.udh.gestionestudio.R;

public class InicioActivity extends AppCompatActivity {
    private Button btnAsignaturas;
    private Button btnRegistrarTarea;
    private Button btnVerTareas;
    private Button btnPomodoro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inicio);
        btnAsignaturas = findViewById(R.id.btnAsignaturas);
        btnRegistrarTarea = findViewById(R.id.btnRegistrarTarea);
        btnVerTareas = findViewById(R.id.btnVerTareas);
        btnPomodoro = findViewById(R.id.btnPomodoro);

        btnAsignaturas.setOnClickListener(v -> {
            Intent intent = new Intent(
                    InicioActivity.this,
                    AsignaturaActivity.class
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
            Toast.makeText(
                    InicioActivity.this,
                    "Módulo Pomodoro",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }
}
