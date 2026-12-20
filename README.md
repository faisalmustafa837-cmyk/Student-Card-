# StudentCardApp - Campus Portal, Web Services, WebView & AI OCR

An Android application (Java + XML) built progressively across **Assignments 2, 3, and 4**, combining local authentication, a digital student ID card, SQLite + ContentProvider offline persistence, REST Web Services (with a Postman collection), an embedded WebView Mini Browser, an interactive Campus Map, reusable status-bar Notifications, and on-device **Google ML Kit OCR** text extraction.

---

## 🚀 Task 4 — Newly Implemented Components (Required + Optional)

### 1. Offline Support & Internal ContentProvider (`SQLite` + `SharedPreferences` + Sync)
- **[`StudentContentProvider`](app/src/main/java/com/example/studentcardapp/StudentContentProvider.java)** (`content://com.example.studentcardapp.provider`): Exposes both `courses` and `notices` SQLite tables (`StudentPortalDbHelper`, DB v2) through standard `ContentResolver` `query/insert/update/delete` APIs.
- **[`SyncPreferences`](app/src/main/java/com/example/studentcardapp/SyncPreferences.java)**: Stores sync timestamps, online/offline status, and latest JSON response previews in `SharedPreferences`.
- When offline, `WebServicesActivity` automatically falls back to reading cached notices from `StudentContentProvider` (SQLite) without crashing.

### 2. Web Services + Postman API Testing
- **[`CampusApiClient`](app/src/main/java/com/example/studentcardapp/CampusApiClient.java)** & **[`WebServicesActivity`](app/src/main/java/com/example/studentcardapp/WebServicesActivity.java)**:
  - Performs background **HTTP `GET`** (`https://jsonplaceholder.typicode.com/posts?_limit=8`) to sync remote notices into SQLite via `StudentContentProvider`.
  - Performs **HTTP `POST`** (`https://jsonplaceholder.typicode.com/posts`) with JSON payload (`title`, `body`, `userId`) and displays the raw JSON server response preview.
- **Postman Collection Included**:
  - Import [`postman/StudentCardApp_API.postman_collection.json`](postman/StudentCardApp_API.postman_collection.json) directly into **Postman** to test all `GET` and `POST` endpoints alongside the mobile app.

### 3. Mini Browser & Embedded Web Project (`WebView`)
- **[`MiniBrowserActivity`](app/src/main/java/com/example/studentcardapp/MiniBrowserActivity.java)**: Full mini browser with URL bar, Go button, progress bar (`WebChromeClient`), in-app navigation (`WebViewClient`), quick-bookmark chips, and Back/Forward/Refresh/Home controls.
- **Embedded Local HTML5/CSS/JS Portal**: Loads [`app/src/main/assets/campus_portal.html`](app/src/main/assets/campus_portal.html) (`file:///android_asset/campus_portal.html`) offline by default, complete with an interactive JavaScript GPA estimator.

### 4. Interactive Campus Map (Optional)
- **[`CampusMapActivity`](app/src/main/java/com/example/studentcardapp/CampusMapActivity.java)** + [`app/src/main/assets/campus_map.html`](app/src/main/assets/campus_map.html): Interactive OpenStreetMap (Leaflet) view with campus building chips (*Main Campus*, *CS & IT Dept*, *Central Library*, *AI & Mobile Lab*) and an automatic offline SVG blueprint fallback.

### 5. Reusable In-App Alerts & Device Notifications (Optional)
- **[`NotificationHelper`](app/src/main/java/com/example/studentcardapp/NotificationHelper.java)**: Provides a single reusable static method `NotificationHelper.showNotification(context, title, message)` with Android 8+ `NotificationChannel` and Android 13+ `POST_NOTIFICATIONS` support.
- Reused across live modules: **Web Sync**, **Course Add/Edit**, **ML Kit OCR**, and **Send Instant Alert** in the Drawer & Options Menu.

### 6. AI Integration — Google ML Kit OCR (Advanced & Optional)
- **[`OcrScannerActivity`](app/src/main/java/com/example/studentcardapp/OcrScannerActivity.java)**: Integrates `com.google.mlkit:text-recognition:16.0.1` for on-device image-to-text extraction.
- Supports loading a built-in **Sample ID Card** bitmap (instant testing on emulator), picking an image from **Gallery**, or capturing with **Camera**, then extracting, copying, or broadcasting the text.

---

## 📱 Preserved Assignment 2 & 3 Features
- **Authentication & Identity**: `SplashActivity`, `LoginActivity`, `RegisterActivity`, `ForgotPasswordActivity`, `ResetPasswordActivity`, `ProfileActivity`, `StudentCardActivity`, Light/Dark theme, and Urdu strings (`values-ur`).
- **Adapters, Menus & Navigation**: `DashboardActivity` (`DrawerLayout` + `NavigationView` + `MaterialToolbar` Options Menu + `TabLayout` + `ViewPager2`), `CourseAdapter` (`RecyclerView` + Popup & Context Menus), `AttendanceAdapter` (`ListView` + Context Menu), and `ResultsFragment` (default `ArrayAdapter`).

---

## 🔑 Demo Credentials
- **Email:** `student@example.com`
- **Password:** `Pass@1234`

---

## 🛠️ How to Run & Test
1. Open `StudentCardApp` in **Android Studio** and let Gradle sync (downloads `com.google.mlkit:text-recognition:16.0.1`).
2. Build and run unit tests:
   ```powershell
   ./gradlew assembleDebug
   ./gradlew test
   ```
3. To test API endpoints in **Postman**, open Postman → **Import** → select `postman/StudentCardApp_API.postman_collection.json` → click **Send** on `GET Campus Notices` and `POST Create Campus Notice`.
