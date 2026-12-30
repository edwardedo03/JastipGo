package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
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
import com.uas.jastipgo.repositories.CartRepository;
import com.uas.jastipgo.repositories.ProductRepository;
import com.uas.jastipgo.repositories.TripRepository;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.SessionManager;

import java.io.File;
import java.text.NumberFormat;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {
    private ProductModel product;
    private SessionManager session;
    private int quantity = 1;
    private TextView quantityView;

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
        session = new SessionManager(this);
        long productId = getIntent().getLongExtra("product_id", -1);
        product = new ProductRepository(new DatabaseHelper(this)).getProductById(productId);
        if (product == null) {
            Toast.makeText(this, "Produk tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        TripModel trip = new TripRepository(new DatabaseHelper(this)).getTripByIdForJastiper(product.getTripId());
        if (trip == null || !CurrencyUtils.isSupportedCurrency(trip.getCurrencyCode())) {
            Toast.makeText(this, "Mata uang produk tidak tersedia", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        ((TextView) findViewById(R.id.textView81)).setText(product.getProductName());
        ((TextView) findViewById(R.id.textView91)).setText(NumberFormat.getIntegerInstance(new Locale("id", "ID"))
                .format(product.getPrice()));
        ((TextView) findViewById(R.id.textView90)).setText(CurrencyUtils.getCurrencySymbol(trip.getCurrencyCode()));
        ((TextView) findViewById(R.id.textView85)).setText(product.getDescription() == null ? "" : product.getDescription());
        ((TextView) findViewById(R.id.textView55)).setText("");
        ((TextView) findViewById(R.id.tvProductStock)).setText("Stok tersedia: " + product.getStock());
        ImageView productImage = findViewById(R.id.imageView22);
        File image = LocalImageStorage.file(this, product.getImagePath());
        if (image != null && image.isFile()) productImage.setImageURI(Uri.fromFile(image));
        else productImage.setImageResource(R.drawable.ic_launcher_background);

        quantityView = findViewById(R.id.textView105);
        quantity = product.getStock() > 0 ? 1 : 0;
        updateQuantityView();
        findViewById(R.id.textView104).setOnClickListener(v -> {
            if (quantity > 1) quantity--;
            updateQuantityView();
        });
        findViewById(R.id.textView106).setOnClickListener(v -> {
            if (quantity < product.getStock()) quantity++;
            else Toast.makeText(this, "Jumlah sudah mencapai stok tersedia", Toast.LENGTH_SHORT).show();
            updateQuantityView();
        });
        findViewById(R.id.imageView18).setOnClickListener(v -> finish());
        findViewById(R.id.imageView20).setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class)));
        findViewById(R.id.btnReqBarang).setOnClickListener(v -> addToCart(true));
        findViewById(R.id.textView79).setOnClickListener(v -> addToCart(true));
    }

    private void updateQuantityView() {
        quantityView.setText(String.valueOf(quantity));
    }

    private void addToCart(boolean openCart) {
        if (!session.isLoggedIn() || !session.isBuyer()) {
            Toast.makeText(this, "Login sebagai buyer untuk menggunakan keranjang", Toast.LENGTH_SHORT).show();
            return;
        }
        if (quantity <= 0) {
            Toast.makeText(this, "Stok produk sedang habis", Toast.LENGTH_SHORT).show();
            return;
        }
        CartRepository.AddResult result = new CartRepository(new DatabaseHelper(this))
                .addToCart(session.getUserId(), product.getId(), quantity);
        if (result != CartRepository.AddResult.ADDED) {
            String message;
            switch (result) {
                case INVALID_QUANTITY: message = "Jumlah produk tidak valid"; break;
                case INSUFFICIENT_STOCK: message = "Stok tidak mencukupi"; break;
                case PRODUCT_UNAVAILABLE: message = "Produk tidak tersedia atau trip sudah ditutup"; break;
                default: message = "Produk gagal ditambahkan. Coba lagi.";
            }
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
        if (openCart) startActivity(new Intent(this, CartActivity.class));
    }
}
