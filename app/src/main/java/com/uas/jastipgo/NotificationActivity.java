package com.uas.jastipgo;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;

import com.uas.jastipgo.buyer.activities.BuyerOfferDetailActivity;

public class NotificationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_notifications);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        findViewById(R.id.notificationWishlist).setOnClickListener(view -> startActivity(
                new Intent(this, BuyerOfferDetailActivity.class)
                        .putExtra(BuyerOfferDetailActivity.EXTRA_PRODUCT, "Kaos Band Edisi Tour Tokyo")));
    }
}
