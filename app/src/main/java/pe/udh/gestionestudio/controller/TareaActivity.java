package pe.udh.gestionestudio.controller;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.model.Tarea;

public class TareaActivity extends AppCompatActivity {

    EditText etTituloTarea, etDescripcionTarea;
    Spinner spAsignaturaTarea;
    DatePicker dpFechaLimite;
    RadioGroup rgPrioridad;

    Button btnGuardarTarea, btnVolverTarea;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tarea);

        // Vincular controles
        etTituloTarea = findViewById(R.id.etTituloTarea);
        etDescripcionTarea = findViewById(R.id.etDescripcionTarea);
        spAsignaturaTarea = findViewById(R.id.spAsignaturaTarea);
        dpFechaLimite = findViewById(R.id.dpFechaLimite);
        rgPrioridad = findViewById(R.id.rgPrioridad);

        btnGuardarTarea = findViewById(R.id.btnGuardarTarea);
        btnVolverTarea = findViewById(R.id.btnVolverTarea);

        configurarAsignaturas();

        btnGuardarTarea.setOnClickListener(v -> guardarTarea());

        btnVolverTarea.setOnClickListener(v -> {
            Intent intent = new Intent(
                    TareaActivity.this,
                    InicioActivity.class
            );

            startActivity(intent);
            finish();
        });
    }

    private void configurarAsignaturas() {

        String[] asignaturas = {
                "Seleccionar asignatura",
                "Programación",
                "Matemáticas",
                "Ingeniería de Software",
                "Proyecto académico"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                asignaturas
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spAsignaturaTarea.setAdapter(adapter);
    }

    private void guardarTarea() {

        String titulo = etTituloTarea.getText()
                .toString().trim();

        String descripcion = etDescripcionTarea.getText()
                .toString().trim();

        // Validar título
        if (titulo.isEmpty()) {
            etTituloTarea.setError("Ingrese el título de la tarea");
            etTituloTarea.requestFocus();
            return;
        }

        // Validar descripción
        if (descripcion.isEmpty()) {
            etDescripcionTarea.setError("Ingrese la descripción");
            etDescripcionTarea.requestFocus();
            return;
        }

        // Validar asignatura
        if (spAsignaturaTarea.getSelectedItemPosition() == 0) {
            Toast.makeText(
                    this,
                    "Seleccione una asignatura",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Validar prioridad
        int prioridadSeleccionada = rgPrioridad.getCheckedRadioButtonId();

        if (prioridadSeleccionada == -1) {
            Toast.makeText(
                    this,
                    "Seleccione la prioridad",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String prioridad;

        if (prioridadSeleccionada == R.id.rbAlta) {
            prioridad = "Alta";
        } else if (prioridadSeleccionada == R.id.rbMedia) {
            prioridad = "Media";
        } else {
            prioridad = "Baja";
        }

        // Obtener asignatura
        String asignatura = spAsignaturaTarea
                .getSelectedItem().toString();

        // Obtener fecha
        int dia = dpFechaLimite.getDayOfMonth();
        int mes = dpFechaLimite.getMonth() + 1;
        int anio = dpFechaLimite.getYear();

        String fecha = String.format(
                java.util.Locale.getDefault(),
                "%02d/%02d/%04d",
                dia,
                mes,
                anio
        );

        // Crear objeto usando el modelo existente
        Tarea tarea = new Tarea(
                1,
                titulo,
                descripcion,
                asignatura,
                fecha,
                prioridad,
                "Pendiente"
        );

        Toast.makeText(
                this,
                "Tarea registrada: " + tarea.getTitulo(),
                Toast.LENGTH_LONG
        ).show();

        limpiarFormulario();
    }

    private void limpiarFormulario() {

        etTituloTarea.setText("");
        etDescripcionTarea.setText("");
        spAsignaturaTarea.setSelection(0);
        rgPrioridad.clearCheck();
    }
}
