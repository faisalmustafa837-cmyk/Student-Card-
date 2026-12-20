package com.example.studentcardapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * StudentPortalDbHelper provides SQLite database persistence for enrolled courses,
 * attendance tracking, grade records, and synced campus notices.
 */
public class StudentPortalDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "student_portal.db";
    private static final int DATABASE_VERSION = 2;

    // Courses Table
    public static final String TABLE_COURSES = "courses";
    public static final String COL_ID = "id";
    public static final String COL_CODE = "code";
    public static final String COL_TITLE = "title";
    public static final String COL_INSTRUCTOR = "instructor";
    public static final String COL_CREDITS = "credits";
    public static final String COL_ATTENDANCE = "attendance_percent";
    public static final String COL_GRADE = "grade";
    public static final String COL_FAVORITE = "is_favorite";

    // Notices Table (Web Service Offline Sync Cache)
    public static final String TABLE_NOTICES = "notices";
    public static final String COL_NOTICE_ID = "id";
    public static final String COL_NOTICE_TITLE = "title";
    public static final String COL_NOTICE_BODY = "body";
    public static final String COL_NOTICE_AUTHOR = "author";
    public static final String COL_NOTICE_SYNCED_AT = "synced_at";

    public StudentPortalDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createCoursesTable = "CREATE TABLE IF NOT EXISTS " + TABLE_COURSES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CODE + " TEXT NOT NULL, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_INSTRUCTOR + " TEXT NOT NULL, "
                + COL_CREDITS + " INTEGER NOT NULL, "
                + COL_ATTENDANCE + " INTEGER NOT NULL, "
                + COL_GRADE + " TEXT NOT NULL, "
                + COL_FAVORITE + " INTEGER NOT NULL DEFAULT 0)";
        db.execSQL(createCoursesTable);
        seedInitialCourses(db);

        createNoticesTable(db);
        seedInitialNotices(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createNoticesTable(db);
            seedInitialNotices(db);
        }
    }

    private void createNoticesTable(SQLiteDatabase db) {
        String createNoticesSql = "CREATE TABLE IF NOT EXISTS " + TABLE_NOTICES + " ("
                + COL_NOTICE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NOTICE_TITLE + " TEXT NOT NULL, "
                + COL_NOTICE_BODY + " TEXT NOT NULL, "
                + COL_NOTICE_AUTHOR + " TEXT NOT NULL, "
                + COL_NOTICE_SYNCED_AT + " TEXT NOT NULL)";
        db.execSQL(createNoticesSql);
    }

    /**
     * Inserts realistic initial university courses on first database creation.
     */
    private void seedInitialCourses(SQLiteDatabase db) {
        List<Course> defaults = new ArrayList<>();
        defaults.add(new Course("CS-301", "Mobile App Development", "Dr. Sarah Ahmed", 3, 94, "A", true));
        defaults.add(new Course("CS-304", "Database Systems", "Prof. Tariq Mahmood", 4, 88, "A-", false));
        defaults.add(new Course("CS-312", "Software Engineering", "Dr. Ayesha Khan", 3, 91, "A", false));
        defaults.add(new Course("CS-320", "Computer Networks", "Engr. Bilal Raza", 3, 82, "B+", false));
        defaults.add(new Course("CS-335", "Artificial Intelligence", "Dr. Nadia Malik", 3, 96, "A", true));
        defaults.add(new Course("HU-201", "Technical Report Writing", "Ms. Hina Siddiqui", 2, 73, "B", false));

        for (Course course : defaults) {
            db.insert(TABLE_COURSES, null, toContentValues(course));
        }
    }

    /**
     * Seeds initial offline notices so the sync feed works without network access.
     */
    private void seedInitialNotices(SQLiteDatabase db) {
        insertNoticeInternal(db,
                "Welcome to Campus Offline Cache",
                "Notices fetched from the REST Web Service are saved inside SQLite via StudentContentProvider for offline reading.",
                "Offline Cache",
                "Cached Default");
        insertNoticeInternal(db,
                "Final Semester Project Guidelines",
                "Submit your mobile app repository link, API tests in Postman, and WebView module documentation before the deadline.",
                "CS Department",
                "Cached Default");
        insertNoticeInternal(db,
                "Library Smart Card Verification",
                "Digital Student ID cards can now be scanned using the built-in ML Kit OCR scanner.",
                "Admin Office",
                "Cached Default");
    }

    private void insertNoticeInternal(SQLiteDatabase db, String title, String body, String author, String syncedAt) {
        ContentValues values = new ContentValues();
        values.put(COL_NOTICE_TITLE, title);
        values.put(COL_NOTICE_BODY, body);
        values.put(COL_NOTICE_AUTHOR, author);
        values.put(COL_NOTICE_SYNCED_AT, syncedAt);
        db.insert(TABLE_NOTICES, null, values);
    }

    /**
     * Retrieves all courses sorted with pinned/favorite courses at the top.
     */
    public List<Course> getAllCourses() {
        List<Course> courseList = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_COURSES,
                null,
                null,
                null,
                null,
                null,
                COL_FAVORITE + " DESC, " + COL_ID + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Course course = new Course(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_INSTRUCTOR)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_CREDITS)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ATTENDANCE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_GRADE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_FAVORITE)) == 1
                );
                courseList.add(course);
            }
            cursor.close();
        }
        return courseList;
    }

    /**
     * Inserts a new course record into SQLite.
     */
    public long insertCourse(Course course) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_COURSES, null, toContentValues(course));
    }

    /**
     * Updates an existing course record in SQLite.
     */
    public int updateCourse(Course course) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(
                TABLE_COURSES,
                toContentValues(course),
                COL_ID + " = ?",
                new String[]{String.valueOf(course.getId())}
        );
    }

    /**
     * Deletes a course record by ID.
     */
    public int deleteCourse(int courseId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(
                TABLE_COURSES,
                COL_ID + " = ?",
                new String[]{String.valueOf(courseId)}
        );
    }

    /**
     * Toggles the pinned/favorite flag of a course.
     */
    public int toggleFavorite(int courseId, boolean newFavoriteState) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FAVORITE, newFavoriteState ? 1 : 0);
        return db.update(
                TABLE_COURSES,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(courseId)}
        );
    }

    /**
     * Updates only the attendance percentage of a specific course.
     */
    public int updateAttendance(int courseId, int newAttendancePercent) {
        int clamped = Math.max(0, Math.min(100, newAttendancePercent));
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ATTENDANCE, clamped);
        return db.update(
                TABLE_COURSES,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(courseId)}
        );
    }

    /**
     * Clears the courses table and re-seeds the default sample courses.
     */
    public void resetToSampleData() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_COURSES, null, null);
        seedInitialCourses(db);
    }

    /**
     * Computes credit-weighted GPA across a list of courses.
     */
    public static double calculateCgpa(List<Course> courses) {
        if (courses == null || courses.isEmpty()) {
            return 0.0;
        }
        double totalWeightedPoints = 0.0;
        int totalCredits = 0;
        for (Course course : courses) {
            totalWeightedPoints += course.getGradePoints() * course.getCredits();
            totalCredits += course.getCredits();
        }
        return totalCredits > 0 ? totalWeightedPoints / totalCredits : 0.0;
    }

    private ContentValues toContentValues(Course course) {
        ContentValues values = new ContentValues();
        values.put(COL_CODE, course.getCode());
        values.put(COL_TITLE, course.getTitle());
        values.put(COL_INSTRUCTOR, course.getInstructor());
        values.put(COL_CREDITS, course.getCredits());
        values.put(COL_ATTENDANCE, course.getAttendancePercent());
        values.put(COL_GRADE, course.getGrade());
        values.put(COL_FAVORITE, course.isFavorite() ? 1 : 0);
        return values;
    }
}
