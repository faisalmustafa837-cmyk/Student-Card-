package com.example.studentcardapp;

/**
 * Model class representing a synced campus notice/announcement stored in SQLite
 * via StudentContentProvider and synchronized with the REST web service.
 */
public class Notice {

    private int id;
    private String title;
    private String body;
    private String author;
    private String syncedAt;

    public Notice(int id, String title, String body, String author, String syncedAt) {
        this.id = id;
        this.title = title;
        this.body = body;
        this.author = author;
        this.syncedAt = syncedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getSyncedAt() {
        return syncedAt;
    }

    public void setSyncedAt(String syncedAt) {
        this.syncedAt = syncedAt;
    }
}
