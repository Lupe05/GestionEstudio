package pe.udh.gestionestudio.controller;


import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import pe.udh.gestionestudio.R;

public class InicioActivity extends AppCompatActivity {

    Button btnAsignaturas;
    Button btnRegistrarTarea;
    Button btnVerTareas;
    Button btnPomodoro;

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


        btnVerTareas.setOnClickListener(v ->
                mostrarMensaje("Lista de tareas"));

        btnPomodoro.setOnClickListener(v ->
                mostrarMensaje("Temporizador Pomodoro"));
    }

    private void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }
}

