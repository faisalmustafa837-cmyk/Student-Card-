package com.example.studentcardapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Tab 3: ResultsFragment
 * Demonstrates default ArrayAdapter<String> with ListView and CGPA calculation
 * loaded from the SQLite database.
 */
public class ResultsFragment extends Fragment implements RefreshableTab {

    private TextView tvCgpaSummary;
    private ListView lvResults;
    private StudentPortalDbHelper dbHelper;
    private ArrayAdapter<String> resultsAdapter;
    private final List<String> formattedResults = new ArrayList<>();
    private final List<Course> courseList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_results, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new StudentPortalDbHelper(requireContext());
        tvCgpaSummary = view.findViewById(R.id.tvResultsCgpaSummary);
        lvResults = view.findViewById(R.id.lvResults);

        // Default Android ArrayAdapter displaying formatted transcript rows
        resultsAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                formattedResults
        );
        lvResults.setAdapter(resultsAdapter);

        lvResults.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < courseList.size()) {
                    CourseDialogHelper.showCourseDetailsDialog(requireContext(), courseList.get(position));
                }
            }
        });

        refreshFromDatabase();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshFromDatabase();
    }

    @Override
    public void refreshFromDatabase() {
        if (dbHelper == null || resultsAdapter == null) {
            return;
        }
        courseList.clear();
        courseList.addAll(dbHelper.getAllCourses());

        formattedResults.clear();
        for (Course course : courseList) {
            String row = String.format(
                    Locale.getDefault(),
                    "%s — %s\nGrade: %s (%.1f GPA)  •  %d Cr",
                    course.getCode(),
                    course.getTitle(),
                    course.getGrade(),
                    course.getGradePoints(),
                    course.getCredits()
            );
            formattedResults.add(row);
        }

        double cgpa = StudentPortalDbHelper.calculateCgpa(courseList);
        tvCgpaSummary.setText(getString(R.string.cgpa_summary_format, cgpa, courseList.size()));
        resultsAdapter.notifyDataSetChanged();
    }
}

