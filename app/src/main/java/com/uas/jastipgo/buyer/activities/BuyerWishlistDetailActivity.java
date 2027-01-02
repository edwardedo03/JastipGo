package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.R;
import com.uas.jastipgo.adapters.BuyerWishlistOfferAdapter;

import java.util.ArrayList;

public class BuyerWishlistDetailActivity extends AppCompatActivity {
    public static final String EXTRA_PRODUCT = "wishlist_product";
    public static final String EXTRA_COUNTRY = "wishlist_country";
    public static final String EXTRA_OFFERS = "wishlist_offers";
    public static final String EXTRA_REMOVE_TITLE = "wishlist_remove_title";
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_buyer_wishlist_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        String product = getIntent().getStringExtra(EXTRA_PRODUCT);
        View deleteWishlist = findViewById(R.id.tvDeleteWishlist);
        deleteWishlist.setContentDescription("Hapus " + (product == null ? "Wishlist" : product) + " dari Wishlist");
        deleteWishlist.setOnClickListener(view -> new AlertDialog.Builder(this)
                .setTitle("Hapus Wishlist?")
                .setMessage("Hapus " + (product == null ? "Wishlist ini" : product) + " dari daftar Wishlist?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (dialog, which) -> {
                    setResult(RESULT_OK, new Intent().putExtra(EXTRA_REMOVE_TITLE, product));
                    finish();
                })
                .show());
        ((TextView) findViewById(R.id.detailProduct)).setText(product == null ? "Produk Wishlist" : product);
        ((TextView) findViewById(R.id.detailDescription)).setText("Informasi tambahan: produk edisi pilihan yang ingin dicari.");
        int count = getIntent().getIntExtra(EXTRA_OFFERS, 1);
        ArrayList<String[]> offers = new ArrayList<>();
        if (count > 0) {
            offers.add(new String[]{"Dimas Pratama", "Rp 402.600", "Rp 377.600", "Rp 25.000"});
            offers.add(new String[]{"Nadia Putri", "Rp 415.000", "Rp 390.000", "Rp 25.000"});
        }
        ((TextView) findViewById(R.id.detailOfferCount)).setText(offers.size() + " penawaran diterima");
        RecyclerView list = findViewById(R.id.recyclerWishlistOffers);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(new BuyerWishlistOfferAdapter(offers, offer -> {
            startActivity(new Intent(this, BuyerOfferDetailActivity.class)
                    .putExtra(BuyerOfferDetailActivity.EXTRA_PRODUCT, product)
                    .putExtra(BuyerOfferDetailActivity.EXTRA_JASTIPER, offer[0])
                    .putExtra(BuyerOfferDetailActivity.EXTRA_TOTAL, offer[1])
                    .putExtra(BuyerOfferDetailActivity.EXTRA_PRODUCT_PRICE, offer[2])
                    .putExtra(BuyerOfferDetailActivity.EXTRA_SERVICE_FEE, offer[3]));
        }));
        findViewById(R.id.detailEmpty).setVisibility(offers.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
