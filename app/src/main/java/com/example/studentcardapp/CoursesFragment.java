package com.example.studentcardapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Tab 1: CoursesFragment
 * Demonstrates RecyclerView + Custom Adapter (CourseAdapter) + SQLite Database,
 * with PopupMenu on item overflow button and ContextMenu on long-press.
 */
public class CoursesFragment extends Fragment implements
        CourseAdapter.CourseActionListener,
        RefreshableTab {

    private RecyclerView rvCourses;
    private TextView tvEmptyCourses;
    private FloatingActionButton fabAddCourse;

    private StudentPortalDbHelper dbHelper;
    private CourseAdapter courseAdapter;
    private Course contextMenuCourse;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_courses, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new StudentPortalDbHelper(requireContext());
        rvCourses = view.findViewById(R.id.rvCourses);
        tvEmptyCourses = view.findViewById(R.id.tvEmptyCourses);
        fabAddCourse = view.findViewById(R.id.fabAddCourse);

        courseAdapter = new CourseAdapter(requireActivity().getMenuInflater(), this);
        rvCourses.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCourses.setAdapter(courseAdapter);

        fabAddCourse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CourseDialogHelper.showCourseFormDialog(
                        requireContext(),
                        dbHelper,
                        null,
                        new CourseDialogHelper.OnCoursesChangedListener() {
                            @Override
                            public void onCoursesChanged() {
                                notifyDashboardDataChanged();
                            }
                        }
                );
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
        if (dbHelper == null || courseAdapter == null) {
            return;
        }
        List<Course> courses = dbHelper.getAllCourses();
        courseAdapter.submitList(courses);
        tvEmptyCourses.setVisibility(courses.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onCourseClicked(Course course) {
        CourseDialogHelper.showCourseDetailsDialog(requireContext(), course);
    }

    /**
     * Displays a PopupMenu anchored to the clicked item's overflow button.
     */
    @Override
    public void onPopupMenuRequested(View anchorView, Course course) {
        PopupMenu popupMenu = new PopupMenu(requireContext(), anchorView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_course_popup, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.popup_view_details) {
                    CourseDialogHelper.showCourseDetailsDialog(requireContext(), course);
                    return true;
                } else if (id == R.id.popup_toggle_pin) {
                    toggleCoursePin(course);
                    return true;
                } else if (id == R.id.popup_edit_course) {
                    openEditDialog(course);
                    return true;
                } else if (id == R.id.popup_delete_course) {
                    openDeleteDialog(course);
                    return true;
                }
                return false;
            }
        });
        popupMenu.show();
    }

    @Override
    public void onContextMenuPrepared(Course course) {
        this.contextMenuCourse = course;
    }

    /**
     * Handles Context Menu item selections triggered via long-press on a course card.
     */
    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id != R.id.context_edit_course
                && id != R.id.context_toggle_pin
                && id != R.id.context_delete_course) {
            return super.onContextItemSelected(item);
        }

        if (contextMenuCourse == null) {
            return false;
        }

        Course selected = contextMenuCourse;
        contextMenuCourse = null;

        if (id == R.id.context_edit_course) {
            openEditDialog(selected);
            return true;
        } else if (id == R.id.context_toggle_pin) {
            toggleCoursePin(selected);
            return true;
        } else if (id == R.id.context_delete_course) {
            openDeleteDialog(selected);
            return true;
        }
        return false;
    }

    private void toggleCoursePin(Course course) {
        boolean newState = !course.isFavorite();
        dbHelper.toggleFavorite(course.getId(), newState);
        Toast.makeText(
                requireContext(),
                newState ? R.string.msg_course_pinned : R.string.msg_course_unpinned,
                Toast.LENGTH_SHORT
        ).show();
        notifyDashboardDataChanged();
    }

    private void openEditDialog(Course course) {
        CourseDialogHelper.showCourseFormDialog(
                requireContext(),
                dbHelper,
                course,
                new CourseDialogHelper.OnCoursesChangedListener() {
                    @Override
                    public void onCoursesChanged() {
                        notifyDashboardDataChanged();
                    }
                }
        );
    }

    private void openDeleteDialog(Course course) {
        CourseDialogHelper.showDeleteCourseDialog(
                requireContext(),
                dbHelper,
                course,
                new CourseDialogHelper.OnCoursesChangedListener() {
                    @Override
                    public void onCoursesChanged() {
                        notifyDashboardDataChanged();
                    }
                }
        );
    }

    private void notifyDashboardDataChanged() {
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).notifyAllTabsDataChanged();
        } else {
            refreshFromDatabase();
        }
    }
}

