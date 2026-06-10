package com.example.cinetrack.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.cinetrack.model.Movie;
import java.util.ArrayList;
import java.util.List;

public class FavoriteDao {
    private final DatabaseHelper dbHelper;

    public FavoriteDao(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void insertFavorite(Movie movie) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id", movie.getId());
        values.put("title", movie.getTitle());
        values.put("overview", movie.getOverview());
        values.put("poster_path", movie.getPosterPath());
        values.put("backdrop_path", movie.getBackdropPath());
        values.put("rating", movie.getRating());
        values.put("release_date", movie.getReleaseDate());
        
        db.insertWithOnConflict("favorites", null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public void deleteFavorite(int movieId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("favorites", "id = ?", new String[]{String.valueOf(movieId)});
        db.close();
    }

    public List<Movie> getAllFavorites() {
        List<Movie> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("favorites", null, null, null, null, null, "saved_at DESC");
        
        if (cursor != null) {
            while (cursor.moveToNext()) {
                Movie m = new Movie(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    cursor.getString(cursor.getColumnIndexOrThrow("overview")),
                    cursor.getString(cursor.getColumnIndexOrThrow("poster_path")),
                    cursor.getString(cursor.getColumnIndexOrThrow("backdrop_path")),
                    cursor.getFloat(cursor.getColumnIndexOrThrow("rating")),
                    cursor.getString(cursor.getColumnIndexOrThrow("release_date"))
                );
                list.add(m);
            }
            cursor.close();
        }
        db.close();
        return list;
    }

    public boolean isFavorite(int movieId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("favorites", new String[]{"id"}, "id = ?", new String[]{String.valueOf(movieId)}, null, null, null);
        boolean exists = cursor != null && cursor.getCount() > 0;
        if (cursor != null) cursor.close();
        db.close();
        return exists;
    }
}
