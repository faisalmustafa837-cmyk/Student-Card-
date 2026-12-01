package com.example.studentcardapp;

import android.content.Context;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom RecyclerView Adapter displaying Course records loaded from SQLite.
 * Supports item click, 3-dot Popup Menu trigger, and long-press Context Menu.
 */
public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    public interface CourseActionListener {
        void onCourseClicked(Course course);
        void onPopupMenuRequested(View anchorView, Course course);
        void onContextMenuPrepared(Course course);
    }

    private final List<Course> courses = new ArrayList<>();
    private final CourseActionListener listener;
    private final MenuInflater menuInflater;

    public CourseAdapter(MenuInflater menuInflater, CourseActionListener listener) {
        this.menuInflater = menuInflater;
        this.listener = listener;
    }

    /**
     * Replaces the current dataset and refreshes the RecyclerView.
     */
    public void submitList(List<Course> newCourses) {
        courses.clear();
        if (newCourses != null) {
            courses.addAll(newCourses);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_course, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        Course course = courses.get(position);
        Context context = holder.itemView.getContext();

        holder.tvCode.setText(course.getCode());
        holder.tvTitle.setText(course.getTitle());
        holder.tvInstructor.setText(course.getInstructor());
        holder.tvCredits.setText(context.getString(R.string.credits_format, course.getCredits()));
        holder.tvAttendance.setText(context.getString(R.string.attendance_percent_format, course.getAttendancePercent()));
        holder.tvGrade.setText(context.getString(R.string.grade_badge_format, course.getGrade()));

        // Highlight low attendance in error color
        int attendanceColor = course.getAttendancePercent() >= 75
                ? ContextCompat.getColor(context, R.color.secondary)
                : ContextCompat.getColor(context, R.color.error);
        holder.tvAttendance.setTextColor(attendanceColor);

        // Show star icon for pinned courses
        holder.ivPin.setVisibility(course.isFavorite() ? View.VISIBLE : View.GONE);

        // Standard item click -> show course details
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onCourseClicked(course);
            }
        });

        // 3-dot overflow button -> opens PopupMenu
        holder.btnMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onPopupMenuRequested(v, course);
            }
        });

        // Long press -> inflates ContextMenu
        holder.itemView.setOnCreateContextMenuListener(new View.OnCreateContextMenuListener() {
            @Override
            public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
                listener.onContextMenuPrepared(course);
                menu.setHeaderTitle(course.getCode() + " • " + course.getTitle());
                menuInflater.inflate(R.menu.menu_course_context, menu);
            }
        });
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    static class CourseViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCode;
        final ImageView ivPin;
        final ImageButton btnMore;
        final TextView tvTitle;
        final TextView tvInstructor;
        final TextView tvCredits;
        final TextView tvAttendance;
        final TextView tvGrade;

        CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCode = itemView.findViewById(R.id.tvCourseCode);
            ivPin = itemView.findViewById(R.id.ivCoursePin);
            btnMore = itemView.findViewById(R.id.btnCourseMore);
            tvTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvInstructor = itemView.findViewById(R.id.tvCourseInstructor);
            tvCredits = itemView.findViewById(R.id.tvCourseCredits);
            tvAttendance = itemView.findViewById(R.id.tvCourseAttendance);
            tvGrade = itemView.findViewById(R.id.tvCourseGrade);
        }
    }
}

