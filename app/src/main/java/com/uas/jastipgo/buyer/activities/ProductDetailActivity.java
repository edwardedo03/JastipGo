package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.NumberFormat;
import java.util.Locale;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;

public class ProductDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_product_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ((TextView) findViewById(R.id.textView81)).setText(getIntent().getStringExtra("product_title"));
        ((TextView) findViewById(R.id.textView91)).setText(NumberFormat.getIntegerInstance(new Locale("id", "ID"))
                .format(getIntent().getIntExtra("product_price", 0)));
        ((TextView) findViewById(R.id.textView85)).setText("");
        ((TextView) findViewById(R.id.textView55)).setText("");

        ImageView btnBack = findViewById(R.id.imageView18);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        ImageView btnCart = findViewById(R.id.imageView20);
        if (btnCart != null) {
            btnCart.setOnClickListener(v -> {
                Intent intent = new Intent(ProductDetailActivity.this, CartActivity.class);
                startActivity(intent);
            });
        }

        TextView btnAddToCart = findViewById(R.id.btnReqBarang);
        if (btnAddToCart != null) {
            btnAddToCart.setOnClickListener(v -> {
                Toast.makeText(this, "Ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ProductDetailActivity.this, CartActivity.class);
                startActivity(intent);
            });
        }

        TextView btnBuyNow = findViewById(R.id.textView79);
        if (btnBuyNow != null) {
            btnBuyNow.setOnClickListener(v -> {
                Intent intent = new Intent(ProductDetailActivity.this, CheckoutActivity.class);
                startActivity(intent);
            });
        }
    }
}
