package com.example.studentcardapp;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;

/**
 * MiniBrowserActivity
 * Built-in WebView Mini Browser that loads an embedded local HTML5/JS campus portal
 * (offline-capable PWA demo) and allows browsing external websites inside the app.
 */
public class MiniBrowserActivity extends AppCompatActivity {

    public static final String LOCAL_PORTAL_URL = "file:///android_asset/campus_portal.html";
    private static final String GITHUB_REPO_URL = "https://github.com/faisalmustafa837-cmyk/Student-Card-";
    private static final String WIKIPEDIA_URL = "https://en.m.wikipedia.org/wiki/Mobile_app_development";
    private static final String ANDROID_DOCS_URL = "https://developer.android.com";

    private MaterialToolbar toolbar;
    private TextInputEditText etUrl;
    private MaterialButton btnGo;
    private ProgressBar pbProgress;
    private WebView webView;
    private ImageButton btnBack;
    private ImageButton btnForward;
    private ImageButton btnRefresh;
    private ImageButton btnHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mini_browser);

        initViews();
        configureWebView();
        setupListeners();
        setupBackNavigation();

        // Load embedded offline web portal by default
        loadUrlInBrowser(LOCAL_PORTAL_URL);
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbarBrowser);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        etUrl = findViewById(R.id.etBrowserUrl);
        btnGo = findViewById(R.id.btnBrowserGo);
        pbProgress = findViewById(R.id.pbBrowserProgress);
        webView = findViewById(R.id.webViewBrowser);
        btnBack = findViewById(R.id.btnWebBack);
        btnForward = findViewById(R.id.btnWebForward);
        btnRefresh = findViewById(R.id.btnWebRefresh);
        btnHome = findViewById(R.id.btnWebHome);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return false; // Keep all navigation inside MiniBrowserActivity
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (url != null) {
                    etUrl.setText(url);
                }
                if (view.getTitle() != null && !view.getTitle().isEmpty()) {
                    toolbar.setTitle(view.getTitle());
                }
                updateNavButtons();
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    pbProgress.setVisibility(View.VISIBLE);
                    pbProgress.setProgress(newProgress);
                } else {
                    pbProgress.setVisibility(View.GONE);
                }
            }
        });
    }

    private void setupListeners() {
        btnGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateFromAddressBar();
            }
        });

        etUrl.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_GO) {
                    navigateFromAddressBar();
                    return true;
                }
                return false;
            }
        });

        Chip chipLocal = findViewById(R.id.chipLocalPortal);
        Chip chipGithub = findViewById(R.id.chipGithubRepo);
        Chip chipWiki = findViewById(R.id.chipWikipedia);
        Chip chipAndroid = findViewById(R.id.chipAndroidDocs);

        chipLocal.setOnClickListener(v -> loadUrlInBrowser(LOCAL_PORTAL_URL));
        chipGithub.setOnClickListener(v -> loadUrlInBrowser(GITHUB_REPO_URL));
        chipWiki.setOnClickListener(v -> loadUrlInBrowser(WIKIPEDIA_URL));
        chipAndroid.setOnClickListener(v -> loadUrlInBrowser(ANDROID_DOCS_URL));

        btnBack.setOnClickListener(v -> {
            if (webView.canGoBack()) {
                webView.goBack();
            }
        });
        btnForward.setOnClickListener(v -> {
            if (webView.canGoForward()) {
                webView.goForward();
            }
        });
        btnRefresh.setOnClickListener(v -> webView.reload());
        btnHome.setOnClickListener(v -> loadUrlInBrowser(LOCAL_PORTAL_URL));
    }

    private void navigateFromAddressBar() {
        String raw = etUrl.getText() != null ? etUrl.getText().toString().trim() : "";
        if (raw.isEmpty()) {
            return;
        }
        if (!raw.startsWith("http://") && !raw.startsWith("https://") && !raw.startsWith("file://")) {
            raw = "https://" + raw;
        }
        loadUrlInBrowser(raw);
    }

    private void loadUrlInBrowser(String url) {
        etUrl.setText(url);
        webView.loadUrl(url);
    }

    private void updateNavButtons() {
        btnBack.setAlpha(webView.canGoBack() ? 1.0f : 0.35f);
        btnForward.setAlpha(webView.canGoForward() ? 1.0f : 0.35f);
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }
}
