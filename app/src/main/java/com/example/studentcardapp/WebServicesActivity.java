package com.example.studentcardapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

/**
 * WebServicesActivity
 * Demonstrates REST Web Services (HTTP GET & POST), Postman-compatible endpoints,
 * SharedPreferences sync metadata, and offline SQLite caching via StudentContentProvider.
 */
public class WebServicesActivity extends AppCompatActivity {

    private TextView tvSyncStatusBadge;
    private TextView tvJsonPreview;
    private ProgressBar pbSyncLoading;
    private MaterialButton btnSyncApi;
    private MaterialButton btnPostNotice;
    private RecyclerView rvNotices;
    private NoticeAdapter noticeAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_services);

        initViews();
        loadCachedData();
        setupListeners();
    }

    private void initViews() {
        MaterialToolbar toolbar = findViewById(R.id.toolbarWebServices);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        tvSyncStatusBadge = findViewById(R.id.tvSyncStatusBadge);
        tvJsonPreview = findViewById(R.id.tvJsonPreview);
        pbSyncLoading = findViewById(R.id.pbSyncLoading);
        btnSyncApi = findViewById(R.id.btnSyncApi);
        btnPostNotice = findViewById(R.id.btnPostNotice);
        rvNotices = findViewById(R.id.rvNotices);

        noticeAdapter = new NoticeAdapter();
        rvNotices.setLayoutManager(new LinearLayoutManager(this));
        rvNotices.setAdapter(noticeAdapter);
    }

    /**
     * Loads offline cached notices immediately from StudentContentProvider (SQLite)
     * and sync metadata from SharedPreferences.
     */
    private void loadCachedData() {
        List<Notice> cached = CampusApiClient.loadCachedNotices(this);
        noticeAdapter.submitList(cached);
        updateSyncBanner(cached.size());

        String lastJson = SyncPreferences.getLastRawJson(this);
        if (lastJson.isEmpty()) {
            tvJsonPreview.setText("{\"source\":\"StudentContentProvider (SQLite)\",\"cachedItems\":" + cached.size() + "}");
        } else {
            tvJsonPreview.setText(lastJson);
        }
    }

    private void updateSyncBanner(int count) {
        String status = SyncPreferences.getSyncStatus(this);
        String time = SyncPreferences.getLastSyncTime(this);
        tvSyncStatusBadge.setText(status + " (" + count + " records) • " + time);
    }

    private void setupListeners() {
        btnSyncApi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                syncFromWebService();
            }
        });

        btnPostNotice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPostNoticeDialog();
            }
        });
    }

    private void syncFromWebService() {
        pbSyncLoading.setVisibility(View.VISIBLE);
        btnSyncApi.setEnabled(false);

        CampusApiClient.fetchAndSyncNotices(this, new CampusApiClient.SyncCallback() {
            @Override
            public void onComplete(boolean isOnlineSync, List<Notice> notices, String rawJson, String message) {
                pbSyncLoading.setVisibility(View.GONE);
                btnSyncApi.setEnabled(true);
                noticeAdapter.submitList(notices);
                tvJsonPreview.setText(rawJson);
                updateSyncBanner(notices.size());
                Toast.makeText(WebServicesActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showPostNoticeDialog() {
        View formView = LayoutInflater.from(this).inflate(R.layout.dialog_post_notice, null);
        TextInputEditText etTitle = formView.findViewById(R.id.etPostNoticeTitle);
        TextInputEditText etBody = formView.findViewById(R.id.etPostNoticeBody);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_post_notice_title)
                .setView(formView)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_save, null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
                String body = etBody.getText() != null ? etBody.getText().toString().trim() : "";

                if (title.isEmpty() || body.isEmpty()) {
                    Toast.makeText(WebServicesActivity.this, R.string.error_notice_fields, Toast.LENGTH_SHORT).show();
                    return;
                }

                dialog.dismiss();
                pbSyncLoading.setVisibility(View.VISIBLE);

                CampusApiClient.postNotice(WebServicesActivity.this, title, body, new CampusApiClient.PostCallback() {
                    @Override
                    public void onComplete(boolean sentToServer, String rawJsonResponse, String message) {
                        pbSyncLoading.setVisibility(View.GONE);
                        tvJsonPreview.setText(rawJsonResponse);
                        List<Notice> refreshed = CampusApiClient.loadCachedNotices(WebServicesActivity.this);
                        noticeAdapter.submitList(refreshed);
                        updateSyncBanner(refreshed.size());
                        Toast.makeText(WebServicesActivity.this, message, Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }
}
