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

import java.util.ArrayList;
import java.util.Locale;

import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.model.Asignatura;
import pe.udh.gestionestudio.service.ServicioTarea;

public class TareaActivity extends AppCompatActivity {

    private EditText etTituloTarea;
    private EditText etDescripcionTarea;
    private Spinner spAsignaturaTarea;
    private DatePicker dpFechaLimite;
    private RadioGroup rgPrioridad;
    private Button btnGuardarTarea;
    private Button btnVolverTarea;

    private DatabaseHelper databaseHelper;
    private ServicioTarea servicioTarea;

    private ArrayList<Asignatura> listaAsignaturas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tarea);

        etTituloTarea = findViewById(R.id.etTituloTarea);
        etDescripcionTarea = findViewById(R.id.etDescripcionTarea);
        spAsignaturaTarea = findViewById(R.id.spAsignaturaTarea);
        dpFechaLimite = findViewById(R.id.dpFechaLimite);
        rgPrioridad = findViewById(R.id.rgPrioridad);
        btnGuardarTarea = findViewById(R.id.btnGuardarTarea);
        btnVolverTarea = findViewById(R.id.btnVolverTarea);

        databaseHelper = new DatabaseHelper(this);
        servicioTarea = new ServicioTarea(databaseHelper);

        cargarAsignaturas();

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

    private void cargarAsignaturas() {

        listaAsignaturas = databaseHelper.obtenerAsignaturas();

        ArrayList<String> nombres = new ArrayList<>();

        nombres.add("Seleccionar asignatura");

        for (Asignatura asignatura : listaAsignaturas) {
            nombres.add(asignatura.getNombre());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                nombres
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spAsignaturaTarea.setAdapter(adapter);
    }

    private void guardarTarea() {

        String titulo = etTituloTarea.getText().toString().trim();

        String descripcion = etDescripcionTarea.getText().toString().trim();

        String asignatura = spAsignaturaTarea.getSelectedItem().toString();

        int prioridadSeleccionada = rgPrioridad.getCheckedRadioButtonId();

        String prioridad = null;

        if (prioridadSeleccionada == R.id.rbAlta) {
            prioridad = "Alta";
        } else if (prioridadSeleccionada == R.id.rbMedia) {
            prioridad = "Media";
        } else if (prioridadSeleccionada == R.id.rbBaja) {
            prioridad = "Baja";
        }

        int dia = dpFechaLimite.getDayOfMonth();
        int mes = dpFechaLimite.getMonth() + 1;
        int anio = dpFechaLimite.getYear();

        String fecha = String.format(
                Locale.getDefault(),
                "%02d/%02d/%04d",
                dia,
                mes,
                anio
        );

        long resultado = servicioTarea.registrarTarea(
                titulo,
                descripcion,
                asignatura,
                fecha,
                prioridad
        );

        if (resultado == ServicioTarea.ERROR_TITULO) {
            etTituloTarea.setError("Ingrese el título de la tarea");
            etTituloTarea.requestFocus();
            return;
        }

        if (resultado == ServicioTarea.ERROR_DESCRIPCION) {
            etDescripcionTarea.setError("Ingrese una descripción");
            etDescripcionTarea.requestFocus();
            return;
        }

        if (resultado == ServicioTarea.ERROR_ASIGNATURA) {
            Toast.makeText(
                    this,
                    "Seleccione una asignatura",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (resultado == ServicioTarea.ERROR_FECHA) {
            Toast.makeText(
                    this,
                    "Ingrese una fecha válida",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (resultado == ServicioTarea.ERROR_PRIORIDAD) {
            Toast.makeText(
                    this,
                    "Seleccione una prioridad",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (resultado == -1) {
            Toast.makeText(
                    this,
                    "Error al registrar la tarea",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Toast.makeText(
                this,
                "Tarea registrada correctamente",
                Toast.LENGTH_LONG
        ).show();

        etTituloTarea.setText("");
        etDescripcionTarea.setText("");
        spAsignaturaTarea.setSelection(0);
        rgPrioridad.clearCheck();
    }
}
