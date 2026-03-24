package com.noteapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class NoteDatabase extends SQLiteOpenHelper {

    private static final String DB_NAME = "highlightnotes.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "notes";

    public NoteDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "title TEXT," +
            "content TEXT," +
            "highlight_ranges TEXT," +
            "card_color INTEGER," +
            "created_at INTEGER," +
            "updated_at INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public long insertNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("title", note.title);
        cv.put("content", note.content);
        cv.put("highlight_ranges", note.highlightRanges);
        cv.put("card_color", note.cardColor);
        cv.put("created_at", System.currentTimeMillis());
        cv.put("updated_at", System.currentTimeMillis());
        return db.insert(TABLE, null, cv);
    }

    public void updateNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("title", note.title);
        cv.put("content", note.content);
        cv.put("highlight_ranges", note.highlightRanges);
        cv.put("card_color", note.cardColor);
        cv.put("updated_at", System.currentTimeMillis());
        db.update(TABLE, cv, "id=?", new String[]{String.valueOf(note.id)});
    }

    public void deleteNote(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE, "id=?", new String[]{String.valueOf(id)});
    }

    public Note getNoteById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE + " WHERE id=?", new String[]{String.valueOf(id)});
        Note note = null;
        if (c.moveToFirst()) note = cursorToNote(c);
        c.close();
        return note;
    }

    public List<Note> getAllNotes() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY updated_at DESC", null);
        List<Note> notes = new ArrayList<>();
        while (c.moveToNext()) notes.add(cursorToNote(c));
        c.close();
        return notes;
    }

    private Note cursorToNote(Cursor c) {
        return new Note(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("title")),
            c.getString(c.getColumnIndexOrThrow("content")),
            c.getString(c.getColumnIndexOrThrow("highlight_ranges")),
            c.getInt(c.getColumnIndexOrThrow("card_color")),
            c.getLong(c.getColumnIndexOrThrow("created_at")),
            c.getLong(c.getColumnIndexOrThrow("updated_at"))
        );
    }
}
