package pe.udh.gestionestudio.controller;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.model.Asignatura;

public class DetalleAsignaturaActivity extends AppCompatActivity {

    private TextView tvDetalleNombre;
    private TextView tvDetalleDescripcion;
    private TextView tvDetalleTipo;
    private TextView tvDetalleFecha;

    private Button btnVolver;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_asignatura);

        tvDetalleNombre = findViewById(R.id.tvDetalleNombre);
        tvDetalleDescripcion = findViewById(R.id.tvDetalleDescripcion);
        tvDetalleTipo = findViewById(R.id.tvDetalleTipo);
        tvDetalleFecha = findViewById(R.id.tvDetalleFecha);

        btnVolver = findViewById(R.id.btnVolver);

        databaseHelper = new DatabaseHelper(this);

        btnVolver.setOnClickListener(v -> finish());

        int id = getIntent().getIntExtra("idAsignatura", -1);

        cargarDetalle(id);
    }

    private void cargarDetalle(int id) {

        Asignatura asignatura =
                databaseHelper.obtenerAsignaturaPorId(id);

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
    }
}
