package com.retrivo.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FieldValue;
import com.retrivo.R;
import com.retrivo.models.Item;
import com.retrivo.utils.Constants;
import com.retrivo.utils.FirebaseHelper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReportItemActivity extends AppCompatActivity {

    TextInputEditText etTitle, etDescription, etLocation;
    RadioGroup radioGroupType;
    RadioButton radioLost, radioFound;
    AutoCompleteTextView spinnerCategory;
    MaterialButton btnSubmit;
    MaterialCardView cardPickImage;
    ImageView ivPreview;
    View layoutPickPlaceholder, btnRemoveImage;

    String base64Image = null;
    Uri photoUri;
    File photoFile;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    launchCameraIntent();
                } else {
                    Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    processAndSetImage(imageUri);
                }
            });

    private final ActivityResultLauncher<Uri> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            success -> {
                if (success) {
                    processAndSetImage(photoUri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_item);

        initViews();
        setupToolbar();
        setupTypeToggle();
        setupCategorySpinner();

        cardPickImage.setOnClickListener(v -> showImageSourceDialog());

        btnRemoveImage.setOnClickListener(v -> {
            base64Image = null;
            ivPreview.setVisibility(View.GONE);
            layoutPickPlaceholder.setVisibility(View.VISIBLE);
            btnRemoveImage.setVisibility(View.GONE);
        });

        btnSubmit.setOnClickListener(v -> submitItem());
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etLocation = findViewById(R.id.etLocation);
        radioGroupType = findViewById(R.id.radioGroupType);
        radioLost = findViewById(R.id.radioLost);
        radioFound = findViewById(R.id.radioFound);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSubmit = findViewById(R.id.btnSubmit);
        cardPickImage = findViewById(R.id.cardPickImage);
        ivPreview = findViewById(R.id.ivPreview);
        layoutPickPlaceholder = findViewById(R.id.layoutPickPlaceholder);
        btnRemoveImage = findViewById(R.id.btnRemoveImage);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> handleBackAction());
    }

    private void setupTypeToggle() {
        radioGroupType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioLost) {
                radioLost.setTextColor(getColor(R.color.white));
                radioFound.setTextColor(getColor(R.color.text_sub));
            } else {
                radioFound.setTextColor(getColor(R.color.white));
                radioLost.setTextColor(getColor(R.color.text_sub));
            }
        });
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, Constants.CATEGORIES);
        spinnerCategory.setAdapter(adapter);
    }

    private void showImageSourceDialog() {
        String[] options = {"Take Photo", "Choose from Gallery", "Cancel"};
        new AlertDialog.Builder(this)
                .setTitle("Add Photo")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        checkCameraPermission();
                    } else if (which == 1) {
                        launchGallery();
                    }
                })
                .show();
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCameraIntent();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void launchCameraIntent() {
        try {
            photoFile = createImageFile();
            if (photoFile != null) {
                photoUri = FileProvider.getUriForFile(this,
                        getPackageName() + ".fileprovider",
                        photoFile);
                takePictureLauncher.launch(photoUri);
            }
        } catch (IOException ex) {
            Toast.makeText(this, "Error creating file: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    private void processAndSetImage(Uri uri) {
        if (uri == null) return;
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return;
            
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();

            if (bitmap != null) {
                Bitmap scaled = scaleBitmap(bitmap, 800);
                
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                scaled.compress(Bitmap.CompressFormat.JPEG, 80, baos);
                byte[] bytes = baos.toByteArray();
                base64Image = Base64.encodeToString(bytes, Base64.DEFAULT);

                ivPreview.setImageBitmap(scaled);
                ivPreview.setVisibility(View.VISIBLE);
                layoutPickPlaceholder.setVisibility(View.GONE);
                btnRemoveImage.setVisibility(View.VISIBLE);
            }
        } catch (IOException e) {
            Toast.makeText(this, "Failed to load image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap scaleBitmap(Bitmap bitmap, int maxSize) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        float bitmapRatio = (float) width / (float) height;
        if (bitmapRatio > 1) {
            width = maxSize;
            height = (int) (width / bitmapRatio);
        } else {
            height = maxSize;
            width = (int) (height * bitmapRatio);
        }
        return Bitmap.createScaledBitmap(bitmap, width, height, true);
    }

    @Override
    public void onBackPressed() {
        handleBackAction();
    }

    private void handleBackAction() {
        if (isAnyFieldFilled()) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_discard_title)
                    .setMessage(R.string.dialog_discard_message)
                    .setPositiveButton(R.string.btn_discard, (dialog, which) -> finish())
                    .setNegativeButton(R.string.btn_stay, null)
                    .show();
        } else {
            finish();
        }
    }

    private boolean isAnyFieldFilled() {
        return !etTitle.getText().toString().trim().isEmpty() ||
                !etDescription.getText().toString().trim().isEmpty() ||
                !etLocation.getText().toString().trim().isEmpty() ||
                base64Image != null;
    }

    private void submitItem() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String category = spinnerCategory.getText().toString();

        if (title.isEmpty() || description.isEmpty() || location.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String type = (radioGroupType.getCheckedRadioButtonId() == R.id.radioLost)
                ? Constants.TYPE_LOST : Constants.TYPE_FOUND;

        btnSubmit.setEnabled(false);
        String uid = FirebaseHelper.getCurrentUserId();

        FirebaseHelper.getFirestore()
                .collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    String name = doc.getString("name");
                    String itemId = FirebaseHelper.getFirestore()
                            .collection(Constants.COLLECTION_ITEMS).document().getId();

                    Item item = new Item(itemId, title, description, location,
                            category, type, Constants.STATUS_ACTIVE,
                            uid, name, base64Image, System.currentTimeMillis());

                    FirebaseHelper.getFirestore()
                            .collection(Constants.COLLECTION_ITEMS)
                            .document(itemId)
                            .set(item)
                            .addOnSuccessListener(unused -> {
                                FirebaseHelper.getFirestore()
                                        .collection(Constants.COLLECTION_USERS)
                                        .document(uid)
                                        .update("itemsPosted", FieldValue.increment(1));
                                Toast.makeText(this, "Item posted successfully!", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                btnSubmit.setEnabled(true);
                            });
                });
    }
}
