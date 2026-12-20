package com.example.studentcardapp;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

/**
 * OcrScannerActivity
 * Advanced AI module integrating on-device Google ML Kit Text Recognition (OCR)
 * to extract text from Student ID cards, gallery images, or camera captures.
 */
public class OcrScannerActivity extends AppCompatActivity {

    private ImageView ivPreview;
    private ProgressBar pbLoading;
    private TextInputEditText etOcrResult;
    private TextRecognizer textRecognizer;
    private Bitmap currentBitmap;

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), new ActivityResultCallback<Uri>() {
                @Override
                public void onActivityResult(Uri uri) {
                    if (uri != null) {
                        loadBitmapFromUri(uri);
                    }
                }
            });

    private final ActivityResultLauncher<Void> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), new ActivityResultCallback<Bitmap>() {
                @Override
                public void onActivityResult(Bitmap bitmap) {
                    if (bitmap != null) {
                        currentBitmap = bitmap;
                        ivPreview.setImageBitmap(bitmap);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ocr_scanner);

        textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        initViews();
        setupListeners();

        // Pre-load a crisp sample Student ID image so OCR can be tested immediately on emulator
        loadSampleCard();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (textRecognizer != null) {
            textRecognizer.close();
        }
    }

    private void initViews() {
        MaterialToolbar toolbar = findViewById(R.id.toolbarOcr);
        toolbar.setNavigationOnClickListener(v -> finish());

        ivPreview = findViewById(R.id.ivOcrPreview);
        pbLoading = findViewById(R.id.pbOcrLoading);
        etOcrResult = findViewById(R.id.etOcrResult);
    }

    private void setupListeners() {
        MaterialButton btnSample = findViewById(R.id.btnLoadSampleCard);
        MaterialButton btnGallery = findViewById(R.id.btnPickGallery);
        MaterialButton btnCamera = findViewById(R.id.btnTakePhoto);
        MaterialButton btnRunOcr = findViewById(R.id.btnRunOcr);
        MaterialButton btnCopy = findViewById(R.id.btnCopyOcr);
        MaterialButton btnBroadcast = findViewById(R.id.btnBroadcastOcr);

        btnSample.setOnClickListener(v -> loadSampleCard());
        btnGallery.setOnClickListener(v -> galleryLauncher.launch("image/*"));
        btnCamera.setOnClickListener(v -> cameraLauncher.launch(null));
        btnRunOcr.setOnClickListener(v -> runMlKitTextRecognition());
        btnCopy.setOnClickListener(v -> copyExtractedText());
        btnBroadcast.setOnClickListener(v -> broadcastExtractedText());
    }

    private void loadSampleCard() {
        currentBitmap = createSampleStudentCardBitmap();
        ivPreview.setImageBitmap(currentBitmap);
        etOcrResult.setText("");
    }

    private void loadBitmapFromUri(Uri uri) {
        try {
            Bitmap bitmap;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.Source source = ImageDecoder.createSource(getContentResolver(), uri);
                bitmap = ImageDecoder.decodeBitmap(source);
            } else {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
            }
            currentBitmap = bitmap;
            ivPreview.setImageBitmap(bitmap);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to load selected image", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Runs Google ML Kit on-device Text Recognition against currentBitmap.
     */
    private void runMlKitTextRecognition() {
        if (currentBitmap == null) {
            Toast.makeText(this, R.string.ocr_no_text, Toast.LENGTH_SHORT).show();
            return;
        }

        pbLoading.setVisibility(View.VISIBLE);
        Toast.makeText(this, R.string.ocr_processing, Toast.LENGTH_SHORT).show();

        InputImage image = InputImage.fromBitmap(currentBitmap, 0);
        textRecognizer.process(image)
                .addOnSuccessListener(new OnSuccessListener<Text>() {
                    @Override
                    public void onSuccess(Text visionText) {
                        pbLoading.setVisibility(View.GONE);
                        String extracted = visionText.getText().trim();
                        if (extracted.isEmpty()) {
                            etOcrResult.setText("");
                            Toast.makeText(OcrScannerActivity.this, R.string.ocr_no_text, Toast.LENGTH_SHORT).show();
                        } else {
                            etOcrResult.setText(extracted);
                            int lineCount = extracted.split("\\r?\\n").length;
                            Toast.makeText(OcrScannerActivity.this,
                                    getString(R.string.ocr_success_format, lineCount),
                                    Toast.LENGTH_SHORT).show();

                            // Reuse NotificationHelper across live modules
                            NotificationHelper.showNotification(
                                    OcrScannerActivity.this,
                                    "ML Kit OCR Completed",
                                    "Extracted " + lineCount + " lines from image."
                            );
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        pbLoading.setVisibility(View.GONE);
                        Toast.makeText(OcrScannerActivity.this,
                                "OCR error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void copyExtractedText() {
        String text = etOcrResult.getText() != null ? etOcrResult.getText().toString().trim() : "";
        if (text.isEmpty()) {
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("OCR Text", text));
            Toast.makeText(this, R.string.ocr_copied, Toast.LENGTH_SHORT).show();
        }
    }

    private void broadcastExtractedText() {
        String text = etOcrResult.getText() != null ? etOcrResult.getText().toString().trim() : "";
        if (text.isEmpty()) {
            text = getString(R.string.alert_test_message);
        }
        NotificationHelper.showNotification(this, getString(R.string.ocr_scanner_title), text);
        Toast.makeText(this, R.string.msg_alert_sent, Toast.LENGTH_SHORT).show();
    }

    /**
     * Renders a crisp sample Digital Student Card bitmap for instant OCR testing on emulator.
     */
    private Bitmap createSampleStudentCardBitmap() {
        int width = 900;
        int height = 520;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);

        Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardPaint.setColor(Color.parseColor("#EFF6FF"));
        canvas.drawRoundRect(new RectF(20, 20, width - 20, height - 20), 28, 28, cardPaint);

        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(6);
        borderPaint.setColor(Color.parseColor("#1A56DB"));
        canvas.drawRoundRect(new RectF(20, 20, width - 20, height - 20), 28, 28, borderPaint);

        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.parseColor("#1E3A8A"));
        titlePaint.setTextSize(38);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("INSTITUTE OF TECHNOLOGY", 60, 95, titlePaint);

        Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subPaint.setColor(Color.parseColor("#0E9F6E"));
        subPaint.setTextSize(26);
        subPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("OFFICIAL STUDENT IDENTITY CARD", 60, 145, subPaint);

        Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bodyPaint.setColor(Color.parseColor("#0F172A"));
        bodyPaint.setTextSize(30);
        bodyPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));

        canvas.drawText("NAME: ALEX MORGAN", 60, 230, bodyPaint);
        canvas.drawText("REG ID: STU-2026-8942", 60, 290, bodyPaint);
        canvas.drawText("DEPT: COMPUTER SCIENCE & IT", 60, 350, bodyPaint);
        canvas.drawText("VALID THRU: 08/2029   BLOOD: B+", 60, 410, bodyPaint);

        return bitmap;
    }
}
