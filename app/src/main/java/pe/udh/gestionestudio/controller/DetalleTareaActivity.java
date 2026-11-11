package pe.udh.gestionestudio.controller;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import pe.udh.gestionestudio.R;

public class DetalleTareaActivity extends AppCompatActivity {

    private TextView tvDetalleTitulo;
    private TextView tvDetalleDescripcion;
    private TextView tvDetalleAsignatura;
    private TextView tvDetalleFecha;
    private TextView tvDetallePrioridad;
    private TextView tvDetalleEstado;

    private Button btnVolverDetalle;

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

        Bundle datos = getIntent().getExtras();

        if (datos != null) {

            String titulo = datos.getString("titulo", "");
            String descripcion = datos.getString("descripcion", "");
            String asignatura = datos.getString("asignatura", "");
            String fecha = datos.getString("fecha", "");
            String prioridad = datos.getString("prioridad", "");
            String estado = datos.getString("estado", "");

            tvDetalleTitulo.setText(titulo);
            tvDetalleDescripcion.setText(descripcion);
            tvDetalleAsignatura.setText("Asignatura: " + asignatura);
            tvDetalleFecha.setText("Fecha límite: " + fecha);
            tvDetallePrioridad.setText("Prioridad: " + prioridad);
            tvDetalleEstado.setText("Estado: " + estado);
        }

        btnVolverDetalle.setOnClickListener(v -> finish());
    }
}
