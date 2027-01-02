package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.R;
import com.uas.jastipgo.adapters.WishlistDetailAdapter;
import com.uas.jastipgo.models.WishlistModel;

import java.util.ArrayList;

public class WishlistActivity extends AppCompatActivity {

    private WishlistDetailAdapter adapter;
    private ArrayList<WishlistModel> wishlist;
    private TextView empty;
    private final ActivityResultLauncher<Intent> detailLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String title = result.getData().getStringExtra(BuyerWishlistDetailActivity.EXTRA_REMOVE_TITLE);
                    if (title != null) {
                        for (int i = 0; i < wishlist.size(); i++) {
                            if (title.equals(wishlist.get(i).getTitle())) {
                                wishlist.remove(i);
                                break;
                            }
                        }
                        adapter.setItems(wishlist);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_wishlist);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        wishlist = new ArrayList<>();

        wishlist.add(new WishlistModel("Sepatu", "Indonesia", 4));

        findViewById(R.id.btnBack).setOnClickListener(view -> finish());

        RecyclerView rvWishlistDetail = findViewById(R.id.rvWishlistDetail);

        rvWishlistDetail.setLayoutManager(new LinearLayoutManager(this));

        empty = findViewById(R.id.tvEmptyWishlist);

        adapter = new WishlistDetailAdapter(wishlist, empty, item -> detailLauncher.launch(
                new Intent(this, BuyerWishlistDetailActivity.class)
                        .putExtra(BuyerWishlistDetailActivity.EXTRA_PRODUCT, item.getTitle())
                        .putExtra(BuyerWishlistDetailActivity.EXTRA_COUNTRY, item.getCountry())
                        .putExtra(BuyerWishlistDetailActivity.EXTRA_OFFERS, item.getOfferCount())));

        rvWishlistDetail.setAdapter(adapter);
    }
}
