# StudentCardApp - Campus Portal & Digital Student ID

An Android application (Java + XML) built progressively across **Assignment 2** and **Assignment 3**, featuring simulated authentication, a digital student identity card, SQLite data persistence, custom & default adapters, Navigation Drawer, TabLayout + ViewPager2 navigation, and Options, Context, and Popup menus.

---

## 📱 Assignment 3 — Newly Implemented Features

### 1. Data Source Integration (SQLite Database)
- Implemented `StudentPortalDbHelper` (`extends SQLiteOpenHelper`) storing enrolled courses, instructors, credit hours, attendance percentages, letter grades, and pinned status in `student_portal.db`.
- Automatically seeds 6 realistic university courses on first launch and supports full **CRUD** operations (`insertCourse`, `getAllCourses`, `updateCourse`, `deleteCourse`, `toggleFavorite`, `updateAttendance`, `resetToSampleData`).

### 2. Adapters & UI Data Components
- **Custom `RecyclerView.Adapter` (`CourseAdapter`)** in `CoursesFragment`: Displays `MaterialCardView` items backed by SQLite with course code badges, pinned star indicators, instructor names, attendance highlights, grade labels, and a 3-dot overflow button.
- **Custom `ArrayAdapter<Course>` (`AttendanceAdapter`)** in `AttendanceFragment`: Displays `ListView` items with a dynamic `ProgressBar` and eligibility status (`Eligible ≥75%` vs `Low Attendance`).
- **Default `ArrayAdapter<String>`** in `ResultsFragment`: Displays formatted semester transcript rows in a `ListView` alongside a credit-weighted CGPA summary card.

### 3. Menus (Options, Context & Popup)
- **Options Menu (`menu_dashboard_options.xml`)**: Attached to `MaterialToolbar` in `DashboardActivity` with *Add Course*, *Refresh Data*, *Toggle Theme*, *Reset Sample Data*, *My Profile*, *About Portal*, and *Logout*.
- **Context Menu (`menu_course_context.xml` & `menu_attendance_context.xml`)**:
  - Long-press any course card in the **Courses** tab to *Edit Course*, *Pin / Unpin Course*, or *Delete Course*.
  - Long-press any course row in the **Attendance** tab (`registerForContextMenu`) to *Mark Present (+2%)*, *Mark Absent (-3%)*, or *View Details*.
- **Popup Menu (`menu_course_popup.xml`)**: Tap the `⋮` overflow button on any course card in the **Courses** tab to *View Details*, *Pin / Unpin Course*, *Edit Course*, or *Delete Course*.

### 4. Navigation Drawer & Tab Navigation
- **Navigation Drawer (`DrawerLayout` + `NavigationView` + `ActionBarDrawerToggle`)**: Side drawer with student header (`nav_header_dashboard.xml`) and shortcuts to all 4 tabs, *Digital Student Card*, *Student Profile*, *Switch Light / Dark Mode*, and *Logout*.
- **Tab Navigation (`TabLayout` + `ViewPager2` + `DashboardPagerAdapter`)**: 4 tabs synchronized with the Navigation Drawer:
  1. **Home** (`DashboardHomeFragment`) — preserves the Assignment 2 welcome banner and 2-column `GridLayout` module cards.
  2. **Courses** (`CoursesFragment`) — SQLite-backed `RecyclerView` with FAB, Popup Menu, and Context Menu.
  3. **Attendance** (`AttendanceFragment`) — SQLite-backed `ListView` with custom `AttendanceAdapter` and Context Menu.
  4. **Results** (`ResultsFragment`) — SQLite-backed `ListView` with default `ArrayAdapter` and CGPA summary.

---

## 🧭 Navigation Flow

```
SplashActivity (Launcher, ~2s auto-delay)
       │
       ▼
  LoginActivity ────────────► RegisterActivity
       │        ◄──────────── (Success / Back)
       │
       ├────────────────────► ForgotPasswordActivity
       │                      │ (Valid email)
       │                      ▼
       │                    ResetPasswordActivity
       │        ◄──────────── (Success / Back)
       │
       ▼ (Valid Credentials)
DashboardActivity (DrawerLayout + MaterialToolbar Options Menu + TabLayout/ViewPager2)
       ├── Tab 0: Home (2-col GridLayout) ──► Tabs 1–3 / StudentCard / Profile / Settings
       ├── Tab 1: Courses (RecyclerView + CourseAdapter + SQLite + Popup & Context Menus)
       ├── Tab 2: Attendance (ListView + AttendanceAdapter + SQLite + Context Menu)
       ├── Tab 3: Results (ListView + ArrayAdapter + SQLite + CGPA Summary)
       │
       ├──► StudentCardActivity (via Home Card or Navigation Drawer)
       ├──► ProfileActivity (via Home Card, Options Menu, or Navigation Drawer)
       │         └──► LoginActivity (Logout; clears back stack)
       └──► LoginActivity (Drawer / Options Logout; clears back stack)
```

---

## 🔑 Demo Credentials

| Field | Demo Credential |
|---|---|
| **Email** | `student@example.com` |
| **Password** | `Pass@1234` |
| **Default Student Name** | Alex Morgan |
| **Default Registration ID** | STU-2026-8942 |

New accounts created in `RegisterActivity` and password updates in `ResetPasswordActivity` are persisted locally via `SharedPreferences`.

---

## 🚀 How to Run the Project

1. Open `StudentCardApp` in **Android Studio**.
2. Wait for Gradle sync to complete.
3. Run on an Android Emulator or physical device (API 24+):
   ```powershell
   ./gradlew assembleDebug
   ./gradlew test
   ```
4. Sign in with `student@example.com` / `Pass@1234` to explore the Dashboard tabs, Navigation Drawer, Options/Context/Popup menus, SQLite CRUD operations, Profile, and Digital Student Card in both **Light** and **Dark** modes.
