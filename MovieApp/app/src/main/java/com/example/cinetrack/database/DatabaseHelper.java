package com.example.cinetrack.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "cinetrack.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String create = "CREATE TABLE favorites (" +
                "id INTEGER PRIMARY KEY," +
                "title TEXT NOT NULL," +
                "overview TEXT," +
                "poster_path TEXT," +
                "backdrop_path TEXT," +
                "rating REAL," +
                "release_date TEXT," +
                "saved_at INTEGER DEFAULT (strftime('%s','now'))" +
                ");";
        db.execSQL(create);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS favorites");
        onCreate(db);
    }
}
