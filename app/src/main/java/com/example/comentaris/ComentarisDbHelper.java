package com.example.comentaris;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class ComentarisDbHelper extends SQLiteOpenHelper {

    // Constants de la base de dades
    private static final String DATABASE_NAME = "comentaris.db";
    private static final int DATABASE_VERSION = 1;

    // Nom de la taula i columnes
    private static final String TABLE_COMENTARIS = "comentaris";
    private static final String COLUMN_ID = "_id";
    private static final String COLUMN_NOM = "nom";
    private static final String COLUMN_TEXT = "text";

    // SQL per crear la taula
    private static final String CREATE_TABLE_COMENTARIS =
        "CREATE TABLE " + TABLE_COMENTARIS + "(" +
        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
        COLUMN_NOM + " TEXT NOT NULL," +
        COLUMN_TEXT + " TEXT NOT NULL" + ")";

    public ComentarisDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_COMENTARIS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMENTARIS);
        onCreate(db);
    }

    // Mètode per afegir un comentari
    public long afegirComentari(Comentari comentari) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOM, comentari.getNom());
        values.put(COLUMN_TEXT, comentari.getText());

        long id = db.insert(TABLE_COMENTARIS, null, values);
        db.close();
        return id;
    }

    // Mètode per obtenir un comentari per ID
    public Comentari obtenirComentari(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_COMENTARIS,
            new String[]{COLUMN_ID, COLUMN_NOM, COLUMN_TEXT},
            COLUMN_ID + "=?",
            new String[]{String.valueOf(id)},
            null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Comentari comentari = new Comentari(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOM)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEXT))
            );
            cursor.close();
            db.close();
            return comentari;
        }

        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return null;
    }

    // Mètode per obtenir tots els comentaris
    public List<Comentari> obtenirTotsComentaris() {
        List<Comentari> comentaris = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_COMENTARIS + " ORDER BY " + COLUMN_ID + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                Comentari comentari = new Comentari(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOM)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEXT))
                );
                comentaris.add(comentari);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return comentaris;
    }

    // Mètode per actualitzar un comentari
    public int actualitzarComentari(Comentari comentari) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOM, comentari.getNom());
        values.put(COLUMN_TEXT, comentari.getText());

        int rowsAffected = db.update(TABLE_COMENTARIS, values,
            COLUMN_ID + " = ?",
            new String[]{String.valueOf(comentari.getId())});
        db.close();
        return rowsAffected;
    }

    // Mètode per eliminar un comentari
    public void eliminarComentari(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_COMENTARIS, COLUMN_ID + " = ?",
            new String[]{String.valueOf(id)});
        db.close();
    }

    // Mètode per eliminar tots els comentaris
    public void eliminarTotsComentaris() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_COMENTARIS);
        db.close();
    }

    // Mètode per obtenir el nombre de comentaris
    public int getNumeroComentaris() {
        String query = "SELECT COUNT(*) FROM " + TABLE_COMENTARIS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }
}
