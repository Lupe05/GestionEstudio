package pe.udh.gestionestudio;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import pe.udh.gestionestudio.model.Asignatura;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "GestionEstudio.db";
    private static final int DATABASE_VERSION = 1;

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
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS tareas");
        db.execSQL("DROP TABLE IF EXISTS asignaturas");
        onCreate(db);
    }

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

    public java.util.ArrayList<Asignatura> obtenerAsignaturas() {

        java.util.ArrayList<Asignatura> lista = new java.util.ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        android.database.Cursor cursor = db.rawQuery(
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


}
