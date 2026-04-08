package com.retrivo.activities;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.retrivo.R;
import com.retrivo.utils.Constants;

public class FullScreenImageActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_screen_image);

        ImageView ivFullScreenImage = findViewById(R.id.ivFullScreenImage);
        ImageButton btnClose = findViewById(R.id.btnClose);

        String imageBase64 = getIntent().getStringExtra("image_base64");
        if (imageBase64 != null && !imageBase64.isEmpty()) {
            try {
                byte[] bytes = Base64.decode(imageBase64, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                ivFullScreenImage.setImageBitmap(bitmap);
            } catch (Exception e) {
                ivFullScreenImage.setImageResource(R.drawable.ic_launcher_background);
            }
        }

        btnClose.setOnClickListener(v -> finish());
    }
}
