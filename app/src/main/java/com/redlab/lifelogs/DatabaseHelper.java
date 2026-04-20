package com.redlab.lifelogs;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "lifelogs.db";
    private static final int    DB_VERSION = 2;   // bumped for is_locked column

    public static final String TABLE   = "entries";
    public static final String C_ID    = "_id";
    public static final String C_TITLE = "title";
    public static final String C_BODY  = "body";
    public static final String C_DATE  = "date";
    public static final String C_MOOD  = "mood";
    public static final String C_IMG   = "image_path";
    public static final String C_AUD   = "audio_path";
    public static final String C_VID   = "video_path";
    public static final String C_LOCK  = "is_locked";      // ← new
    public static final String C_TS    = "created_at";

    private static final String CREATE =
            "CREATE TABLE " + TABLE + " (" +
                    C_ID    + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    C_TITLE + " TEXT, " +
                    C_BODY  + " TEXT, " +
                    C_DATE  + " TEXT NOT NULL, " +
                    C_MOOD  + " TEXT, " +
                    C_IMG   + " TEXT, " +
                    C_AUD   + " TEXT, " +
                    C_VID   + " TEXT, " +
                    C_LOCK  + " INTEGER DEFAULT 0, " +
                    C_TS    + " INTEGER DEFAULT (strftime('%s','now') * 1000)" +
                    ");";

    private static DatabaseHelper sInstance;
    public static synchronized DatabaseHelper getInstance(Context ctx) {
        if (sInstance == null) sInstance = new DatabaseHelper(ctx.getApplicationContext());
        return sInstance;
    }

    private DatabaseHelper(Context ctx) { super(ctx, DB_NAME, null, DB_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) { db.execSQL(CREATE); }

    @Override
    public void onUpgrade(SQLiteDatabase db, int old, int nw) {
        if (old < 2) {
            // Add is_locked column to existing installs without wiping data
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + C_LOCK + " INTEGER DEFAULT 0");
        }
    }

    // ─── CRUD ────────────────────────────────────────────────────────────────

    public long insertEntry(LifeEntry e) {
        SQLiteDatabase db = getWritableDatabase();
        long id = db.insert(TABLE, null, toCV(e));
        db.close();
        return id;
    }

    public boolean updateEntry(LifeEntry e) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.update(TABLE, toCV(e), C_ID + "=?",
                new String[]{String.valueOf(e.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteEntry(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE, C_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    public LifeEntry getEntry(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, null, C_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        LifeEntry e = null;
        if (c != null && c.moveToFirst()) { e = fromCursor(c); c.close(); }
        db.close();
        return e;
    }

    public List<LifeEntry> getAllEntries() {
        return query(null, null);
    }

    public List<LifeEntry> searchEntries(String q) {
        String like = "%" + q + "%";
        return query(C_TITLE + " LIKE ? OR " + C_BODY + " LIKE ?",
                new String[]{like, like});
    }

    private List<LifeEntry> query(String where, String[] args) {
        List<LifeEntry> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, null, where, args, null, null, C_TS + " DESC");
        if (c != null) { while (c.moveToNext()) list.add(fromCursor(c)); c.close(); }
        db.close();
        return list;
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private ContentValues toCV(LifeEntry e) {
        ContentValues cv = new ContentValues();
        cv.put(C_TITLE, e.getTitle());
        cv.put(C_BODY,  e.getBody());
        cv.put(C_DATE,  e.getDate());
        cv.put(C_MOOD,  e.getMood());
        cv.put(C_IMG,   e.getImagePath());
        cv.put(C_AUD,   e.getAudioPath());
        cv.put(C_VID,   e.getVideoPath());
        cv.put(C_LOCK,  e.isLocked() ? 1 : 0);
        cv.put(C_TS,    e.getCreatedAt());
        return cv;
    }

    private LifeEntry fromCursor(Cursor c) {
        LifeEntry e = new LifeEntry();
        e.setId(        c.getLong(  c.getColumnIndexOrThrow(C_ID)));
        e.setTitle(     c.getString(c.getColumnIndexOrThrow(C_TITLE)));
        e.setBody(      c.getString(c.getColumnIndexOrThrow(C_BODY)));
        e.setDate(      c.getString(c.getColumnIndexOrThrow(C_DATE)));
        e.setMood(      c.getString(c.getColumnIndexOrThrow(C_MOOD)));
        e.setImagePath( c.getString(c.getColumnIndexOrThrow(C_IMG)));
        e.setAudioPath( c.getString(c.getColumnIndexOrThrow(C_AUD)));
        e.setVideoPath( c.getString(c.getColumnIndexOrThrow(C_VID)));
        e.setLocked(    c.getInt(   c.getColumnIndexOrThrow(C_LOCK)) == 1);
        e.setCreatedAt( c.getLong(  c.getColumnIndexOrThrow(C_TS)));
        return e;
    }
}
