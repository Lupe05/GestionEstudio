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
import java.util.List;

import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.model.Tarea;
import pe.udh.gestionestudio.view.TareaAdapter;

public class ListaTareasActivity extends AppCompatActivity {

    private RecyclerView rvTareas;
    private Button btnVolverLista;
    private TareaAdapter tareaAdapter;
    private List<Tarea> listaTareas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_tareas);
        rvTareas = findViewById(R.id.rvTareas);
        btnVolverLista = findViewById(R.id.btnVolverLista);
        rvTareas.setLayoutManager(new LinearLayoutManager(this));
        cargarTareas();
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
        btnVolverLista.setOnClickListener(v -> {
            finish();
        });
    }private void cargarTareas() {

        listaTareas = new ArrayList<>();

        listaTareas.add(new Tarea(
                1,
                "Desarrollo de aplicación móvil",
                "Realizar la interfaz de usuario de la aplicación.",
                "Programación",
                "15/11/2026",
                "Alta",
                "Pendiente"
        ));

        listaTareas.add(new Tarea(
                2,
                "Resolver ejercicios",
                "Desarrollar los ejercicios de la unidad.",
                "Matemáticas",
                "17/11/2026",
                "Media",
                "Pendiente"
        ));

        listaTareas.add(new Tarea(
                3,
                "Diagrama de clases",
                "Diseñar el diagrama de clases del proyecto.",
                "Ingeniería de Software",
                "19/11/2026",
                "Alta",
                "En proceso"
        ));

        listaTareas.add(new Tarea(
                4,
                "Investigar metodología",
                "Buscar información sobre metodologías ágiles.",
                "Proyecto académico",
                "21/11/2026",
                "Baja",
                "Pendiente"
        ));

        listaTareas.add(new Tarea(
                5,
                "Preparar exposición",
                "Organizar el contenido para la presentación.",
                "Programación",
                "25/11/2026",
                "Media",
                "Completada"
        ));
    }@Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_lista, menu);
        return true;
    }@Override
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
