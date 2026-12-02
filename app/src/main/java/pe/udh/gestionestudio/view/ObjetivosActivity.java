package pe.udh.gestionestudio.view;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import pe.udh.gestionestudio.DatabaseHelper;
import pe.udh.gestionestudio.R;
import pe.udh.gestionestudio.model.Asignatura;
import pe.udh.gestionestudio.model.Objetivo;
import pe.udh.gestionestudio.service.ServicioObjetivo;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class ObjetivosActivity extends Activity {

    private Spinner spinnerAsignaturas;
    private EditText editHoras;
    private Button btnGuardar;
    private Button btnActualizar;
    private Button btnEliminar;
    private ListView listaObjetivos;
    private TextView txtSeleccionado;

    private DatabaseHelper databaseHelper;
    private ServicioObjetivo servicioObjetivo;

    private ArrayList<Asignatura> asignaturas;
    private ArrayList<Objetivo> objetivos;

    private ArrayList<String> nombresAsignaturas;
    private ArrayAdapter<String> adaptadorAsignaturas;
    private ArrayAdapter<String> adaptadorObjetivos;

    private int idObjetivoSeleccionado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_objetivos);

        spinnerAsignaturas = findViewById(R.id.spinnerAsignaturas);
        editHoras = findViewById(R.id.editHoras);
        btnGuardar = findViewById(R.id.btnGuardarObjetivo);
        btnActualizar = findViewById(R.id.btnActualizarObjetivo);
        btnEliminar = findViewById(R.id.btnEliminarObjetivo);
        listaObjetivos = findViewById(R.id.listaObjetivos);
        txtSeleccionado = findViewById(R.id.txtSeleccionado);

        databaseHelper = new DatabaseHelper(this);
        servicioObjetivo = new ServicioObjetivo(this);

        cargarAsignaturas();
        cargarObjetivos();

        btnGuardar.setOnClickListener(v -> guardarObjetivo());
        btnActualizar.setOnClickListener(v -> actualizarObjetivo());
        btnEliminar.setOnClickListener(v -> confirmarEliminacion());

        listaObjetivos.setOnItemClickListener((parent, view, position, id) -> {
            seleccionarObjetivo(position);
        });
    }

    private void cargarAsignaturas() {

        asignaturas = databaseHelper.obtenerAsignaturas();
        nombresAsignaturas = new ArrayList<>();

        for (Asignatura asignatura : asignaturas) {
            nombresAsignaturas.add(asignatura.getNombre());
        }

        adaptadorAsignaturas = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                nombresAsignaturas
        );

        adaptadorAsignaturas.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerAsignaturas.setAdapter(adaptadorAsignaturas);

        if (asignaturas.isEmpty()) {
            mostrarMensaje("Primero debes registrar una asignatura.");
        }
    }

    private void cargarObjetivos() {

        objetivos = servicioObjetivo.listarObjetivos();

        ArrayList<String> elementos = new ArrayList<>();

        for (Objetivo objetivo : objetivos) {
            elementos.add(
                    objetivo.getNombreAsignatura() +
                            " - " + objetivo.getHorasSemanales() + " horas por semana"
            );
        }

        adaptadorObjetivos = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                elementos
        );

        listaObjetivos.setAdapter(adaptadorObjetivos);
    }

    private void guardarObjetivo() {

        if (asignaturas.isEmpty()) {
            mostrarMensaje("Registra una asignatura primero.");
            return;
        }

        String textoHoras = editHoras.getText().toString().trim();

        if (textoHoras.isEmpty()) {
            editHoras.setError("Ingresa las horas semanales");
            return;
        }

        double horas;

        try {
            horas = Double.parseDouble(textoHoras.replace(",", "."));
        } catch (NumberFormatException e) {
            editHoras.setError("Ingresa un número válido");
            return;
        }

        if (horas <= 0) {
            editHoras.setError("Las horas deben ser mayores que cero");
            return;
        }

        int posicion = spinnerAsignaturas.getSelectedItemPosition();

        if (posicion < 0 || posicion >= asignaturas.size()) {
            mostrarMensaje("Selecciona una asignatura.");
            return;
        }

        int idAsignatura = asignaturas.get(posicion).getIdAsignatura();

        String fecha = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());

        long resultado = servicioObjetivo.guardarObjetivo(
                idAsignatura,
                horas,
                fecha
        );

        if (resultado > 0) {
            mostrarMensaje("Objetivo guardado correctamente.");
            limpiarFormulario();
            cargarObjetivos();
        } else {
            mostrarMensaje(
                    "No se pudo guardar. Puede que esa asignatura ya tenga un objetivo."
            );
        }
    }

    private void seleccionarObjetivo(int posicion) {

        if (posicion < 0 || posicion >= objetivos.size()) {
            return;
        }

        Objetivo objetivo = objetivos.get(posicion);
        idObjetivoSeleccionado = objetivo.getIdObjetivo();

        editHoras.setText(
                String.valueOf(objetivo.getHorasSemanales())
        );

        for (int i = 0; i < asignaturas.size(); i++) {
            if (asignaturas.get(i).getIdAsignatura() ==
                    objetivo.getIdAsignatura()) {
                spinnerAsignaturas.setSelection(i);
                break;
            }
        }

        txtSeleccionado.setText(
                "Objetivo seleccionado: " + objetivo.getNombreAsignatura()
        );
    }

    private void actualizarObjetivo() {

        if (idObjetivoSeleccionado == -1) {
            mostrarMensaje("Selecciona un objetivo de la lista.");
            return;
        }

        String textoHoras = editHoras.getText().toString().trim();

        if (textoHoras.isEmpty()) {
            editHoras.setError("Ingresa las horas semanales");
            return;
        }

        double horas;

        try {
            horas = Double.parseDouble(textoHoras.replace(",", "."));
        } catch (NumberFormatException e) {
            editHoras.setError("Ingresa un número válido");
            return;
        }

        if (horas <= 0) {
            editHoras.setError("Las horas deben ser mayores que cero");
            return;
        }

        int resultado = servicioObjetivo.actualizarObjetivo(
                idObjetivoSeleccionado,
                horas
        );

        if (resultado > 0) {
            mostrarMensaje("Objetivo actualizado correctamente.");
            limpiarFormulario();
            cargarObjetivos();
        } else {
            mostrarMensaje("No se pudo actualizar el objetivo.");
        }
    }

    private void confirmarEliminacion() {

        if (idObjetivoSeleccionado == -1) {
            mostrarMensaje("Selecciona un objetivo de la lista.");
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Eliminar objetivo")
                .setMessage("¿Estás seguro de que deseas eliminar este objetivo?")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarObjetivo())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarObjetivo() {

        int resultado = servicioObjetivo.eliminarObjetivo(
                idObjetivoSeleccionado
        );

        if (resultado > 0) {
            mostrarMensaje("Objetivo eliminado correctamente.");
            limpiarFormulario();
            cargarObjetivos();
        } else {
            mostrarMensaje("No se pudo eliminar el objetivo.");
        }
    }

    private void limpiarFormulario() {

        editHoras.setText("");
        idObjetivoSeleccionado = -1;
        txtSeleccionado.setText("Ningún objetivo seleccionado");
        listaObjetivos.clearChoices();
    }

    private void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
