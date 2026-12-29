package com.uas.jastipgo.jastiper.activities;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;

public class JastiperRequestDetailActivity extends AppCompatActivity {
    public static final String EXTRA_PRODUCT_NAME = "request_product_name";
    public static final String EXTRA_BUYER_NAME = "request_buyer_name";
    public static final String EXTRA_CITY = "request_city";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_request_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(view -> finish());

        String productName = getIntent().getStringExtra(EXTRA_PRODUCT_NAME);
        String buyerName = getIntent().getStringExtra(EXTRA_BUYER_NAME);
        String city = getIntent().getStringExtra(EXTRA_CITY);
        if (productName != null) ((TextView) findViewById(R.id.tvRequestDetailProduct)).setText(productName);
        if (buyerName != null) ((TextView) findViewById(R.id.tvRequestDetailBuyer)).setText(buyerName);
        if (city != null) {
            ((TextView) findViewById(R.id.tvRequestDetailMeta)).setText("2 jam lalu · untuk Jastip " + city);
            ((TextView) findViewById(R.id.tvRequestDetailCity)).setText(city);
        }

        TextView btnOpenMaps = findViewById(R.id.btnOpenMaps);
        if (btnOpenMaps != null) {
            btnOpenMaps.setOnClickListener(view -> openMaps());
        }

        TextView btnReject = findViewById(R.id.btnReject);
        if (btnReject != null) {
            btnReject.setOnClickListener(view -> showRejectDialog());
        }

        TextView btnSendOffer = findViewById(R.id.btnSendOffer);
        if (btnSendOffer != null) {
            btnSendOffer.setOnClickListener(view -> {
                Toast.makeText(this, "Penawaran terkirim ke pembeli", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }

    private void openMaps() {
        TextView tvRequestCoordinates = findViewById(R.id.tvRequestCoordinates);
        if (tvRequestCoordinates == null) {
            return;
        }
        String coordinates = tvRequestCoordinates.getText().toString().replace(" ", "");
        Intent intent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/maps/search/?api=1&query=" + coordinates));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Tidak ada aplikasi peta", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRejectDialog() {
        new AlertDialog.Builder(this)
                .setMessage("Tolak request ini?")
                .setPositiveButton("Ya", (dialog, which) -> {
                    Toast.makeText(this, "Request ditolak", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
