package com.example.studentcardapp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * ViewPager2 FragmentStateAdapter managing the 4 Dashboard tabs:
 * 0 -> Home (GridLayout Modules)
 * 1 -> Courses (RecyclerView + SQLite + Popup/Context Menus)
 * 2 -> Attendance (ListView + Custom AttendanceAdapter + Context Menu)
 * 3 -> Results (ListView + Default ArrayAdapter + CGPA Summary)
 */
public class DashboardPagerAdapter extends FragmentStateAdapter {

    public static final int TAB_COUNT = 4;

    private final String userName;
    private final String userEmail;

    public DashboardPagerAdapter(@NonNull FragmentActivity fragmentActivity,
                                 String userName,
                                 String userEmail) {
        super(fragmentActivity);
        this.userName = userName;
        this.userEmail = userEmail;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 1:
                return new CoursesFragment();
            case 2:
                return new AttendanceFragment();
            case 3:
                return new ResultsFragment();
            case 0:
            default:
                return DashboardHomeFragment.newInstance(userName, userEmail);
        }
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}

