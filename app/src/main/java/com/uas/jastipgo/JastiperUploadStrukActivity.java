package com.uas.jastipgo;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class JastiperUploadStrukActivity extends AppCompatActivity {

    private Uri strukPhotoUri;

    private final ActivityResultLauncher<String> imagePicker = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    showStrukPhoto(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_upload_struk);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        showOrderData();

        TextView btnGantiFoto = findViewById(R.id.btnGantiFoto);
        if (btnGantiFoto != null) {
            btnGantiFoto.setOnClickListener(v -> imagePicker.launch("image/*"));
        }

        TextView btnSimpanKirim = findViewById(R.id.btnSimpanKirim);
        if (btnSimpanKirim != null) {
            btnSimpanKirim.setOnClickListener(v -> sendStruk());
        }
    }

    private void showOrderData() {
        Intent data = getIntent();
        String number = data.getStringExtra("order_number");
        String customer = data.getStringExtra("order_customer");
        String summary = data.getStringExtra("order_summary");
        String total = data.getStringExtra("order_total");

        // Tanpa extra, teks bawaan dari layout dibiarkan
        TextView tvKodeOrderan = findViewById(R.id.tvKodeOrderan);
        if (tvKodeOrderan != null && number != null) {
            tvKodeOrderan.setText(number);
        }
        TextView tvDetailOrderan = findViewById(R.id.tvDetailOrderan);
        if (tvDetailOrderan != null && customer != null && summary != null && total != null) {
            tvDetailOrderan.setText(customer + " • " + summary + " • Rp " + total);
        }
    }

    private void showStrukPhoto(Uri uri) {
        strukPhotoUri = uri;
        ImageView ivStrukPhoto = findViewById(R.id.ivStrukPhoto);
        if (ivStrukPhoto != null) {
            ivStrukPhoto.setImageURI(uri);
            ivStrukPhoto.setVisibility(View.VISIBLE);
        }
        TextView tvStatusFotoUploaded = findViewById(R.id.tvStatusFotoUploaded);
        if (tvStatusFotoUploaded != null) {
            tvStatusFotoUploaded.setText("Foto struk terunggah");
        }
    }

    private void sendStruk() {
        if (strukPhotoUri == null) {
            Toast.makeText(this, "Pilih foto struk terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Struk terkirim", Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }
}