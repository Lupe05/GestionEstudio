package pe.udh.gestionestudio.controller;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.model.Asignatura;

public class AsignaturaActivity extends AppCompatActivity {

    EditText etNombreAsignatura, etDescripcion;
    Spinner spTipoAsignatura;
    DatePicker dpFechaInicio;
    Button btnGuardarAsignatura, btnVolverInicio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_asignatura);

        // Vincular controles
        etNombreAsignatura = findViewById(R.id.etNombreAsignatura);
        etDescripcion = findViewById(R.id.etDescripcion);
        spTipoAsignatura = findViewById(R.id.spTipoAsignatura);
        dpFechaInicio = findViewById(R.id.dpFechaInicio);
        btnGuardarAsignatura = findViewById(R.id.btnGuardarAsignatura);
        btnVolverInicio = findViewById(R.id.btnVolverInicio);

        // Configurar opciones del Spinner
        configurarSpinner();

        // Botón guardar
        btnGuardarAsignatura.setOnClickListener(v -> guardarAsignatura());

        // Botón volver
        btnVolverInicio.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AsignaturaActivity.this,
                    InicioActivity.class
            );

            startActivity(intent);
            finish();
        });
    }

    private void configurarSpinner() {

        String[] tipos = {
                "Seleccionar tipo",
                "Asignatura",
                "Proyecto"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                tipos
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spTipoAsignatura.setAdapter(adapter);
    }

    private void guardarAsignatura() {

        // Obtener datos del formulario
        String nombre = etNombreAsignatura.getText()
                .toString().trim();

        String descripcion = etDescripcion.getText()
                .toString().trim();

        String tipo = spTipoAsignatura.getSelectedItem().toString();

        // Validar nombre
        if (nombre.isEmpty()) {
            etNombreAsignatura.setError("Ingrese el nombre de la asignatura");
            etNombreAsignatura.requestFocus();
            return;
        }

        // Validar descripción
        if (descripcion.isEmpty()) {
            etDescripcion.setError("Ingrese una descripción");
            etDescripcion.requestFocus();
            return;
        }

        // Validar tipo
        if (spTipoAsignatura.getSelectedItemPosition() == 0) {
            Toast.makeText(
                    this,
                    "Seleccione el tipo de actividad",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Obtener fecha seleccionada
        int dia = dpFechaInicio.getDayOfMonth();
        int mes = dpFechaInicio.getMonth() + 1;
        int anio = dpFechaInicio.getYear();

        String fecha = String.format(
                java.util.Locale.getDefault(),
                "%02d/%02d/%04d",
                dia,
                mes,
                anio
        );

        // Crear objeto utilizando el modelo existente
        Asignatura asignatura = new Asignatura(
                1,
                nombre,
                descripcion,
                tipo,
                fecha
        );

        // Mostrar confirmación
        Toast.makeText(
                this,
                "Asignatura registrada: " + asignatura.getNombre(),
                Toast.LENGTH_LONG
        ).show();

        // Limpiar formulario
        limpiarFormulario();
    }

    private void limpiarFormulario() {

        etNombreAsignatura.setText("");
        etDescripcion.setText("");
        spTipoAsignatura.setSelection(0);
    }
}


