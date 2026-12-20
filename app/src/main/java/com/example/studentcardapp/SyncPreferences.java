package com.example.studentcardapp;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SyncPreferences stores offline synchronization metadata (last sync time,
 * sync mode, and cached API JSON preview) in SharedPreferences.
 */
public final class SyncPreferences {

    private static final String PREF_NAME = "student_sync_prefs";
    private static final String KEY_LAST_SYNC_TIME = "last_sync_time";
    private static final String KEY_SYNC_STATUS = "sync_status";
    private static final String KEY_LAST_RAW_JSON = "last_raw_json";

    private SyncPreferences() {
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static void saveSyncMetadata(Context context, String timestamp, String status, String rawJson) {
        getPrefs(context).edit()
                .putString(KEY_LAST_SYNC_TIME, timestamp)
                .putString(KEY_SYNC_STATUS, status)
                .putString(KEY_LAST_RAW_JSON, rawJson)
                .apply();
    }

    public static String getLastSyncTime(Context context) {
        return getPrefs(context).getString(KEY_LAST_SYNC_TIME, "Not synced yet (Offline Cache)");
    }

    public static String getSyncStatus(Context context) {
        return getPrefs(context).getString(KEY_SYNC_STATUS, "Offline Cache");
    }

    public static String getLastRawJson(Context context) {
        return getPrefs(context).getString(KEY_LAST_RAW_JSON, "");
    }
}
