package com.uas.jastipgo.jastiper.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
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

import com.uas.jastipgo.R;

import java.text.NumberFormat;
import java.util.Locale;

public class JastiperWishlistDetailActivity extends AppCompatActivity {
    public static final String EXTRA_PRODUCT = "wishlist_product";
    public static final String EXTRA_COUNTRY = "wishlist_country";
    public static final String EXTRA_OFFERS = "wishlist_offers";
    private ImageView offerPhotoPreview;
    private TextView removePhoto;
    private EditText productPrice;
    private EditText serviceFee;
    private TextView offerTotalPreview;
    private final ActivityResultLauncher<String> photoPicker = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    offerPhotoPreview.setImageURI(uri);
                    offerPhotoPreview.setVisibility(View.VISIBLE);
                    removePhoto.setVisibility(View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle state) {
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
        ((TextView) findViewById(R.id.detailProduct)).setText(product == null ? "Produk Wishlist" : product);
        ((TextView) findViewById(R.id.detailBuyer)).setText("Rina Pratiwi");
        ((TextView) findViewById(R.id.detailDescription)).setText("Informasi tambahan dari Buyer belum tersedia.");
        ((TextView) findViewById(R.id.detailCountry)).setText(country == null ? "Negara belum tersedia" : country);
        int offers = getIntent().getIntExtra(EXTRA_OFFERS, 0);

        productPrice = findViewById(R.id.inputProductPrice);
        serviceFee = findViewById(R.id.inputServiceFee);
        offerTotalPreview = findViewById(R.id.offerTotalPreview);
        TextWatcher updateTotal = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updateOfferTotal(); }
            @Override public void afterTextChanged(Editable s) { }
        };
        productPrice.addTextChangedListener(updateTotal);
        serviceFee.addTextChangedListener(updateTotal);

        offerPhotoPreview = findViewById(R.id.offerPhotoPreview);
        removePhoto = findViewById(R.id.removePhoto);
        findViewById(R.id.choosePhoto).setOnClickListener(v -> photoPicker.launch("image/*"));
        removePhoto.setContentDescription("Hapus foto produk yang dipilih");
        removePhoto.setOnClickListener(v -> {
            offerPhotoPreview.setImageDrawable(null);
            offerPhotoPreview.setVisibility(View.GONE);
            removePhoto.setVisibility(View.GONE);
        });
        findViewById(R.id.detailPrimaryButton).setOnClickListener(v ->
                Toast.makeText(this, "Pengiriman penawaran belum tersedia", Toast.LENGTH_SHORT).show());
    }

    private void updateOfferTotal() {
        long total = amount(productPrice.getText().toString()) + amount(serviceFee.getText().toString());
        String formatted = NumberFormat.getNumberInstance(new Locale("id", "ID")).format(total);
        offerTotalPreview.setText("Total penawaran: Rp " + formatted);
    }

    private long amount(String value) {
        try { return Long.parseLong(value); } catch (NumberFormatException ignored) { return 0; }
    }
}
