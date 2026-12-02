package pe.udh.gestionestudio;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;

import pe.udh.gestionestudio.model.Asignatura;
import pe.udh.gestionestudio.model.Tarea;
import pe.udh.gestionestudio.model.SesionPomodoro;
import pe.udh.gestionestudio.model.Objetivo;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "GestionEstudio.db";
    private static final int DATABASE_VERSION = 5;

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

        crearTablaSesiones(db);
        crearTablaObjetivos(db);
    }

    // ==============================
    // CREACIÓN DE TABLAS
    // ==============================

    private void crearTablaSesiones(SQLiteDatabase db) {

        String tablaSesiones = "CREATE TABLE IF NOT EXISTS sesiones_pomodoro (" +
                "idSesion INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "fecha TEXT NOT NULL, " +
                "duracion INTEGER NOT NULL, " +
                "tipo TEXT NOT NULL, " +
                "estado TEXT NOT NULL, " +
                "idTarea INTEGER, " +
                "FOREIGN KEY(idTarea) REFERENCES tareas(idTarea))";

        db.execSQL(tablaSesiones);
    }

    private void crearTablaObjetivos(SQLiteDatabase db) {

        String tablaObjetivos = "CREATE TABLE IF NOT EXISTS objetivos (" +
                "idObjetivo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "idAsignatura INTEGER NOT NULL UNIQUE, " +
                "horasSemanales REAL NOT NULL, " +
                "fechaCreacion TEXT, " +
                "FOREIGN KEY(idAsignatura) REFERENCES asignaturas(idAsignatura))";

        db.execSQL(tablaObjetivos);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            crearTablaSesiones(db);
        }

        if (oldVersion < 4) {
            crearTablaObjetivos(db);
        }

        if (oldVersion < 5) {
            db.execSQL(
                    "ALTER TABLE sesiones_pomodoro ADD COLUMN idTarea INTEGER"
            );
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

        Cursor cursorObjetivos = db.rawQuery(
                "SELECT COUNT(*) FROM objetivos WHERE idAsignatura = ?",
                new String[]{String.valueOf(id)}
        );

        cursorObjetivos.moveToFirst();

        int cantidadObjetivos = cursorObjetivos.getInt(0);
        cursorObjetivos.close();

        if (cantidadTareas > 0 || cantidadObjetivos > 0) {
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

        return insertarSesionPomodoro(
                fecha,
                duracion,
                tipo,
                estado,
                -1
        );
    }

    public long insertarSesionPomodoro(String fecha, int duracion,
                                       String tipo, String estado,
                                       int idTarea) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("fecha", fecha);
        valores.put("duracion", duracion);
        valores.put("tipo", tipo);
        valores.put("estado", estado);

        if (idTarea > 0) {
            valores.put("idTarea", idTarea);
        } else {
            valores.putNull("idTarea");
        }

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
                int idTarea = -1;

                int columnaTarea = cursor.getColumnIndex("idTarea");

                if (columnaTarea != -1 && !cursor.isNull(columnaTarea)) {
                    idTarea = cursor.getInt(columnaTarea);
                }

                SesionPomodoro sesion = new SesionPomodoro(
                        cursor.getInt(cursor.getColumnIndexOrThrow("idSesion")),
                        cursor.getString(cursor.getColumnIndexOrThrow("fecha")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("duracion")),
                        cursor.getString(cursor.getColumnIndexOrThrow("tipo")),
                        cursor.getString(cursor.getColumnIndexOrThrow("estado")),
                        idTarea
                );

                lista.add(sesion);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return lista;
    }

    public int obtenerMinutosPorTarea(int idTarea) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(duracion), 0) " +
                        "FROM sesiones_pomodoro " +
                        "WHERE idTarea = ? " +
                        "AND tipo = 'Concentración' " +
                        "AND estado = 'Completada'",
                new String[]{String.valueOf(idTarea)}
        );

        int minutos = 0;

        if (cursor.moveToFirst()) {
            minutos = cursor.getInt(0);
        }

        cursor.close();
        db.close();

        return minutos;
    }

    // ==============================
    // CRUD DE OBJETIVOS
    // ==============================

    public long insertarObjetivo(int idAsignatura,
                                 double horasSemanales,
                                 String fechaCreacion) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("idAsignatura", idAsignatura);
        valores.put("horasSemanales", horasSemanales);
        valores.put("fechaCreacion", fechaCreacion);

        long resultado = db.insert("objetivos", null, valores);

        db.close();

        return resultado;
    }

    public ArrayList<Objetivo> obtenerObjetivos() {

        ArrayList<Objetivo> lista = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT o.idObjetivo, o.idAsignatura, a.nombre, " +
                        "o.horasSemanales, o.fechaCreacion " +
                        "FROM objetivos o " +
                        "INNER JOIN asignaturas a " +
                        "ON o.idAsignatura = a.idAsignatura " +
                        "ORDER BY a.nombre COLLATE NOCASE",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                Objetivo objetivo = new Objetivo(
                        cursor.getInt(0),
                        cursor.getInt(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getString(4)
                );

                lista.add(objetivo);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return lista;
    }

    public int actualizarObjetivo(int idObjetivo, double horasSemanales) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("horasSemanales", horasSemanales);

        int resultado = db.update(
                "objetivos",
                valores,
                "idObjetivo = ?",
                new String[]{String.valueOf(idObjetivo)}
        );

        db.close();

        return resultado;
    }

    public int eliminarObjetivo(int idObjetivo) {

        SQLiteDatabase db = this.getWritableDatabase();

        int resultado = db.delete(
                "objetivos",
                "idObjetivo = ?",
                new String[]{String.valueOf(idObjetivo)}
        );

        db.close();

        return resultado;
    }
}
