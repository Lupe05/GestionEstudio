package pe.udh.gestionestudio.controller;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.model.Tarea;
import pe.udh.gestionestudio.service.ServicioTarea;

public class DetalleTareaActivity extends AppCompatActivity {

    private TextView tvDetalleTitulo;
    private TextView tvDetalleDescripcion;
    private TextView tvDetalleAsignatura;
    private TextView tvDetalleFecha;
    private TextView tvDetallePrioridad;
    private TextView tvDetalleEstado;

    private Button btnEditarTarea;
    private Button btnEliminarTarea;
    private Button btnVolverDetalle;

    private DatabaseHelper databaseHelper;
    private ServicioTarea servicioTarea;

    private int idTarea;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_tarea);

        tvDetalleTitulo = findViewById(R.id.tvDetalleTitulo);
        tvDetalleDescripcion = findViewById(R.id.tvDetalleDescripcion);
        tvDetalleAsignatura = findViewById(R.id.tvDetalleAsignatura);
        tvDetalleFecha = findViewById(R.id.tvDetalleFecha);
        tvDetallePrioridad = findViewById(R.id.tvDetallePrioridad);
        tvDetalleEstado = findViewById(R.id.tvDetalleEstado);

        btnEditarTarea = findViewById(R.id.btnEditarTarea);
        btnEliminarTarea = findViewById(R.id.btnEliminarTarea);
        btnVolverDetalle = findViewById(R.id.btnVolverDetalle);

        databaseHelper = new DatabaseHelper(this);
        servicioTarea = new ServicioTarea(databaseHelper);

        idTarea = getIntent().getIntExtra("idTarea", -1);

        btnVolverDetalle.setOnClickListener(v -> finish());
        btnEditarTarea.setOnClickListener(v -> editarTarea());
        btnEliminarTarea.setOnClickListener(v -> confirmarEliminar());

        cargarDetalle();
    }

    private void cargarDetalle() {

        Tarea tarea = databaseHelper.obtenerTareaPorId(idTarea);

        if (tarea == null) {
            Toast.makeText(
                    this,
                    "No se encontró la tarea",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        tvDetalleTitulo.setText(tarea.getTitulo());
        tvDetalleDescripcion.setText(tarea.getDescripcion());
        tvDetalleAsignatura.setText("Asignatura: " + tarea.getAsignatura());
        tvDetalleFecha.setText("Fecha límite: " + tarea.getFechaLimite());
        tvDetallePrioridad.setText("Prioridad: " + tarea.getPrioridad());
        tvDetalleEstado.setText("Estado: " + tarea.getEstado());
    }

    private void editarTarea() {

        Tarea tarea = databaseHelper.obtenerTareaPorId(idTarea);

        if (tarea == null) {
            Toast.makeText(
                    this,
                    "No se encontró la tarea",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText etTitulo = crearCampo("Título", tarea.getTitulo());
        EditText etDescripcion = crearCampo("Descripción", tarea.getDescripcion());
        EditText etAsignatura = crearCampo("Asignatura", tarea.getAsignatura());
        EditText etFecha = crearCampo("Fecha límite", tarea.getFechaLimite());
        EditText etPrioridad = crearCampo("Prioridad", tarea.getPrioridad());
        EditText etEstado = crearCampo("Estado", tarea.getEstado());

        layout.addView(etTitulo);
        layout.addView(etDescripcion);
        layout.addView(etAsignatura);
        layout.addView(etFecha);
        layout.addView(etPrioridad);
        layout.addView(etEstado);

        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setTitle("Editar tarea")
                .setView(layout)
                .setPositiveButton("Guardar", null)
                .setNegativeButton("Cancelar", null)
                .create();

        dialogo.setOnShowListener(v -> {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {

                String titulo = etTitulo.getText().toString().trim();
                String descripcion = etDescripcion.getText().toString().trim();
                String asignatura = etAsignatura.getText().toString().trim();
                String fecha = etFecha.getText().toString().trim();
                String prioridad = etPrioridad.getText().toString().trim();
                String estado = etEstado.getText().toString().trim();

                int resultado = servicioTarea.actualizarTarea(
                        idTarea,
                        titulo,
                        descripcion,
                        asignatura,
                        fecha,
                        prioridad,
                        estado
                );

                if (resultado > 0) {

                    Toast.makeText(
                            this,
                            "Tarea actualizada correctamente",
                            Toast.LENGTH_SHORT
                    ).show();

                    cargarDetalle();
                    dialogo.dismiss();

                } else if (resultado == ServicioTarea.ERROR_TITULO) {

                    etTitulo.setError("El título es obligatorio");
                    etTitulo.requestFocus();

                } else if (resultado == ServicioTarea.ERROR_ID) {

                    Toast.makeText(
                            this,
                            "Identificador de tarea no válido",
                            Toast.LENGTH_SHORT
                    ).show();

                } else {

                    Toast.makeText(
                            this,
                            "Completa los campos obligatorios o verifica los datos",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });

        dialogo.show();
    }

    private EditText crearCampo(String pista, String valor) {

        EditText campo = new EditText(this);
        campo.setHint(pista);
        campo.setText(valor);

        campo.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        return campo;
    }

    private void confirmarEliminar() {

        new AlertDialog.Builder(this)
                .setTitle("Eliminar tarea")
                .setMessage("¿Estás seguro de que deseas eliminar esta tarea?")
                .setPositiveButton("Eliminar", (dialog, which) -> {

                    int resultado = servicioTarea.eliminarTarea(idTarea);

                    if (resultado > 0) {

                        Toast.makeText(
                                this,
                                "Tarea eliminada correctamente",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else {

                        Toast.makeText(
                                this,
                                "No se pudo eliminar la tarea",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
