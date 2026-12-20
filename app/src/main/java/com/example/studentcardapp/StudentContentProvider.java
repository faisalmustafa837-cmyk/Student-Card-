package com.example.studentcardapp;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Internal ContentProvider exposing SQLite tables (courses and notices)
 * for standardized ContentResolver queries and offline-first data syncing.
 */
public class StudentContentProvider extends ContentProvider {

    public static final String AUTHORITY = "com.example.studentcardapp.provider";
    public static final Uri BASE_CONTENT_URI = Uri.parse("content://" + AUTHORITY);

    public static final Uri COURSES_URI = BASE_CONTENT_URI.buildUpon()
            .appendPath(StudentPortalDbHelper.TABLE_COURSES)
            .build();

    public static final Uri NOTICES_URI = BASE_CONTENT_URI.buildUpon()
            .appendPath(StudentPortalDbHelper.TABLE_NOTICES)
            .build();

    private static final int CODE_COURSES = 100;
    private static final int CODE_COURSE_ID = 101;
    private static final int CODE_NOTICES = 200;
    private static final int CODE_NOTICE_ID = 201;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        uriMatcher.addURI(AUTHORITY, StudentPortalDbHelper.TABLE_COURSES, CODE_COURSES);
        uriMatcher.addURI(AUTHORITY, StudentPortalDbHelper.TABLE_COURSES + "/#", CODE_COURSE_ID);
        uriMatcher.addURI(AUTHORITY, StudentPortalDbHelper.TABLE_NOTICES, CODE_NOTICES);
        uriMatcher.addURI(AUTHORITY, StudentPortalDbHelper.TABLE_NOTICES + "/#", CODE_NOTICE_ID);
    }

    private StudentPortalDbHelper dbHelper;

    @Override
    public boolean onCreate() {
        dbHelper = new StudentPortalDbHelper(getContext());
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri,
                        @Nullable String[] projection,
                        @Nullable String selection,
                        @Nullable String[] selectionArgs,
                        @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;
        int match = uriMatcher.match(uri);

        switch (match) {
            case CODE_COURSES:
                cursor = db.query(StudentPortalDbHelper.TABLE_COURSES, projection, selection,
                        selectionArgs, null, null, sortOrder);
                break;
            case CODE_COURSE_ID:
                String courseSelection = StudentPortalDbHelper.COL_ID + " = ?";
                String[] courseArgs = new String[]{String.valueOf(ContentUris.parseId(uri))};
                cursor = db.query(StudentPortalDbHelper.TABLE_COURSES, projection, courseSelection,
                        courseArgs, null, null, sortOrder);
                break;
            case CODE_NOTICES:
                cursor = db.query(StudentPortalDbHelper.TABLE_NOTICES, projection, selection,
                        selectionArgs, null, null, sortOrder);
                break;
            case CODE_NOTICE_ID:
                String noticeSelection = StudentPortalDbHelper.COL_NOTICE_ID + " = ?";
                String[] noticeArgs = new String[]{String.valueOf(ContentUris.parseId(uri))};
                cursor = db.query(StudentPortalDbHelper.TABLE_NOTICES, projection, noticeSelection,
                        noticeArgs, null, null, sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        if (getContext() != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }
        return cursor;
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Uri insertedUri;
        int match = uriMatcher.match(uri);

        switch (match) {
            case CODE_COURSES: {
                long id = db.insert(StudentPortalDbHelper.TABLE_COURSES, null, values);
                if (id <= 0) {
                    throw new SQLException("Failed to insert row into " + uri);
                }
                insertedUri = ContentUris.withAppendedId(COURSES_URI, id);
                break;
            }
            case CODE_NOTICES: {
                long id = db.insert(StudentPortalDbHelper.TABLE_NOTICES, null, values);
                if (id <= 0) {
                    throw new SQLException("Failed to insert row into " + uri);
                }
                insertedUri = ContentUris.withAppendedId(NOTICES_URI, id);
                break;
            }
            default:
                throw new IllegalArgumentException("Insert not supported for URI: " + uri);
        }

        if (getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return insertedUri;
    }

    @Override
    public int update(@NonNull Uri uri,
                      @Nullable ContentValues values,
                      @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsUpdated;
        int match = uriMatcher.match(uri);

        switch (match) {
            case CODE_COURSES:
                rowsUpdated = db.update(StudentPortalDbHelper.TABLE_COURSES, values, selection, selectionArgs);
                break;
            case CODE_COURSE_ID:
                rowsUpdated = db.update(
                        StudentPortalDbHelper.TABLE_COURSES,
                        values,
                        StudentPortalDbHelper.COL_ID + " = ?",
                        new String[]{String.valueOf(ContentUris.parseId(uri))}
                );
                break;
            case CODE_NOTICES:
                rowsUpdated = db.update(StudentPortalDbHelper.TABLE_NOTICES, values, selection, selectionArgs);
                break;
            case CODE_NOTICE_ID:
                rowsUpdated = db.update(
                        StudentPortalDbHelper.TABLE_NOTICES,
                        values,
                        StudentPortalDbHelper.COL_NOTICE_ID + " = ?",
                        new String[]{String.valueOf(ContentUris.parseId(uri))}
                );
                break;
            default:
                throw new IllegalArgumentException("Update not supported for URI: " + uri);
        }

        if (rowsUpdated > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rowsUpdated;
    }

    @Override
    public int delete(@NonNull Uri uri,
                      @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsDeleted;
        int match = uriMatcher.match(uri);

        switch (match) {
            case CODE_COURSES:
                rowsDeleted = db.delete(StudentPortalDbHelper.TABLE_COURSES, selection, selectionArgs);
                break;
            case CODE_COURSE_ID:
                rowsDeleted = db.delete(
                        StudentPortalDbHelper.TABLE_COURSES,
                        StudentPortalDbHelper.COL_ID + " = ?",
                        new String[]{String.valueOf(ContentUris.parseId(uri))}
                );
                break;
            case CODE_NOTICES:
                rowsDeleted = db.delete(StudentPortalDbHelper.TABLE_NOTICES, selection, selectionArgs);
                break;
            case CODE_NOTICE_ID:
                rowsDeleted = db.delete(
                        StudentPortalDbHelper.TABLE_NOTICES,
                        StudentPortalDbHelper.COL_NOTICE_ID + " = ?",
                        new String[]{String.valueOf(ContentUris.parseId(uri))}
                );
                break;
            default:
                throw new IllegalArgumentException("Delete not supported for URI: " + uri);
        }

        if (rowsDeleted > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rowsDeleted;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        switch (uriMatcher.match(uri)) {
            case CODE_COURSES:
                return "vnd.android.cursor.dir/vnd." + AUTHORITY + "." + StudentPortalDbHelper.TABLE_COURSES;
            case CODE_COURSE_ID:
                return "vnd.android.cursor.item/vnd." + AUTHORITY + "." + StudentPortalDbHelper.TABLE_COURSES;
            case CODE_NOTICES:
                return "vnd.android.cursor.dir/vnd." + AUTHORITY + "." + StudentPortalDbHelper.TABLE_NOTICES;
            case CODE_NOTICE_ID:
                return "vnd.android.cursor.item/vnd." + AUTHORITY + "." + StudentPortalDbHelper.TABLE_NOTICES;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
    }
}
