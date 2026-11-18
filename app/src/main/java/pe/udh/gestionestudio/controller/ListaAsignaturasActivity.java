
package pe.udh.gestionestudio.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.model.Asignatura;
import pe.udh.gestionestudio.view.AsignaturaAdapter;

public class ListaAsignaturasActivity extends AppCompatActivity {

    private RecyclerView rvAsignaturas;
    private TextView tvSinAsignaturas;
    private Button btnVolver;

    private AsignaturaAdapter adapter;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_asignaturas);

        databaseHelper = new DatabaseHelper(this);

        rvAsignaturas = findViewById(R.id.rvAsignaturas);
        tvSinAsignaturas = findViewById(R.id.tvSinAsignaturas);
        btnVolver = findViewById(R.id.btnVolver);

        rvAsignaturas.setLayoutManager(
                new LinearLayoutManager(this)
        );

        btnVolver.setOnClickListener(v -> finish());

        cargarAsignaturas();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarAsignaturas();
    }

    private void cargarAsignaturas() {

        ArrayList<Asignatura> asignaturas =
                databaseHelper.obtenerAsignaturas();

        if (asignaturas.isEmpty()) {

            tvSinAsignaturas.setVisibility(View.VISIBLE);
            rvAsignaturas.setVisibility(View.GONE);

        } else {

            tvSinAsignaturas.setVisibility(View.GONE);
            rvAsignaturas.setVisibility(View.VISIBLE);

            adapter = new AsignaturaAdapter(
                    asignaturas,
                    asignatura -> abrirDetalle(asignatura)
            );

            rvAsignaturas.setAdapter(adapter);
        }
    }

    private void abrirDetalle(Asignatura asignatura) {

        Intent intent = new Intent(
                ListaAsignaturasActivity.this,
                DetalleAsignaturaActivity.class
        );

        intent.putExtra(
                "idAsignatura",
                asignatura.getIdAsignatura()
        );

        startActivity(intent);
    }
}
