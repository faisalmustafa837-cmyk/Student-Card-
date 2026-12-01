package com.example.studentcardapp;

/**
 * Interface implemented by dashboard tabs backed by SQLite so they can refresh
 * whenever courses, grades, or attendance records change.
 */
public interface RefreshableTab {
    void refreshFromDatabase();
}

