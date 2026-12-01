package com.example.studentcardapp;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.List;

/**
 * Custom ArrayAdapter for ListView displaying per-course attendance progress
 * and exam eligibility status.
 */
public class AttendanceAdapter extends ArrayAdapter<Course> {

    public AttendanceAdapter(@NonNull Context context, @NonNull List<Course> courses) {
        super(context, 0, courses);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_attendance, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Course course = getItem(position);
        if (course != null) {
            Context context = getContext();
            int percent = course.getAttendancePercent();
            boolean isEligible = percent >= 75;

            holder.tvTitle.setText(course.getCode() + " • " + course.getTitle());
            holder.tvPercent.setText(percent + "%");
            holder.pbProgress.setProgress(percent);

            int statusColor = ContextCompat.getColor(
                    context,
                    isEligible ? R.color.secondary : R.color.error
            );
            holder.tvPercent.setTextColor(statusColor);
            holder.tvStatus.setTextColor(statusColor);
            holder.pbProgress.setProgressTintList(ColorStateList.valueOf(statusColor));
            holder.tvStatus.setText(context.getString(
                    isEligible ? R.string.status_eligible : R.string.status_low_attendance
            ));
        }

        return convertView;
    }

    private static class ViewHolder {
        final TextView tvTitle;
        final TextView tvPercent;
        final ProgressBar pbProgress;
        final TextView tvStatus;

        ViewHolder(View view) {
            tvTitle = view.findViewById(R.id.tvAttCourseTitle);
            tvPercent = view.findViewById(R.id.tvAttPercent);
            pbProgress = view.findViewById(R.id.pbAttProgress);
            tvStatus = view.findViewById(R.id.tvAttStatus);
        }
    }
}

