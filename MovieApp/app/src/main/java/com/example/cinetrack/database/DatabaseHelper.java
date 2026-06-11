package com.example.cinetrack.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "cinetrack.db";
    private static final int DB_VERSION = 2; // Updated version for user-specific favorites

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String create = "CREATE TABLE favorites (" +
                "id INTEGER PRIMARY KEY," +
                "movie_id INTEGER NOT NULL," +
                "user_email TEXT NOT NULL," +
                "title TEXT NOT NULL," +
                "overview TEXT," +
                "poster_path TEXT," +
                "backdrop_path TEXT," +
                "rating REAL," +
                "release_date TEXT," +
                "saved_at INTEGER DEFAULT (strftime('%s','now'))," +
                "UNIQUE(movie_id, user_email)" +
                ");";
        db.execSQL(create);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Migration from v1 to v2: add user_email column
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE favorites ADD COLUMN user_email TEXT DEFAULT 'default'");
                db.execSQL("ALTER TABLE favorites ADD COLUMN movie_id INTEGER DEFAULT 0");
            } catch (Exception e) {
                // If table doesn't exist or has issues, recreate it
                db.execSQL("DROP TABLE IF EXISTS favorites");
                onCreate(db);
            }
        }
    }
}
