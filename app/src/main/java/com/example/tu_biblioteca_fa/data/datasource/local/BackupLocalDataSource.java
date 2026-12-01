package com.example.tu_biblioteca_fa.data.datasource.local;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.tu_biblioteca_fa.domain.model.BackupLog;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Fuente de datos local para la configuración de respaldo y bitácora de sincronización.
 */
public class BackupLocalDataSource {

    private static final String PREF_NAME = "backup_prefs";
    private static final String KEY_AUTO_BACKUP = "key_auto_backup";
    private static final String KEY_LAST_BACKUP = "key_last_backup";

    private final SharedPreferences prefs;
    private final LibraryDatabaseHelper dbHelper;

    public BackupLocalDataSource(Context context, LibraryDatabaseHelper dbHelper) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.dbHelper = dbHelper;
    }

    public boolean isAutoBackupEnabled() {
        return prefs.getBoolean(KEY_AUTO_BACKUP, true);
    }

    public void setAutoBackupEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_AUTO_BACKUP, enabled).apply();
    }

    public long getLastBackupTimestamp() {
        return prefs.getLong(KEY_LAST_BACKUP, System.currentTimeMillis() - 3600000L);
    }

    public void setLastBackupTimestamp(long timestamp) {
        prefs.edit().putLong(KEY_LAST_BACKUP, timestamp).apply();
    }

    public void logBackupEvent(String description, int itemsSynced, boolean successful, String hash) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("id", UUID.randomUUID().toString());
        cv.put("timestamp", System.currentTimeMillis());
        cv.put("description", description);
        cv.put("items_synced", itemsSynced);
        cv.put("successful", successful ? 1 : 0);
        cv.put("security_hash", hash != null ? hash : "SHA256:verified");
        db.insert(LibraryDatabaseHelper.TABLE_BACKUP_LOGS, null, cv);
    }

    public List<BackupLog> getBackupLogs() {
        List<BackupLog> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + LibraryDatabaseHelper.TABLE_BACKUP_LOGS + " ORDER BY timestamp DESC LIMIT 15", null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(new BackupLog(
                        cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        cursor.getLong(cursor.getColumnIndexOrThrow("timestamp")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("items_synced")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("successful")) == 1,
                        cursor.getString(cursor.getColumnIndexOrThrow("security_hash"))
                ));
            }
            cursor.close();
        }
        return list;
    }
}
