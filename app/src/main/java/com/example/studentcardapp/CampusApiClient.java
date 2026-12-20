package com.example.studentcardapp;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * CampusApiClient handles REST Web Service requests (GET & POST) using HttpURLConnection
 * and syncs remote data into the internal ContentProvider (SQLite) + SharedPreferences
 * for seamless offline support.
 */
public class CampusApiClient {

    public static final String BASE_URL = "https://jsonplaceholder.typicode.com";
    public static final String POSTS_GET_URL = BASE_URL + "/posts?_limit=8";
    public static final String POSTS_CREATE_URL = BASE_URL + "/posts";

    public interface SyncCallback {
        void onComplete(boolean isOnlineSync, List<Notice> notices, String rawJson, String message);
    }

    public interface PostCallback {
        void onComplete(boolean sentToServer, String rawJsonResponse, String message);
    }

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    /**
     * Fetches remote notices via HTTP GET, saves them into StudentContentProvider (SQLite),
     * updates SyncPreferences, and falls back to cached SQLite data when offline.
     */
    public static void fetchAndSyncNotices(Context context, SyncCallback callback) {
        Context appContext = context.getApplicationContext();

        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    URL url = new URL(POSTS_GET_URL);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(7000);
                    conn.setReadTimeout(7000);
                    conn.setRequestProperty("Accept", "application/json");

                    int statusCode = conn.getResponseCode();
                    if (statusCode >= 200 && statusCode < 300) {
                        String responseText = readStream(conn);
                        JSONArray array = new JSONArray(responseText);
                        String timestamp = getCurrentTimestamp();

                        ContentResolver resolver = appContext.getContentResolver();
                        // Clear previous cached API entries and save fresh synced data
                        resolver.delete(StudentContentProvider.NOTICES_URI, null, null);

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            ContentValues values = new ContentValues();
                            values.put(StudentPortalDbHelper.COL_NOTICE_TITLE, capitalize(obj.optString("title")));
                            values.put(StudentPortalDbHelper.COL_NOTICE_BODY, obj.optString("body").replace("\n", " "));
                            values.put(StudentPortalDbHelper.COL_NOTICE_AUTHOR, "Portal API • User #" + obj.optInt("userId", 1));
                            values.put(StudentPortalDbHelper.COL_NOTICE_SYNCED_AT, timestamp);
                            resolver.insert(StudentContentProvider.NOTICES_URI, values);
                        }

                        String preview = responseText.length() > 600
                                ? responseText.substring(0, 600) + "\n..."
                                : responseText;
                        SyncPreferences.saveSyncMetadata(appContext, timestamp, "Online Sync (HTTP " + statusCode + ")", preview);

                        List<Notice> syncedNotices = loadCachedNotices(appContext);
                        NotificationHelper.showNotification(
                                appContext,
                                "Campus Sync Complete",
                                syncedNotices.size() + " notices synced from Web Service into SQLite."
                        );

                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                callback.onComplete(true, syncedNotices, preview, "Synced " + syncedNotices.size() + " items from API (HTTP " + statusCode + ")");
                            }
                        });
                        return;
                    }
                } catch (Exception ignored) {
                    // Offline or unreachable server — seamlessly fall back to local SQLite ContentProvider
                }

                List<Notice> cachedNotices = loadCachedNotices(appContext);
                String lastJson = SyncPreferences.getLastRawJson(appContext);
                if (lastJson.isEmpty()) {
                    lastJson = "{\"status\":\"offline\",\"source\":\"StudentContentProvider (SQLite)\",\"cachedCount\":" + cachedNotices.size() + "}";
                }
                String finalJson = lastJson;

                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onComplete(false, cachedNotices, finalJson,
                                "Offline mode: Loaded " + cachedNotices.size() + " cached records from SQLite");
                    }
                });
            }
        });
    }

    /**
     * Submits a new campus notice via HTTP POST and persists it locally in StudentContentProvider.
     */
    public static void postNotice(Context context, String title, String body, PostCallback callback) {
        Context appContext = context.getApplicationContext();

        executor.execute(new Runnable() {
            @Override
            public void run() {
                String timestamp = getCurrentTimestamp();
                boolean sentOnline = false;
                String rawResponse;
                String statusMsg;

                try {
                    URL url = new URL(POSTS_CREATE_URL);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setConnectTimeout(7000);
                    conn.setReadTimeout(7000);
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    conn.setRequestProperty("Accept", "application/json");

                    JSONObject payload = new JSONObject();
                    payload.put("title", title);
                    payload.put("body", body);
                    payload.put("userId", 1);

                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(payload.toString().getBytes(StandardCharsets.UTF_8));
                    }

                    int code = conn.getResponseCode();
                    if (code >= 200 && code < 300) {
                        rawResponse = readStream(conn);
                        sentOnline = true;
                        statusMsg = "POST succeeded (HTTP " + code + ") & saved to SQLite";
                    } else {
                        rawResponse = "{\"error\":\"HTTP " + code + "\",\"savedLocally\":true}";
                        statusMsg = "Server returned HTTP " + code + "; saved locally in SQLite";
                    }
                } catch (Exception e) {
                    rawResponse = "{\"mode\":\"offline\",\"title\":\"" + title.replace("\"", "'") + "\",\"savedLocally\":true}";
                    statusMsg = "Offline: Notice saved locally in SQLite ContentProvider";
                }

                // Always persist in internal ContentProvider so it appears immediately & offline
                ContentValues values = new ContentValues();
                values.put(StudentPortalDbHelper.COL_NOTICE_TITLE, title);
                values.put(StudentPortalDbHelper.COL_NOTICE_BODY, body);
                values.put(StudentPortalDbHelper.COL_NOTICE_AUTHOR, sentOnline ? "Posted via API (HTTP 201)" : "Saved Offline");
                values.put(StudentPortalDbHelper.COL_NOTICE_SYNCED_AT, timestamp);
                appContext.getContentResolver().insert(StudentContentProvider.NOTICES_URI, values);

                SyncPreferences.saveSyncMetadata(
                        appContext,
                        timestamp,
                        sentOnline ? "Online POST + SQLite" : "Offline Local Save",
                        rawResponse
                );

                NotificationHelper.showNotification(
                        appContext,
                        "Campus Notice Published",
                        title
                );

                boolean finalOnline = sentOnline;
                String finalResponse = rawResponse;
                String finalMsg = statusMsg;
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onComplete(finalOnline, finalResponse, finalMsg);
                    }
                });
            }
        });
    }

    /**
     * Queries cached notices directly from the internal StudentContentProvider.
     */
    public static List<Notice> loadCachedNotices(Context context) {
        List<Notice> list = new ArrayList<>();
        Cursor cursor = context.getContentResolver().query(
                StudentContentProvider.NOTICES_URI,
                null,
                null,
                null,
                StudentPortalDbHelper.COL_NOTICE_ID + " DESC"
        );
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(new Notice(
                        cursor.getInt(cursor.getColumnIndexOrThrow(StudentPortalDbHelper.COL_NOTICE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(StudentPortalDbHelper.COL_NOTICE_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(StudentPortalDbHelper.COL_NOTICE_BODY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(StudentPortalDbHelper.COL_NOTICE_AUTHOR)),
                        cursor.getString(cursor.getColumnIndexOrThrow(StudentPortalDbHelper.COL_NOTICE_SYNCED_AT))
                ));
            }
            cursor.close();
        }
        return list;
    }

    private static String readStream(HttpURLConnection conn) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    private static String getCurrentTimestamp() {
        return new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());
    }

    private static String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
