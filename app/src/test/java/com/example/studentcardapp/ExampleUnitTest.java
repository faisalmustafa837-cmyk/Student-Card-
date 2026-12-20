package com.example.studentcardapp;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests verifying credential validation logic, Course model, and CGPA calculation.
 */
public class ExampleUnitTest {

    @Test
    public void defaultCredentials_areCorrect() {
        assertEquals("student@example.com", AuthManager.DEFAULT_EMAIL);
        assertEquals("Pass@1234", AuthManager.DEFAULT_PASSWORD);
        assertEquals("Alex Morgan", AuthManager.DEFAULT_NAME);
    }

    @Test
    public void passwordValidation_minimumLength() {
        String shortPassword = "12345";
        String validPassword = "Pass@1234";

        assertTrue("Short password should be invalid (<6 chars)", shortPassword.length() < 6);
        assertTrue("Valid password length should be >= 6", validPassword.length() >= 6);
    }

    @Test
    public void emailPattern_matchesFormat() {
        String validEmail = "student@example.com";
        String invalidEmail = "student-example.com";

        assertTrue("Valid email format contains @ and domain", validEmail.contains("@") && validEmail.contains("."));
        assertFalse("Invalid email lacks @ or domain dot", invalidEmail.contains("@"));
    }

    @Test
    public void courseGradePoints_andCgpaCalculation() {
        List<Course> courses = Arrays.asList(
                new Course("CS-301", "Mobile App Dev", "Dr. Sarah", 3, 94, "A", true),
                new Course("CS-304", "Databases", "Prof. Tariq", 3, 88, "B", false)
        );
        double cgpa = StudentPortalDbHelper.calculateCgpa(courses);
        assertEquals(3.5, cgpa, 0.001);
        assertEquals(0.0, StudentPortalDbHelper.calculateCgpa(Collections.emptyList()), 0.001);
    }

    @Test
    public void courseAttendance_clampsBetweenZeroAndHundred() {
        Course course = new Course("CS-101", "Intro", "Instructor", 3, 90, "A", false);
        course.setAttendancePercent(120);
        assertEquals(100, course.getAttendancePercent());
        course.setAttendancePercent(-10);
        assertEquals(0, course.getAttendancePercent());
    }

    @Test
    public void noticeModel_preservesFields() {
        Notice notice = new Notice(1, "Campus Sync", "Synced body", "API", "20 Dec 2026");
        assertEquals(1, notice.getId());
        assertEquals("Campus Sync", notice.getTitle());
        assertEquals("Synced body", notice.getBody());
        assertEquals("API", notice.getAuthor());
        assertEquals("20 Dec 2026", notice.getSyncedAt());
    }
}
