package com.pearemichael.syntax;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** App-private top-level navigation history. */
public final class HistoryStore extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "syntax_browser_history.db";
    private static final int DATABASE_VERSION = 1;
    private static final long DUPLICATE_WINDOW_MS = 3000L;

    public static final class Visit {
        public final long id;
        public final String title;
        public final String url;
        public final long visitedAt;

        private Visit(long id, String title, String url, long visitedAt) {
            this.id = id;
            this.title = title;
            this.url = url;
            this.visitedAt = visitedAt;
        }
    }

    public HistoryStore(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE history ("
            + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "title TEXT NOT NULL, "
            + "url TEXT NOT NULL, "
            + "visited_at INTEGER NOT NULL)");
        database.execSQL("CREATE INDEX history_visited_at_idx ON history(visited_at DESC)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        throw new IllegalStateException(
            "No history database migration is defined from " + oldVersion + " to " + newVersion);
    }

    /** Records a successful top-level HTTP(S) page, suppressing duplicate callbacks. */
    public boolean recordVisit(String title, String inputUrl) {
        String url = BrowserAddressResolver.resolveWebAddress(inputUrl);
        if (url == null) return false;
        SQLiteDatabase database = getWritableDatabase();
        long now = System.currentTimeMillis();
        try (Cursor cursor = database.query("history", new String[]{"url", "visited_at"},
            null, null, null, null, "visited_at DESC, _id DESC", "1")) {
            if (cursor.moveToFirst()
                && url.equals(cursor.getString(0))
                && now - cursor.getLong(1) < DUPLICATE_WINDOW_MS) {
                return false;
            }
        }

        String safeTitle = title == null ? "" : title.trim();
        if (safeTitle.isEmpty()) safeTitle = url;
        ContentValues values = new ContentValues();
        values.put("title", safeTitle);
        values.put("url", url);
        values.put("visited_at", now);
        return database.insert("history", null, values) != -1L;
    }

    public List<Visit> getRecentVisits(int limit) {
        if (limit <= 0) return Collections.emptyList();
        List<Visit> visits = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(
            "history", new String[]{"_id", "title", "url", "visited_at"},
            null, null, null, null, "visited_at DESC, _id DESC",
            Integer.toString(Math.min(limit, 500)))) {
            while (cursor.moveToNext()) {
                visits.add(new Visit(cursor.getLong(0), cursor.getString(1),
                    cursor.getString(2), cursor.getLong(3)));
            }
        }
        return Collections.unmodifiableList(visits);
    }

    public int clearHistory() {
        return getWritableDatabase().delete("history", null, null);
    }
}
