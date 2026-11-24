package com.example.discovertunisia;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "discover_tunisia.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_SITES = "Sites";
    public static final String TABLE_FAVORITES = "Favorites";
    public static final String TABLE_ITINERARIES = "Itineraries";
    public static final String TABLE_ITINERARY_SITES = "ItinerarySites";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_SITES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "governorate TEXT NOT NULL, "
                + "category TEXT NOT NULL, "
                + "description TEXT, "
                + "image TEXT, "
                + "latitude REAL, "
                + "longitude REAL)");

        db.execSQL("CREATE TABLE " + TABLE_FAVORITES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "site_id INTEGER UNIQUE NOT NULL, "
                + "FOREIGN KEY(site_id) REFERENCES " + TABLE_SITES + "(id))");

        db.execSQL("CREATE TABLE " + TABLE_ITINERARIES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_ITINERARY_SITES + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "itinerary_id INTEGER NOT NULL, "
                + "site_id INTEGER NOT NULL, "
                + "position INTEGER NOT NULL, "
                + "FOREIGN KEY(itinerary_id) REFERENCES " + TABLE_ITINERARIES + "(id), "
                + "FOREIGN KEY(site_id) REFERENCES " + TABLE_SITES + "(id))");

        insertDefaultSites(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITINERARY_SITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITINERARIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SITES);
        onCreate(db);
    }

    private void addSite(SQLiteDatabase db, String name, String gov, String cat,
                         String desc, String image, double lat, double lng) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("governorate", gov);
        v.put("category", cat);
        v.put("description", desc);
        v.put("image", image);
        v.put("latitude", lat);
        v.put("longitude", lng);
        db.insert(TABLE_SITES, null, v);
    }

    private void insertDefaultSites(SQLiteDatabase db) {
        addSite(db, "Sidi Bou Said", "Tunis", "Culture",
                "Village bleu et blanc au bord de la mer, célèbre pour ses ruelles et ses cafés.",
                "sidi_bou_said", 36.8702, 10.3414);
        addSite(db, "El Jem", "Mahdia", "Patrimoine",
                "Amphithéâtre romain parmi les mieux conservés au monde.",
                "el_jem", 35.2964, 10.7066);
        addSite(db, "Djerba", "Médenine", "Plage",
                "Île aux plages de sable fin, au charme traditionnel.",
                "djerba", 33.8750, 10.8575);
        addSite(db, "Ichkeul", "Bizerte", "Nature",
                "Parc national et lac, refuge de nombreux oiseaux migrateurs.",
                "ichkeul", 37.1667, 9.6667);
        addSite(db, "Carthage", "Tunis", "Patrimoine",
                "Site antique phénicien et romain, classé à l'UNESCO.",
                "carthage", 36.8528, 10.3233);
        addSite(db, "Dougga", "Béja", "Patrimoine",
                "Ville romaine très bien préservée sur une colline.",
                "dougga", 36.4233, 9.2167);
        addSite(db, "Grande Mosquée de Kairouan", "Kairouan", "Culture",
                "L'un des plus anciens lieux de culte musulman du Maghreb.",
                "kairouan", 35.6806, 10.1033);
        addSite(db, "Tozeur", "Tozeur", "Nature",
                "Oasis du sud aux palmeraies et à l'architecture en briques.",
                "tozeur", 33.9197, 8.1336);
    }

    private Site cursorToSite(Cursor c) {
        return new Site(
                c.getInt(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("name")),
                c.getString(c.getColumnIndexOrThrow("governorate")),
                c.getString(c.getColumnIndexOrThrow("category")),
                c.getString(c.getColumnIndexOrThrow("description")),
                c.getString(c.getColumnIndexOrThrow("image")),
                c.getDouble(c.getColumnIndexOrThrow("latitude")),
                c.getDouble(c.getColumnIndexOrThrow("longitude")));
    }

    // ---------- Sites ----------
    public List<Site> getAllSites() {
        List<Site> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_SITES + " ORDER BY name", null);
        while (c.moveToNext()) list.add(cursorToSite(c));
        c.close();
        return list;
    }

    public Site getSiteById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_SITES + " WHERE id = ?",
                new String[]{String.valueOf(id)});
        Site site = null;
        if (c.moveToFirst()) site = cursorToSite(c);
        c.close();
        return site;
    }

    public List<Site> searchSites(String name, String governorate, String category) {
        List<Site> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM " + TABLE_SITES + " WHERE 1=1");
        List<String> args = new ArrayList<>();

        if (name != null && !name.trim().isEmpty()) {
            sql.append(" AND name LIKE ?");
            args.add("%" + name.trim() + "%");
        }
        if (governorate != null && !governorate.isEmpty()) {
            sql.append(" AND governorate = ?");
            args.add(governorate);
        }
        if (category != null && !category.isEmpty()) {
            sql.append(" AND category = ?");
            args.add(category);
        }
        sql.append(" ORDER BY name");

        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]));
        while (c.moveToNext()) list.add(cursorToSite(c));
        c.close();
        return list;
    }

    // ---------- Favoris ----------
    public void addFavorite(int siteId) {
        ContentValues v = new ContentValues();
        v.put("site_id", siteId);
        getWritableDatabase().insertWithOnConflict(TABLE_FAVORITES, null, v,
                SQLiteDatabase.CONFLICT_IGNORE);
    }

    public void removeFavorite(int siteId) {
        getWritableDatabase().delete(TABLE_FAVORITES, "site_id = ?",
                new String[]{String.valueOf(siteId)});
    }

    public boolean isFavorite(int siteId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM " + TABLE_FAVORITES + " WHERE site_id = ?",
                new String[]{String.valueOf(siteId)});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    public List<Site> getFavorites() {
        List<Site> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT s.* FROM " + TABLE_SITES + " s INNER JOIN " + TABLE_FAVORITES
                        + " f ON s.id = f.site_id ORDER BY s.name", null);
        while (c.moveToNext()) list.add(cursorToSite(c));
        c.close();
        return list;
    }

    // ---------- Itinéraires ----------
    public long createItinerary(String name) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        return getWritableDatabase().insert(TABLE_ITINERARIES, null, v);
    }

    public List<Itinerary> getItineraries() {
        List<Itinerary> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name FROM " + TABLE_ITINERARIES + " ORDER BY id DESC", null);
        while (c.moveToNext()) {
            list.add(new Itinerary(c.getLong(0), c.getString(1)));
        }
        c.close();
        return list;
    }

    public String getItineraryName(long itineraryId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT name FROM " + TABLE_ITINERARIES + " WHERE id = ?",
                new String[]{String.valueOf(itineraryId)});
        String name = "";
        if (c.moveToFirst()) name = c.getString(0);
        c.close();
        return name;
    }

    public void deleteItinerary(long itineraryId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_ITINERARY_SITES, "itinerary_id = ?",
                new String[]{String.valueOf(itineraryId)});
        db.delete(TABLE_ITINERARIES, "id = ?",
                new String[]{String.valueOf(itineraryId)});
    }

    public boolean isSiteInItinerary(long itineraryId, int siteId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM " + TABLE_ITINERARY_SITES
                        + " WHERE itinerary_id = ? AND site_id = ?",
                new String[]{String.valueOf(itineraryId), String.valueOf(siteId)});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    public void addSiteToItinerary(long itineraryId, int siteId) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.rawQuery("SELECT COALESCE(MAX(position), 0) + 1 FROM "
                        + TABLE_ITINERARY_SITES + " WHERE itinerary_id = ?",
                new String[]{String.valueOf(itineraryId)});
        int nextPos = 1;
        if (c.moveToFirst()) nextPos = c.getInt(0);
        c.close();

        ContentValues v = new ContentValues();
        v.put("itinerary_id", itineraryId);
        v.put("site_id", siteId);
        v.put("position", nextPos);
        db.insert(TABLE_ITINERARY_SITES, null, v);
    }

    public void removeSiteFromItinerary(long itineraryId, int siteId) {
        getWritableDatabase().delete(TABLE_ITINERARY_SITES,
                "itinerary_id = ? AND site_id = ?",
                new String[]{String.valueOf(itineraryId), String.valueOf(siteId)});
    }

    // direction: -1 = monter, +1 = descendre
    public void moveSiteInItinerary(long itineraryId, int siteId, int direction) {
        SQLiteDatabase db = getWritableDatabase();

        List<Long> rowIds = new ArrayList<>();
        List<Integer> siteIds = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT id, site_id FROM " + TABLE_ITINERARY_SITES
                        + " WHERE itinerary_id = ? ORDER BY position",
                new String[]{String.valueOf(itineraryId)});
        while (c.moveToNext()) {
            rowIds.add(c.getLong(0));
            siteIds.add(c.getInt(1));
        }
        c.close();

        int index = siteIds.indexOf(siteId);
        int target = index + direction;
        if (index < 0 || target < 0 || target >= siteIds.size()) return;

        // Échanger les deux éléments
        long tmpRow = rowIds.get(index);
        rowIds.set(index, rowIds.get(target));
        rowIds.set(target, tmpRow);

        // Réécrire les positions 1..n
        for (int i = 0; i < rowIds.size(); i++) {
            ContentValues v = new ContentValues();
            v.put("position", i + 1);
            db.update(TABLE_ITINERARY_SITES, v, "id = ?",
                    new String[]{String.valueOf(rowIds.get(i))});
        }
    }

    public List<Site> getItinerarySites(long itineraryId) {
        List<Site> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT s.* FROM " + TABLE_SITES + " s INNER JOIN " + TABLE_ITINERARY_SITES
                        + " i ON s.id = i.site_id WHERE i.itinerary_id = ? ORDER BY i.position",
                new String[]{String.valueOf(itineraryId)});
        while (c.moveToNext()) list.add(cursorToSite(c));
        c.close();
        return list;
    }
}