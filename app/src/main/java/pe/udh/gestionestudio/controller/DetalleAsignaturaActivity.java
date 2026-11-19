package pe.udh.gestionestudio.controller;

import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.model.Asignatura;
import pe.udh.gestionestudio.service.ServicioAsignatura;

public class DetalleAsignaturaActivity extends AppCompatActivity {

    private TextView tvDetalleNombre;
    private TextView tvDetalleDescripcion;
    private TextView tvDetalleTipo;
    private TextView tvDetalleFecha;

    private Button btnVolver;
    private Button btnEditarAsignatura;
    private Button btnEliminarAsignatura;

    private DatabaseHelper databaseHelper;
    private ServicioAsignatura servicioAsignatura;

    private int idAsignatura;
    private String fechaCreacion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_asignatura);

        tvDetalleNombre = findViewById(R.id.tvDetalleNombre);
        tvDetalleDescripcion = findViewById(R.id.tvDetalleDescripcion);
        tvDetalleTipo = findViewById(R.id.tvDetalleTipo);
        tvDetalleFecha = findViewById(R.id.tvDetalleFecha);

        btnVolver = findViewById(R.id.btnVolver);
        btnEditarAsignatura = findViewById(R.id.btnEditarAsignatura);
        btnEliminarAsignatura = findViewById(R.id.btnEliminarAsignatura);

        databaseHelper = new DatabaseHelper(this);
        servicioAsignatura = new ServicioAsignatura(databaseHelper);

        idAsignatura = getIntent().getIntExtra("idAsignatura", -1);

        btnVolver.setOnClickListener(v -> finish());

        btnEditarAsignatura.setOnClickListener(v -> editarAsignatura());

        btnEliminarAsignatura.setOnClickListener(v -> confirmarEliminacion());

        cargarDetalle();
    }

    private void cargarDetalle() {

        Asignatura asignatura =
                databaseHelper.obtenerAsignaturaPorId(idAsignatura);

        if (asignatura == null) {

            Toast.makeText(
                    this,
                    "No se encontró la asignatura",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        tvDetalleNombre.setText(asignatura.getNombre());
        tvDetalleDescripcion.setText(asignatura.getDescripcion());
        tvDetalleTipo.setText(asignatura.getTipo());
        tvDetalleFecha.setText(asignatura.getFechaCreacion());

        fechaCreacion = asignatura.getFechaCreacion();
    }

    private void editarAsignatura() {

        EditText etNombre = new EditText(this);
        etNombre.setHint("Nombre de la asignatura");
        etNombre.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        );
        etNombre.setText(tvDetalleNombre.getText().toString());

        EditText etDescripcion = new EditText(this);
        etDescripcion.setHint("Descripción");
        etDescripcion.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        );
        etDescripcion.setText(tvDetalleDescripcion.getText().toString());

        EditText etTipo = new EditText(this);
        etTipo.setHint("Tipo de asignatura");
        etTipo.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        );
        etTipo.setText(tvDetalleTipo.getText().toString());

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (
                20 * getResources().getDisplayMetrics().density
        );

        layout.setPadding(padding, 0, padding, 0);

        layout.addView(etNombre);
        layout.addView(etDescripcion);
        layout.addView(etTipo);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Editar asignatura")
                .setView(layout)
                .setPositiveButton("Guardar", null)
                .setNegativeButton("Cancelar", (d, which) -> d.dismiss())
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String nombre =
                                etNombre.getText().toString().trim();

                        String descripcion =
                                etDescripcion.getText().toString().trim();

                        String tipo =
                                etTipo.getText().toString().trim();

                        if (nombre.isEmpty()) {
                            etNombre.setError("Ingrese el nombre");
                            etNombre.requestFocus();
                            return;
                        }

                        int resultado = servicioAsignatura.actualizarAsignatura(
                                idAsignatura,
                                nombre,
                                descripcion,
                                tipo,
                                fechaCreacion
                        );

                        if (resultado > 0) {

                            Toast.makeText(
                                    this,
                                    "Asignatura actualizada correctamente",
                                    Toast.LENGTH_SHORT
                            ).show();

                            cargarDetalle();
                            dialog.dismiss();

                        } else if (resultado == ServicioAsignatura.ERROR_ID) {

                            Toast.makeText(
                                    this,
                                    "Identificador de asignatura no válido",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            Toast.makeText(
                                    this,
                                    "No se pudo actualizar la asignatura",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
        });

        dialog.show();
    }

    private void confirmarEliminacion() {

        new AlertDialog.Builder(this)
                .setTitle("Eliminar asignatura")
                .setMessage(
                        "¿Estás seguro de que deseas eliminar esta asignatura?"
                )
                .setPositiveButton("Eliminar", (dialog, which) -> {

                    int resultado =
                            servicioAsignatura.eliminarAsignatura(idAsignatura);

                    if (resultado > 0) {

                        Toast.makeText(
                                this,
                                "Asignatura eliminada correctamente",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else if (resultado == -1) {

                        Toast.makeText(
                                this,
                                "No se puede eliminar esta asignatura porque tiene tareas asociadas",
                                Toast.LENGTH_LONG
                        ).show();

                    } else {

                        Toast.makeText(
                                this,
                                "No se pudo eliminar la asignatura",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancelar", (dialog, which) ->
                        dialog.dismiss())
                .show();
    }
}