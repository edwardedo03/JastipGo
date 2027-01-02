package com.uas.jastipgo.buyer.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;

public class BuyerOfferDetailActivity extends AppCompatActivity {
    public static final String EXTRA_PRODUCT = "offer_product";
    public static final String EXTRA_JASTIPER = "offer_jastiper";
    public static final String EXTRA_TOTAL = "offer_total";
    public static final String EXTRA_PRODUCT_PRICE = "offer_product_price";
    public static final String EXTRA_SERVICE_FEE = "offer_service_fee";
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_buyer_offer_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.detailProduct)).setText(getIntent().getStringExtra(EXTRA_PRODUCT));
        String jastiper = getIntent().getStringExtra(EXTRA_JASTIPER);
        String total = getIntent().getStringExtra(EXTRA_TOTAL);
        String productPrice = getIntent().getStringExtra(EXTRA_PRODUCT_PRICE);
        String serviceFee = getIntent().getStringExtra(EXTRA_SERVICE_FEE);
        ((TextView) findViewById(R.id.detailBuyer)).setText((jastiper == null ? "Dimas Pratama" : jastiper) + " · Jastiper");
        ((TextView) findViewById(R.id.offerJastiper)).setText(jastiper == null ? "Dimas Pratama" : jastiper);
        ((TextView) findViewById(R.id.offerProductPrice)).setText(productPrice == null ? "Rp 377.600" : productPrice);
        ((TextView) findViewById(R.id.offerFee)).setText(serviceFee == null ? "Rp 25.000" : serviceFee);
        ((TextView) findViewById(R.id.offerTotal)).setText(total == null ? "Rp 402.600" : total);
    }
}
