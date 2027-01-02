package com.uas.jastipgo.jastiper.activities;

import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;

import java.text.NumberFormat;
import java.util.Locale;

public class JastiperSubmitOfferActivity extends AppCompatActivity {
    private Uri selectedPhoto;
    private ImageView preview;
    private TextView remove;
    private final androidx.activity.result.ActivityResultLauncher<String> photoPicker = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedPhoto = uri;
                    preview.setImageURI(uri);
                    preview.setVisibility(android.view.View.VISIBLE);
                    remove.setVisibility(android.view.View.VISIBLE);
                }
            });

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_preview_offer);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        String product = getIntent().getStringExtra(JastiperWishlistDetailActivity.EXTRA_PRODUCT);
        ((TextView) findViewById(R.id.offerProduct)).setText(product == null ? "Produk Wishlist" : product);
        ((TextView) findViewById(R.id.offerBuyer)).setText("Buyer: Rina Pratiwi");
        EditText price = findViewById(R.id.inputProductPrice), fee = findViewById(R.id.inputServiceFee);
        TextView total = findViewById(R.id.offerTotalPreview);
        android.text.TextWatcher update = new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                long p = parse(price.getText().toString()), f = parse(fee.getText().toString());
                total.setText("Total penawaran: " + NumberFormat.getCurrencyInstance(new Locale("in", "ID")).format(p + f));
            }
            @Override public void afterTextChanged(android.text.Editable s) { }
        };
        price.addTextChangedListener(update); fee.addTextChangedListener(update);
        preview = findViewById(R.id.offerPhotoPreview);
        remove = findViewById(R.id.removePhoto);
        findViewById(R.id.choosePhoto).setOnClickListener(v -> photoPicker.launch("image/*"));
        remove.setOnClickListener(v -> {
            selectedPhoto = null;
            preview.setImageDrawable(null);
            preview.setVisibility(android.view.View.GONE);
            remove.setVisibility(android.view.View.GONE);
        });
        findViewById(R.id.sendOffer).setOnClickListener(v -> { /* UI preview only; no offer is sent or saved. */ });
    }

    private long parse(String value) {
        try { return Long.parseLong(value); } catch (NumberFormatException ignored) { return 0; }
    }
}
