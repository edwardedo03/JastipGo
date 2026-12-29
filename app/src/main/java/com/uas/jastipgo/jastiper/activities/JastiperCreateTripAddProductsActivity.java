package com.uas.jastipgo.jastiper.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.ProductModel;
import com.uas.jastipgo.repositories.ProductRepository;

public class JastiperCreateTripAddProductsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_create_trip_add_products);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        EditText name = findViewById(R.id.etProductName);
        EditText price = findViewById(R.id.etProductPrice);
        LinearLayout products = findViewById(R.id.containerProducts);
        long tripId = getIntent().getLongExtra("EXTRA_TRIP_ID", -1);
        ProductRepository productRepository = new ProductRepository(new DatabaseHelper(this));
        findViewById(R.id.btnAddProduct).setOnClickListener(view -> {
            String productName = name.getText().toString().trim();
            String productPrice = price.getText().toString().trim();
            if (productName.isEmpty()) {
                name.setError("Nama barang wajib diisi");
                return;
            }
            if (productPrice.isEmpty()) {
                price.setError("Harga wajib diisi");
                return;
            }
            final int priceValue;
            try {
                priceValue = Integer.parseInt(productPrice.replace(".", "").replace(",", ""));
            } catch (NumberFormatException exception) {
                price.setError("Harga tidak valid");
                return;
            }
            if (tripId < 0 || productRepository.createProduct(new ProductModel(0, tripId,
                    productName, null, priceValue, 0, null, "ACTIVE")) == -1) {
                Toast.makeText(this, "Gagal menyimpan produk", Toast.LENGTH_SHORT).show();
                return;
            }

            TextView product = new TextView(this);
            product.setBackgroundResource(R.drawable.bg_rounded_18_white);
            product.setText(productName + "\nRp " + productPrice);
            product.setTextColor(0xFF383D34);
            product.setTextSize(14);
            product.setPadding(16, 14, 16, 14);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = 10;
            products.addView(product, params);
            name.setText("");
            price.setText("");
        });
        findViewById(R.id.btnFinish).setOnClickListener(view -> {
            Toast.makeText(this, "Produk tersimpan", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(
                    JastiperCreateTripAddProductsActivity.this, JastiperMainActivity.class
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}
