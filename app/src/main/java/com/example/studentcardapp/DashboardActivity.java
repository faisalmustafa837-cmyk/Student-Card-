package com.example.studentcardapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Screen 6: DashboardActivity
 * Main portal featuring a Navigation Drawer, Options Menu, TabLayout + ViewPager2,
 * and integrated SQLite data source updates across tabs.
 */
public class DashboardActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private MaterialToolbar toolbar;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;

    private StudentPortalDbHelper dbHelper;
    private String userName;
    private String userEmail;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (!isGranted) {
                    Toast.makeText(this, R.string.msg_notification_denied, Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        requestNotificationPermissionIfNeeded();

        // Retrieve user data passed via Intent extras
        userEmail = getIntent().getStringExtra(AuthManager.EXTRA_USER_EMAIL);
        if (userEmail == null || userEmail.isEmpty()) {
            userEmail = AuthManager.DEFAULT_EMAIL;
        }

        userName = getIntent().getStringExtra(AuthManager.EXTRA_USER_NAME);
        if (userName == null || userName.isEmpty()) {
            userName = AuthManager.getUserName(this, userEmail);
        }

        dbHelper = new StudentPortalDbHelper(this);

        initViews();
        setupToolbarAndDrawer();
        setupTabsAndPager();
        setupBackNavigation();
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        toolbar = findViewById(R.id.toolbarDashboard);
        tabLayout = findViewById(R.id.tabLayoutDashboard);
        viewPager = findViewById(R.id.viewPagerDashboard);
        navigationView = findViewById(R.id.navigationView);
    }

    /**
     * Configures MaterialToolbar as the ActionBar and attaches ActionBarDrawerToggle.
     */
    private void setupToolbarAndDrawer() {
        setSupportActionBar(toolbar);

        drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.drawer_open,
                R.string.drawer_close
        );
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();
        drawerToggle.getDrawerArrowDrawable().setColor(
                ContextCompat.getColor(this, R.color.text_primary)
        );

        navigationView.setNavigationItemSelectedListener(this);
        navigationView.setCheckedItem(R.id.nav_home);

        // Bind student name and email into Navigation Drawer header
        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView tvNavName = headerView.findViewById(R.id.tvNavHeaderName);
            TextView tvNavEmail = headerView.findViewById(R.id.tvNavHeaderEmail);
            tvNavName.setText(userName);
            tvNavEmail.setText(userEmail);
        }
    }

    /**
     * Connects ViewPager2 with TabLayout via TabLayoutMediator across 4 sections.
     */
    private void setupTabsAndPager() {
        DashboardPagerAdapter pagerAdapter = new DashboardPagerAdapter(this, userName, userEmail);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, new TabLayoutMediator.TabConfigurationStrategy() {
            @Override
            public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                switch (position) {
                    case 1:
                        tab.setText(R.string.tab_courses);
                        break;
                    case 2:
                        tab.setText(R.string.tab_attendance);
                        break;
                    case 3:
                        tab.setText(R.string.tab_results);
                        break;
                    case 0:
                    default:
                        tab.setText(R.string.tab_home);
                        break;
                }
            }
        }).attach();

        // Keep Navigation Drawer highlight synchronized with active ViewPager2 tab
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                switch (position) {
                    case 0:
                        navigationView.setCheckedItem(R.id.nav_home);
                        break;
                    case 1:
                        navigationView.setCheckedItem(R.id.nav_courses);
                        break;
                    case 2:
                        navigationView.setCheckedItem(R.id.nav_attendance);
                        break;
                    case 3:
                        navigationView.setCheckedItem(R.id.nav_results);
                        break;
                }
            }
        });
    }

    /**
     * Closes the Navigation Drawer before exiting if it is currently open.
     */
    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    /**
     * Switches the active ViewPager2 tab programmatically.
     */
    public void navigateToTab(int tabIndex) {
        if (tabIndex >= 0 && tabIndex < DashboardPagerAdapter.TAB_COUNT) {
            viewPager.setCurrentItem(tabIndex, true);
        }
    }

    /**
     * Notifies all active SQLite-backed tab fragments to reload their data.
     */
    public void notifyAllTabsDataChanged() {
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment instanceof RefreshableTab) {
                ((RefreshableTab) fragment).refreshFromDatabase();
            }
        }
    }

    // ==================== Options Menu ====================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add_course) {
            CourseDialogHelper.showCourseFormDialog(
                    this,
                    dbHelper,
                    null,
                    new CourseDialogHelper.OnCoursesChangedListener() {
                        @Override
                        public void onCoursesChanged() {
                            notifyAllTabsDataChanged();
                            navigateToTab(1);
                        }
                    }
            );
            return true;
        } else if (id == R.id.action_refresh) {
            notifyAllTabsDataChanged();
            Toast.makeText(this, R.string.msg_data_refreshed, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_toggle_theme) {
            CourseDialogHelper.showAppearanceSettingsDialog(this);
            return true;
        } else if (id == R.id.action_broadcast_alert) {
            triggerInstantAlert();
            return true;
        } else if (id == R.id.action_reset_sample) {
            dbHelper.resetToSampleData();
            notifyAllTabsDataChanged();
            Toast.makeText(this, R.string.msg_sample_reset, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_profile) {
            openProfileActivity();
            return true;
        } else if (id == R.id.action_about) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.dialog_about_title)
                    .setMessage(R.string.dialog_about_message)
                    .setPositiveButton(R.string.btn_ok, null)
                    .show();
            return true;
        } else if (id == R.id.action_logout) {
            performLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ==================== Navigation Drawer ====================

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_home) {
            navigateToTab(0);
        } else if (id == R.id.nav_courses) {
            navigateToTab(1);
        } else if (id == R.id.nav_attendance) {
            navigateToTab(2);
        } else if (id == R.id.nav_results) {
            navigateToTab(3);
        } else if (id == R.id.nav_web_services) {
            startActivity(new Intent(DashboardActivity.this, WebServicesActivity.class));
        } else if (id == R.id.nav_mini_browser) {
            startActivity(new Intent(DashboardActivity.this, MiniBrowserActivity.class));
        } else if (id == R.id.nav_campus_map) {
            startActivity(new Intent(DashboardActivity.this, CampusMapActivity.class));
        } else if (id == R.id.nav_ocr_scanner) {
            startActivity(new Intent(DashboardActivity.this, OcrScannerActivity.class));
        } else if (id == R.id.nav_broadcast_alert) {
            triggerInstantAlert();
        } else if (id == R.id.nav_student_card) {
            openStudentCardActivity();
        } else if (id == R.id.nav_profile) {
            openProfileActivity();
        } else if (id == R.id.nav_toggle_theme) {
            CourseDialogHelper.showAppearanceSettingsDialog(this);
        } else if (id == R.id.nav_logout) {
            performLogout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void openStudentCardActivity() {
        Intent intent = new Intent(DashboardActivity.this, StudentCardActivity.class);
        intent.putExtra(AuthManager.EXTRA_USER_NAME, userName);
        intent.putExtra(AuthManager.EXTRA_USER_EMAIL, userEmail);
        startActivity(intent);
    }

    private void openProfileActivity() {
        Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
        intent.putExtra(AuthManager.EXTRA_USER_NAME, userName);
        intent.putExtra(AuthManager.EXTRA_USER_EMAIL, userEmail);
        startActivity(intent);
    }

    private void triggerInstantAlert() {
        NotificationHelper.showNotification(
                this,
                getString(R.string.alert_test_title),
                getString(R.string.alert_test_message)
        );
        Toast.makeText(this, R.string.msg_alert_sent, Toast.LENGTH_SHORT).show();
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void performLogout() {
        Toast.makeText(this, getString(R.string.logout_successful), Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
