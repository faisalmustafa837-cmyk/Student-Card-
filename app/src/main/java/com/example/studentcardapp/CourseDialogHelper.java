package com.example.studentcardapp;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Shared helper for displaying Add/Edit Course, Details, Delete, and Settings dialogs.
 */
public final class CourseDialogHelper {

    public interface OnCoursesChangedListener {
        void onCoursesChanged();
    }

    private CourseDialogHelper() {
    }

    /**
     * Opens an Add or Edit Course dialog backed by SQLite persistence.
     */
    public static void showCourseFormDialog(
            Context context,
            StudentPortalDbHelper dbHelper,
            @Nullable Course existingCourse,
            OnCoursesChangedListener listener) {

        View formView = LayoutInflater.from(context).inflate(R.layout.dialog_course_form, null);
        TextInputEditText etCode = formView.findViewById(R.id.etCourseCode);
        TextInputEditText etTitle = formView.findViewById(R.id.etCourseTitle);
        TextInputEditText etInstructor = formView.findViewById(R.id.etCourseInstructor);
        TextInputEditText etCredits = formView.findViewById(R.id.etCourseCredits);
        TextInputEditText etAttendance = formView.findViewById(R.id.etCourseAttendance);
        TextInputEditText etGrade = formView.findViewById(R.id.etCourseGrade);

        boolean isEdit = existingCourse != null;
        if (isEdit) {
            etCode.setText(existingCourse.getCode());
            etTitle.setText(existingCourse.getTitle());
            etInstructor.setText(existingCourse.getInstructor());
            etCredits.setText(String.valueOf(existingCourse.getCredits()));
            etAttendance.setText(String.valueOf(existingCourse.getAttendancePercent()));
            etGrade.setText(existingCourse.getGrade());
        } else {
            etCredits.setText("3");
            etAttendance.setText("90");
            etGrade.setText("A");
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(isEdit ? R.string.dialog_edit_course_title : R.string.dialog_add_course_title)
                .setView(formView)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_save, null)
                .create();

        dialog.show();

        // Override positive button to validate fields before closing
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String code = getText(etCode);
                String title = getText(etTitle);
                String instructor = getText(etInstructor);
                String creditsStr = getText(etCredits);
                String attendanceStr = getText(etAttendance);
                String grade = getText(etGrade);

                if (code.isEmpty() || title.isEmpty() || instructor.isEmpty()) {
                    Toast.makeText(context, R.string.error_course_fields, Toast.LENGTH_SHORT).show();
                    return;
                }

                int credits;
                int attendance;
                try {
                    credits = Integer.parseInt(creditsStr);
                    attendance = Integer.parseInt(attendanceStr);
                    if (credits < 1 || credits > 6 || attendance < 0 || attendance > 100) {
                        Toast.makeText(context, R.string.error_invalid_number, Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(context, R.string.error_invalid_number, Toast.LENGTH_SHORT).show();
                    return;
                }

                if (grade.isEmpty()) {
                    grade = "A";
                }

                if (isEdit) {
                    existingCourse.setCode(code);
                    existingCourse.setTitle(title);
                    existingCourse.setInstructor(instructor);
                    existingCourse.setCredits(credits);
                    existingCourse.setAttendancePercent(attendance);
                    existingCourse.setGrade(grade);
                    dbHelper.updateCourse(existingCourse);
                    Toast.makeText(context, R.string.msg_course_updated, Toast.LENGTH_SHORT).show();
                    NotificationHelper.showNotification(context, "Course Updated", code + " • " + title);
                } else {
                    Course newCourse = new Course(code, title, instructor, credits, attendance, grade, false);
                    dbHelper.insertCourse(newCourse);
                    Toast.makeText(context, R.string.msg_course_added, Toast.LENGTH_SHORT).show();
                    NotificationHelper.showNotification(context, "New Course Enrolled", code + " • " + title);
                }

                if (listener != null) {
                    listener.onCoursesChanged();
                }
                dialog.dismiss();
            }
        });
    }

    /**
     * Shows a formatted dialog with complete details for a selected course.
     */
    public static void showCourseDetailsDialog(Context context, Course course) {
        String message = course.getCode() + " — " + course.getTitle() + "\n\n"
                + "Instructor: " + course.getInstructor() + "\n"
                + context.getString(R.string.credits_format, course.getCredits()) + "\n"
                + context.getString(R.string.attendance_percent_format, course.getAttendancePercent()) + "\n"
                + context.getString(R.string.grade_badge_format, course.getGrade());

        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.dialog_course_details_title)
                .setMessage(message)
                .setPositiveButton(R.string.btn_ok, null)
                .show();
    }

    /**
     * Shows a confirmation dialog before deleting a course from SQLite.
     */
    public static void showDeleteCourseDialog(
            Context context,
            StudentPortalDbHelper dbHelper,
            Course course,
            OnCoursesChangedListener listener) {

        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(context.getString(R.string.dialog_delete_message, course.getCode(), course.getTitle()))
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dbHelper.deleteCourse(course.getId());
                        Toast.makeText(context, R.string.msg_course_deleted, Toast.LENGTH_SHORT).show();
                        if (listener != null) {
                            listener.onCoursesChanged();
                        }
                    }
                })
                .show();
    }

    /**
     * Shows theme switcher dialog (Light / Dark / System) for Settings module.
     */
    public static void showAppearanceSettingsDialog(Context context) {
        String[] options = new String[]{
                context.getString(R.string.btn_light_mode),
                context.getString(R.string.btn_dark_mode),
                context.getString(R.string.btn_system_mode)
        };

        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.dialog_settings_title)
                .setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                        } else if (which == 1) {
                            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                        } else {
                            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                        }
                        Toast.makeText(context, R.string.msg_theme_switched, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private static String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }
}

