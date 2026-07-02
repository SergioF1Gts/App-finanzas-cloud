package database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import model.Transaccion;

public class DBHelper extends SQLiteOpenHelper {

    // --- Constantes: nombres de la BD, tabla y columnas ---
    // Usar constantes (en vez de escribir el texto muchas veces) evita errores de tipeo.
    private static final String DATABASE_NAME = "MisFinanzas.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_TRANSACCIONES = "Transacciones";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_CONCEPTO = "concepto";
    private static final String COLUMN_MONTO = "monto";
    private static final String COLUMN_TIPO = "tipo";

    public DBHelper(Context context) {
        // "null" en el 4to parámetro significa que usamos la versión por defecto del CursorFactory
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Se ejecuta SOLO la primera vez que se crea la base de datos (si no existe el archivo .db)
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableQuery = "CREATE TABLE " + TABLE_TRANSACCIONES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CONCEPTO + " TEXT NOT NULL, " +
                COLUMN_MONTO + " REAL NOT NULL, " +
                COLUMN_TIPO + " TEXT NOT NULL" +
                ")";
        db.execSQL(createTableQuery);
    }

    // Se ejecuta si cambias DATABASE_VERSION (por ejemplo, si agregas una columna nueva en el futuro)
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACCIONES);
        onCreate(db);
    }

    // ---------- CRUD ----------

    // CREATE (Insertar)
    public boolean insertarTransaccion(Transaccion transaccion) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_CONCEPTO, transaccion.getConcepto());
        values.put(COLUMN_MONTO, transaccion.getMonto());
        values.put(COLUMN_TIPO, transaccion.getTipo());

        // insert() devuelve el id de la fila nueva, o -1 si falló
        long resultado = db.insert(TABLE_TRANSACCIONES, null, values);
        db.close();

        return resultado != -1;
    }

    // READ (Leer todas)
    public List<Transaccion> obtenerTodasLasTransacciones() {
        List<Transaccion> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Ordenamos por id descendente para que lo más reciente aparezca primero
        String query = "SELECT * FROM " + TABLE_TRANSACCIONES + " ORDER BY " + COLUMN_ID + " DESC";
        Cursor cursor = db.rawQuery(query, null);

        // cursor.moveToFirst() ubica el "puntero" en la primera fila. Devuelve false si está vacío.
        if (cursor.moveToFirst()) {
            do {
                Transaccion t = new Transaccion(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONCEPTO)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_MONTO)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIPO))
                );
                lista.add(t);
            } while (cursor.moveToNext()); // avanza a la siguiente fila hasta que no haya más
        }

        cursor.close();
        db.close();
        return lista;
    }

    // READ (Leer por ID) — útil para precargar el formulario cuando se va a EDITAR
    public Transaccion obtenerTransaccionPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Transaccion transaccion = null;

        Cursor cursor = db.query(
                TABLE_TRANSACCIONES,
                null, // null = todas las columnas
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        if (cursor != null && cursor.moveToFirst()) {
            transaccion = new Transaccion(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONCEPTO)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_MONTO)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIPO))
            );
            cursor.close();
        }

        db.close();
        return transaccion;
    }

    // UPDATE (Actualizar)
    public boolean actualizarTransaccion(Transaccion transaccion) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_CONCEPTO, transaccion.getConcepto());
        values.put(COLUMN_MONTO, transaccion.getMonto());
        values.put(COLUMN_TIPO, transaccion.getTipo());

        int filasAfectadas = db.update(
                TABLE_TRANSACCIONES,
                values,
                COLUMN_ID + "=?",
                new String[]{String.valueOf(transaccion.getId())}
        );

        db.close();
        return filasAfectadas > 0;
    }

    // DELETE (Eliminar)
    public boolean eliminarTransaccion(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        int filasAfectadas = db.delete(
                TABLE_TRANSACCIONES,
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        db.close();
        return filasAfectadas > 0;
    }
}