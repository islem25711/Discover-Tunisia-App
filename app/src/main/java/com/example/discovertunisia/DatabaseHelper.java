package com.example.discovertunisia;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "discover_tunisia.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE Sites (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT, governorate TEXT, category TEXT," +
                "description TEXT, image TEXT," +
                "latitude REAL, longitude REAL)");

        db.execSQL("CREATE TABLE Favorites (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "site_id INTEGER UNIQUE)");

        db.execSQL("CREATE TABLE Itineraries (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT)");

        db.execSQL("CREATE TABLE ItinerarySites (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "itinerary_id INTEGER, site_id INTEGER, position INTEGER)");


        db.execSQL("INSERT INTO Sites (name, governorate, category, description, latitude, longitude) VALUES " +
                "('Sidi Bou Said','Tunis','Culture','Village bleu et blanc',36.8702,10.3417)," +
                "('El Jem','Mahdia','Patrimoine','Amphithéâtre romain',35.2962,10.7066)," +
                "('Djerba','Médenine','Plage','Île et plages',33.8076,10.8451)," +
                "('Ichkeul','Bizerte','Nature','Parc national et lac',37.1667,9.6667)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS ItinerarySites");
        db.execSQL("DROP TABLE IF EXISTS Itineraries");
        db.execSQL("DROP TABLE IF EXISTS Favorites");
        db.execSQL("DROP TABLE IF EXISTS Sites");
        onCreate(db);
    }
}