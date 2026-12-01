package com.example.studentcardapp;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

/**
 * Tab 2: AttendanceFragment
 * Demonstrates ListView + Custom ArrayAdapter (AttendanceAdapter) + SQLite data source,
 * with standard registerForContextMenu() for updating attendance via long-press.
 */
public class AttendanceFragment extends Fragment implements RefreshableTab {

    private ListView lvAttendance;
    private StudentPortalDbHelper dbHelper;
    private AttendanceAdapter attendanceAdapter;
    private final List<Course> courseList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_attendance, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new StudentPortalDbHelper(requireContext());
        lvAttendance = view.findViewById(R.id.lvAttendance);

        attendanceAdapter = new AttendanceAdapter(requireContext(), courseList);
        lvAttendance.setAdapter(attendanceAdapter);

        // Register ListView for standard Android Context Menu on long-press
        registerForContextMenu(lvAttendance);

        lvAttendance.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Course course = courseList.get(position);
                CourseDialogHelper.showCourseDetailsDialog(requireContext(), course);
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
        if (dbHelper == null || attendanceAdapter == null) {
            return;
        }
        courseList.clear();
        courseList.addAll(dbHelper.getAllCourses());
        attendanceAdapter.notifyDataSetChanged();
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.lvAttendance && menuInfo instanceof AdapterView.AdapterContextMenuInfo) {
            AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) menuInfo;
            if (info.position >= 0 && info.position < courseList.size()) {
                Course selected = courseList.get(info.position);
                menu.setHeaderTitle(selected.getCode() + " • " + selected.getTitle());
                requireActivity().getMenuInflater().inflate(R.menu.menu_attendance_context, menu);
            }
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId != R.id.context_mark_present
                && itemId != R.id.context_mark_absent
                && itemId != R.id.context_attendance_details) {
            return super.onContextItemSelected(item);
        }

        if (!(item.getMenuInfo() instanceof AdapterView.AdapterContextMenuInfo)) {
            return false;
        }

        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info.position < 0 || info.position >= courseList.size()) {
            return false;
        }

        Course selected = courseList.get(info.position);
        if (itemId == R.id.context_mark_present) {
            int updated = Math.min(100, selected.getAttendancePercent() + 2);
            dbHelper.updateAttendance(selected.getId(), updated);
            Toast.makeText(requireContext(), getString(R.string.msg_attendance_updated, updated), Toast.LENGTH_SHORT).show();
            notifyDashboardDataChanged();
            return true;
        } else if (itemId == R.id.context_mark_absent) {
            int updated = Math.max(0, selected.getAttendancePercent() - 3);
            dbHelper.updateAttendance(selected.getId(), updated);
            Toast.makeText(requireContext(), getString(R.string.msg_attendance_updated, updated), Toast.LENGTH_SHORT).show();
            notifyDashboardDataChanged();
            return true;
        } else {
            CourseDialogHelper.showCourseDetailsDialog(requireContext(), selected);
            return true;
        }
    }

    private void notifyDashboardDataChanged() {
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).notifyAllTabsDataChanged();
        } else {
            refreshFromDatabase();
        }
    }
}

