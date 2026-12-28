package com.pearemichael.syntax;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** App-private persistence for browser bookmarks. */
public final class BookmarkStore extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "syntax_browser_data.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_BOOKMARKS = "bookmarks";

    public static final class Bookmark {
        public final long id;
        public final String title;
        public final String url;
        public final long createdAt;

        private Bookmark(long id, String title, String url, long createdAt) {
            this.id = id;
            this.title = title;
            this.url = url;
            this.createdAt = createdAt;
        }
    }

    public BookmarkStore(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE " + TABLE_BOOKMARKS + " ("
            + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "title TEXT NOT NULL, "
            + "url TEXT NOT NULL UNIQUE, "
            + "created_at INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        throw new IllegalStateException(
            "No bookmark database migration is defined from " + oldVersion + " to " + newVersion);
    }

    /** Adds a bookmark; returns its row ID, or -1 for invalid/duplicate input. */
    public long addBookmark(String title, String inputUrl) {
        String normalizedUrl = BrowserAddressResolver.resolveWebAddress(inputUrl);
        if (normalizedUrl == null) return -1L;

        String safeTitle = title == null ? "" : title.trim();
        if (safeTitle.isEmpty()) safeTitle = normalizedUrl;

        ContentValues values = new ContentValues();
        values.put("title", safeTitle);
        values.put("url", normalizedUrl);
        values.put("created_at", System.currentTimeMillis());
        return getWritableDatabase().insertWithOnConflict(
            TABLE_BOOKMARKS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    /** Returns bookmarks newest first. */
    public List<Bookmark> getBookmarks() {
        List<Bookmark> bookmarks = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(
            TABLE_BOOKMARKS,
            new String[]{"_id", "title", "url", "created_at"},
            null, null, null, null,
            "created_at DESC, _id DESC")) {
            while (cursor.moveToNext()) {
                bookmarks.add(new Bookmark(
                    cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getLong(3)));
            }
        }
        return Collections.unmodifiableList(bookmarks);
    }

    /** Updates a bookmark without changing its creation timestamp. Returns false for invalid input or a duplicate URL. */
    public boolean updateBookmark(long id, String title, String inputUrl) {
        if (id <= 0L) return false;
        String normalizedUrl = BrowserAddressResolver.resolveWebAddress(inputUrl);
        if (normalizedUrl == null) return false;

        String safeTitle = title == null ? "" : title.trim();
        if (safeTitle.isEmpty()) safeTitle = normalizedUrl;

        ContentValues values = new ContentValues();
        values.put("title", safeTitle);
        values.put("url", normalizedUrl);
        return getWritableDatabase().updateWithOnConflict(
            TABLE_BOOKMARKS, values, "_id = ?", new String[]{Long.toString(id)},
            SQLiteDatabase.CONFLICT_IGNORE) == 1;
    }

    public boolean deleteBookmark(long id) {
        return getWritableDatabase().delete(
            TABLE_BOOKMARKS, "_id = ?", new String[]{Long.toString(id)}) == 1;
    }
}
