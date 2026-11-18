package pe.udh.gestionestudio.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.model.Tarea;
import pe.udh.gestionestudio.view.TareaAdapter;

public class ListaTareasActivity extends AppCompatActivity {

    private RecyclerView rvTareas;
    private Button btnVolverLista;

    private TareaAdapter tareaAdapter;
    private ArrayList<Tarea> listaTareas;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_tareas);

        rvTareas = findViewById(R.id.rvTareas);
        btnVolverLista = findViewById(R.id.btnVolverLista);

        databaseHelper = new DatabaseHelper(this);

        rvTareas.setLayoutManager(new LinearLayoutManager(this));

        btnVolverLista.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarTareas();
    }

    private void cargarTareas() {

        listaTareas = databaseHelper.obtenerTareas();

        tareaAdapter = new TareaAdapter(listaTareas, tarea -> {

            Intent intent = new Intent(
                    ListaTareasActivity.this,
                    DetalleTareaActivity.class
            );

            intent.putExtra("titulo", tarea.getTitulo());
            intent.putExtra("descripcion", tarea.getDescripcion());
            intent.putExtra("asignatura", tarea.getAsignatura());
            intent.putExtra("fecha", tarea.getFechaLimite());
            intent.putExtra("prioridad", tarea.getPrioridad());
            intent.putExtra("estado", tarea.getEstado());

            startActivity(intent);
        });

        rvTareas.setAdapter(tareaAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_lista, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menuInicio) {

            Intent intent = new Intent(
                    ListaTareasActivity.this,
                    InicioActivity.class
            );

            startActivity(intent);
            finish();

            return true;
        }

        if (id == R.id.menuRegistrarTarea) {

            Intent intent = new Intent(
                    ListaTareasActivity.this,
                    TareaActivity.class
            );

            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
