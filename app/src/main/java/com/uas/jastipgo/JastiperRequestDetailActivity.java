package com.uas.jastipgo;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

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
    }
}
