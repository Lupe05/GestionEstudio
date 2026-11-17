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

import java.util.Locale;

import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.model.Asignatura;
import pe.udh.gestionestudio.model.AsignaturaLista;

public class AsignaturaActivity extends AppCompatActivity {

    private EditText etNombreAsignatura;
    private EditText etDescripcion;
    private Spinner spTipoAsignatura;
    private DatePicker dpFechaInicio;
    private Button btnGuardarAsignatura;
    private Button btnVolverInicio;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_asignatura);

        databaseHelper = new DatabaseHelper(this);

        etNombreAsignatura = findViewById(R.id.etNombreAsignatura);
        etDescripcion = findViewById(R.id.etDescripcion);
        spTipoAsignatura = findViewById(R.id.spTipoAsignatura);
        dpFechaInicio = findViewById(R.id.dpFechaInicio);
        btnGuardarAsignatura = findViewById(R.id.btnGuardarAsignatura);
        btnVolverInicio = findViewById(R.id.btnVolverInicio);

        String[] tipos = {
                "Seleccionar tipo",
                "Matemática",
                "Comunicación",
                "Ciencias",
                "Física",
                "Química",
                "Biología",
                "Historia",
                "Geografía",
                "Inglés",
                "Programación",
                "Base de Datos",
                "Ingeniería de Software",
                "Redes y Comunicaciones",
                "Inteligencia Artificial",
                "Seguridad Informática",
                "Proyecto",
                "Otros"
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

        btnGuardarAsignatura.setOnClickListener(v -> guardarAsignatura());

        btnVolverInicio.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AsignaturaActivity.this,
                    InicioActivity.class
            );

            startActivity(intent);
            finish();
        });
    }

    private void guardarAsignatura() {

        String nombre = etNombreAsignatura.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();

        if (nombre.isEmpty()) {
            etNombreAsignatura.setError(
                    "Ingrese el nombre de la asignatura"
            );
            etNombreAsignatura.requestFocus();
            return;
        }

        if (descripcion.isEmpty()) {
            etDescripcion.setError("Ingrese una descripción");
            etDescripcion.requestFocus();
            return;
        }

        if (spTipoAsignatura.getSelectedItemPosition() == 0) {
            Toast.makeText(
                    this,
                    "Seleccione un tipo de asignatura",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String tipo = spTipoAsignatura.getSelectedItem().toString();

        int dia = dpFechaInicio.getDayOfMonth();
        int mes = dpFechaInicio.getMonth() + 1;
        int anio = dpFechaInicio.getYear();

        String fecha = String.format(
                Locale.getDefault(),
                "%02d/%02d/%04d",
                dia,
                mes,
                anio
        );

        // Guardar directamente en SQLite
        long id = databaseHelper.insertarAsignatura(
                nombre,
                descripcion,
                tipo,
                fecha
        );

        if (id == -1) {
            Toast.makeText(
                    this,
                    "Error al guardar la asignatura",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Crear objeto con el ID generado por SQLite
        Asignatura asignatura = new Asignatura(
                (int) id,
                nombre,
                descripcion,
                tipo,
                fecha
        );

        // Mantener la lista en memoria temporalmente
        AsignaturaLista.agregar(asignatura);

        Toast.makeText(
                this,
                "Asignatura registrada: " + asignatura.getNombre(),
                Toast.LENGTH_LONG
        ).show();

        // Limpiar campos
        etNombreAsignatura.setText("");
        etDescripcion.setText("");
        spTipoAsignatura.setSelection(0);
    }
}
