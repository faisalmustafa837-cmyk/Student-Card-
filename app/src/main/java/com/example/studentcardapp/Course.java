package com.example.studentcardapp;

/**
 * Model class representing an enrolled university course stored in SQLite.
 */
public class Course {

    private int id;
    private String code;
    private String title;
    private String instructor;
    private int credits;
    private int attendancePercent;
    private String grade;
    private boolean favorite;

    public Course(int id, String code, String title, String instructor,
                  int credits, int attendancePercent, String grade, boolean favorite) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.instructor = instructor;
        this.credits = credits;
        this.attendancePercent = attendancePercent;
        this.grade = grade;
        this.favorite = favorite;
    }

    public Course(String code, String title, String instructor,
                  int credits, int attendancePercent, String grade, boolean favorite) {
        this(0, code, title, instructor, credits, attendancePercent, grade, favorite);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public int getAttendancePercent() {
        return attendancePercent;
    }

    public void setAttendancePercent(int attendancePercent) {
        this.attendancePercent = Math.max(0, Math.min(100, attendancePercent));
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    /**
     * Converts letter grade to 4.0 GPA scale grade points.
     */
    public double getGradePoints() {
        if (grade == null) {
            return 0.0;
        }
        switch (grade.trim().toUpperCase()) {
            case "A+":
            case "A":
                return 4.0;
            case "A-":
                return 3.7;
            case "B+":
                return 3.3;
            case "B":
                return 3.0;
            case "B-":
                return 2.7;
            case "C+":
                return 2.3;
            case "C":
                return 2.0;
            case "C-":
                return 1.7;
            case "D":
                return 1.0;
            default:
                return 0.0;
        }
    }
}

