package com.uas.jastipgo.buyer.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;

public class RequestBarangActivity extends AppCompatActivity {

    private static final String[] CITIES = {"Seoul", "Tokyo"};
    private TextView selectedLocation;
    private TextView selectedCoordinates;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_request_barang);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        ImageView productPhoto = findViewById(R.id.ivProductPhoto);
        TextView photoPrompt = findViewById(R.id.tvPhotoPrompt);
        ActivityResultLauncher<String> imagePicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(), uri -> {
                    if (uri != null) {
                        productPhoto.setPadding(0, 0, 0, 0);
                        productPhoto.setImageURI(uri);
                        photoPrompt.setVisibility(View.GONE);
                    }
                });
        findViewById(R.id.btnSelectPhoto).setOnClickListener(v -> imagePicker.launch("image/*"));

        selectedLocation = findViewById(R.id.tvSelectedLocation);
        selectedCoordinates = findViewById(R.id.tvSelectedCoordinates);
        findViewById(R.id.btnChooseLocation).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Pilih kota")
                        .setItems(CITIES, (dialog, which) -> selectLocation(which))
                        .show());
        selectLocation(0);

        EditText productName = findViewById(R.id.etProductName);
        findViewById(R.id.btnSendRequest).setOnClickListener(v -> {
            if (productName.getText().toString().trim().isEmpty()) {
                productName.setError("Nama barang wajib diisi");
                productName.requestFocus();
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("Request simulasi")
                    .setMessage("Form sudah siap, tetapi pengiriman request belum terhubung.")
                    .setPositiveButton("Tutup", null)
                    .show();
        });
    }

    private void selectLocation(int position) {
        if (position == 0) {
            selectedLocation.setText("Gangnam-gu, Seoul");
            selectedCoordinates.setText("37.5112, 127.0590 · peta pratinjau");
        } else {
            selectedLocation.setText("Shibuya, Tokyo");
            selectedCoordinates.setText("35.6580, 139.7016 · peta pratinjau");
        }
    }
}
