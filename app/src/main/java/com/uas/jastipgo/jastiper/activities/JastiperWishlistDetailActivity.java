package com.uas.jastipgo.jastiper.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;

public class JastiperWishlistDetailActivity extends AppCompatActivity {
    public static final String EXTRA_PRODUCT = "wishlist_product";
    public static final String EXTRA_COUNTRY = "wishlist_country";
    public static final String EXTRA_OFFERS = "wishlist_offers";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_wishlist_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        String product = getIntent().getStringExtra(EXTRA_PRODUCT);
        String country = getIntent().getStringExtra(EXTRA_COUNTRY);
        int offers = getIntent().getIntExtra(EXTRA_OFFERS, 0);
        ((TextView) findViewById(R.id.detailProduct)).setText(product == null ? "Produk Wishlist" : product);
        ((TextView) findViewById(R.id.detailBuyer)).setText("Buyer: Rina Pratiwi");
        ((TextView) findViewById(R.id.detailDescription)).setText("Referensi: " + (country == null ? "Belum tersedia" : country) + "\nInformasi tambahan dari Buyer belum tersedia.");
        ((TextView) findViewById(R.id.detailOfferCount)).setText(offers + " penawaran masuk");
        ((TextView) findViewById(R.id.detailPrimaryButton)).setOnClickListener(v -> startActivity(new Intent(this, JastiperSubmitOfferActivity.class)
                .putExtra(EXTRA_PRODUCT, product).putExtra(EXTRA_COUNTRY, country)));
    }
}
