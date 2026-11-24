package pe.udh.gestionestudio;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;

import pe.udh.gestionestudio.model.Asignatura;
import pe.udh.gestionestudio.model.Tarea;
import pe.udh.gestionestudio.model.SesionPomodoro;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "GestionEstudio.db";
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String tablaAsignaturas = "CREATE TABLE asignaturas (" +
                "idAsignatura INTEGER PRIMARY KEY, " +
                "nombre TEXT NOT NULL, " +
                "descripcion TEXT, " +
                "tipo TEXT, " +
                "fechaCreacion TEXT)";

        db.execSQL(tablaAsignaturas);

        String tablaTareas = "CREATE TABLE tareas (" +
                "idTarea INTEGER PRIMARY KEY, " +
                "titulo TEXT NOT NULL, " +
                "descripcion TEXT, " +
                "asignatura TEXT, " +
                "fechaLimite TEXT, " +
                "prioridad TEXT, " +
                "estado TEXT)";

        db.execSQL(tablaTareas);

        String tablaSesiones = "CREATE TABLE sesiones_pomodoro (" +
                "idSesion INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "fecha TEXT NOT NULL, " +
                "duracion INTEGER NOT NULL, " +
                "tipo TEXT NOT NULL, " +
                "estado TEXT NOT NULL)";

        db.execSQL(tablaSesiones);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {

            String tablaSesiones = "CREATE TABLE IF NOT EXISTS sesiones_pomodoro (" +
                    "idSesion INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "fecha TEXT NOT NULL, " +
                    "duracion INTEGER NOT NULL, " +
                    "tipo TEXT NOT NULL, " +
                    "estado TEXT NOT NULL)";

            db.execSQL(tablaSesiones);
        }
    }

    // ==============================
    // CRUD DE ASIGNATURAS
    // ==============================

    public long insertarAsignatura(String nombre, String descripcion,
                                   String tipo, String fechaCreacion) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("nombre", nombre);
        valores.put("descripcion", descripcion);
        valores.put("tipo", tipo);
        valores.put("fechaCreacion", fechaCreacion);

        long resultado = db.insert("asignaturas", null, valores);

        db.close();

        return resultado;
    }

    public ArrayList<Asignatura> obtenerAsignaturas() {

        ArrayList<Asignatura> lista = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM asignaturas",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("idAsignatura"));
                String nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"));
                String descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"));
                String tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"));
                String fecha = cursor.getString(cursor.getColumnIndexOrThrow("fechaCreacion"));

                Asignatura asignatura = new Asignatura(
                        id,
                        nombre,
                        descripcion,
                        tipo,
                        fecha
                );

                lista.add(asignatura);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return lista;
    }

    public Asignatura obtenerAsignaturaPorId(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM asignaturas WHERE idAsignatura = ?",
                new String[]{String.valueOf(id)}
        );

        Asignatura asignatura = null;

        if (cursor.moveToFirst()) {
            asignatura = new Asignatura(
                    cursor.getInt(cursor.getColumnIndexOrThrow("idAsignatura")),
                    cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
                    cursor.getString(cursor.getColumnIndexOrThrow("tipo")),
                    cursor.getString(cursor.getColumnIndexOrThrow("fechaCreacion"))
            );
        }

        cursor.close();
        db.close();

        return asignatura;
    }

    public int actualizarAsignatura(int id, String nombre,
                                    String descripcion, String tipo,
                                    String fechaCreacion) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("nombre", nombre);
        valores.put("descripcion", descripcion);
        valores.put("tipo", tipo);
        valores.put("fechaCreacion", fechaCreacion);

        int resultado = db.update(
                "asignaturas",
                valores,
                "idAsignatura = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return resultado;
    }

    public int eliminarAsignatura(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT nombre FROM asignaturas WHERE idAsignatura = ?",
                new String[]{String.valueOf(id)}
        );

        if (!cursor.moveToFirst()) {
            cursor.close();
            db.close();
            return 0;
        }

        String nombreAsignatura = cursor.getString(0);
        cursor.close();

        Cursor cursorTareas = db.rawQuery(
                "SELECT COUNT(*) FROM tareas WHERE asignatura = ?",
                new String[]{nombreAsignatura}
        );

        cursorTareas.moveToFirst();

        int cantidadTareas = cursorTareas.getInt(0);

        cursorTareas.close();

        if (cantidadTareas > 0) {
            db.close();
            return -1;
        }

        int resultado = db.delete(
                "asignaturas",
                "idAsignatura = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return resultado;
    }

    // ==============================
    // CRUD DE TAREAS
    // ==============================

    public long insertarTarea(String titulo, String descripcion,
                              String asignatura, String fechaLimite,
                              String prioridad, String estado) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("titulo", titulo);
        valores.put("descripcion", descripcion);
        valores.put("asignatura", asignatura);
        valores.put("fechaLimite", fechaLimite);
        valores.put("prioridad", prioridad);
        valores.put("estado", estado);

        long resultado = db.insert("tareas", null, valores);

        db.close();

        return resultado;
    }

    public ArrayList<Tarea> obtenerTareas() {

        ArrayList<Tarea> lista = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM tareas",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                Tarea tarea = new Tarea(
                        cursor.getInt(cursor.getColumnIndexOrThrow("idTarea")),
                        cursor.getString(cursor.getColumnIndexOrThrow("titulo")),
                        cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
                        cursor.getString(cursor.getColumnIndexOrThrow("asignatura")),
                        cursor.getString(cursor.getColumnIndexOrThrow("fechaLimite")),
                        cursor.getString(cursor.getColumnIndexOrThrow("prioridad")),
                        cursor.getString(cursor.getColumnIndexOrThrow("estado"))
                );

                lista.add(tarea);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return lista;
    }

    public Tarea obtenerTareaPorId(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM tareas WHERE idTarea = ?",
                new String[]{String.valueOf(id)}
        );

        Tarea tarea = null;

        if (cursor.moveToFirst()) {
            tarea = new Tarea(
                    cursor.getInt(cursor.getColumnIndexOrThrow("idTarea")),
                    cursor.getString(cursor.getColumnIndexOrThrow("titulo")),
                    cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
                    cursor.getString(cursor.getColumnIndexOrThrow("asignatura")),
                    cursor.getString(cursor.getColumnIndexOrThrow("fechaLimite")),
                    cursor.getString(cursor.getColumnIndexOrThrow("prioridad")),
                    cursor.getString(cursor.getColumnIndexOrThrow("estado"))
            );
        }

        cursor.close();
        db.close();

        return tarea;
    }

    public int actualizarTarea(int id, String titulo,
                               String descripcion, String asignatura,
                               String fechaLimite, String prioridad,
                               String estado) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("titulo", titulo);
        valores.put("descripcion", descripcion);
        valores.put("asignatura", asignatura);
        valores.put("fechaLimite", fechaLimite);
        valores.put("prioridad", prioridad);
        valores.put("estado", estado);

        int resultado = db.update(
                "tareas",
                valores,
                "idTarea = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return resultado;
    }

    public int eliminarTarea(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int resultado = db.delete(
                "tareas",
                "idTarea = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return resultado;
    }

    // ==============================
    // HISTORIAL POMODORO
    // ==============================

    public long insertarSesionPomodoro(String fecha, int duracion,
                                       String tipo, String estado) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("fecha", fecha);
        valores.put("duracion", duracion);
        valores.put("tipo", tipo);
        valores.put("estado", estado);

        long resultado = db.insert(
                "sesiones_pomodoro",
                null,
                valores
        );

        db.close();

        return resultado;
    }

    public ArrayList<SesionPomodoro> obtenerSesionesPomodoro() {

        ArrayList<SesionPomodoro> lista = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM sesiones_pomodoro ORDER BY idSesion DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                SesionPomodoro sesion = new SesionPomodoro(
                        cursor.getInt(cursor.getColumnIndexOrThrow("idSesion")),
                        cursor.getString(cursor.getColumnIndexOrThrow("fecha")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("duracion")),
                        cursor.getString(cursor.getColumnIndexOrThrow("tipo")),
                        cursor.getString(cursor.getColumnIndexOrThrow("estado"))
                );

                lista.add(sesion);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return lista;
    }
}
