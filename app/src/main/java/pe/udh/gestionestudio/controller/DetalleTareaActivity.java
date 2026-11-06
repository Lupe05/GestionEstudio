package pe.udh.gestionestudio.controller;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import pe.udh.gestionestudio.R;

public class DetalleTareaActivity extends AppCompatActivity {

    TextView tvDetalleTitulo;
    TextView tvDetalleDescripcion;
    TextView tvDetalleAsignatura;
    TextView tvDetalleFecha;
    TextView tvDetallePrioridad;
    TextView tvDetalleEstado;

    Button btnVolverDetalle;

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

        btnVolverDetalle = findViewById(R.id.btnVolverDetalle);

        // Recibir los datos enviados mediante Intent
        tvDetalleTitulo.setText(getIntent().getStringExtra("titulo"));
        tvDetalleDescripcion.setText(getIntent().getStringExtra("descripcion"));
        tvDetalleAsignatura.setText(getIntent().getStringExtra("asignatura"));
        tvDetalleFecha.setText(getIntent().getStringExtra("fecha"));
        tvDetallePrioridad.setText(getIntent().getStringExtra("prioridad"));
        tvDetalleEstado.setText(getIntent().getStringExtra("estado"));

        btnVolverDetalle.setOnClickListener(v -> finish());
    }
}

