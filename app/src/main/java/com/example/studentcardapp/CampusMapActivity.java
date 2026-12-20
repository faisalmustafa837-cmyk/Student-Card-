package com.example.studentcardapp;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

/**
 * CampusMapActivity
 * Optional Map integration displaying campus landmarks via interactive OpenStreetMap
 * (Leaflet) with automatic offline campus blueprint fallback.
 */
public class CampusMapActivity extends AppCompatActivity {

    private WebView webViewMap;
    private TextView tvSelectedTitle;
    private TextView tvSelectedDetails;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_campus_map);

        MaterialToolbar toolbar = findViewById(R.id.toolbarMap);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        webViewMap = findViewById(R.id.webViewMap);
        tvSelectedTitle = findViewById(R.id.tvMapSelectedTitle);
        tvSelectedDetails = findViewById(R.id.tvMapSelectedDetails);

        WebSettings settings = webViewMap.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        webViewMap.setWebViewClient(new WebViewClient());
        webViewMap.loadUrl("file:///android_asset/campus_map.html");

        findViewById(R.id.chipMapMain).setOnClickListener(v ->
                focusBuilding("main", getString(R.string.chip_main_campus),
                        "Lat: 33.6518, Lng: 73.1566 • Admin Block & ID Verification Desk"));

        findViewById(R.id.chipMapCs).setOnClickListener(v ->
                focusBuilding("cs", getString(R.string.chip_cs_dept),
                        "Lat: 33.6526, Lng: 73.1579 • CS & IT Faculty Offices & Lecture Halls"));

        findViewById(R.id.chipMapLibrary).setOnClickListener(v ->
                focusBuilding("lib", getString(R.string.chip_library),
                        "Lat: 33.6509, Lng: 73.1558 • Digital Archive & Smart Card Entry"));

        findViewById(R.id.chipMapLab).setOnClickListener(v ->
                focusBuilding("lab", getString(R.string.chip_innovation_lab),
                        "Lat: 33.6514, Lng: 73.1586 • Mobile App & Google ML Kit Research Lab"));
    }

    private void focusBuilding(String key, String title, String details) {
        tvSelectedTitle.setText(title);
        tvSelectedDetails.setText(details);
        webViewMap.evaluateJavascript("focusLandmark('" + key + "')", null);
    }
}
