package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.adapters.CartStoreAdapter;
import com.uas.jastipgo.models.CartProductModel;
import com.uas.jastipgo.models.CartProductModel;
import com.uas.jastipgo.models.CartStoreModel;
import com.uas.jastipgo.R;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_cart);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        List<CartStoreModel> stores = Arrays.asList(
                new CartStoreModel("Jastip Seoul, Korea", "@nadia.jastip · tutup 2h 14j", Arrays.asList(
                        new CartProductModel("Serum Snail Essence 100ml", "Harga asal ₩18.000 / barang", 237400, 1),
                        new CartProductModel("Sunscreen Aqua SPF50+", "Harga asal ₩15.000 / barang", 201600, 2)
                )),
                new CartStoreModel("Jastip Tokyo, Jepang", "@kei.titip · tutup 5h 03j", Arrays.asList(
                        new CartProductModel("Matcha Latte Powder 200g", "Harga asal ¥2.400 / barang", 286000, 1)
                ))
        );

        RecyclerView storesRecyclerView = findViewById(R.id.recyclerViewCartStores);
        storesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        storesRecyclerView.setAdapter(new CartStoreAdapter(stores));

        int itemCount = 0;
        int totalPrice = 0;
        for (CartStoreModel store : stores) {
            for (CartProductModel product : store.getProducts()) {
                itemCount += product.getQuantity();
                totalPrice += product.getPrice() * product.getQuantity();
            }
        }
        TextView tvCartTotalItems = findViewById(R.id.tvCartTotalItems);
        tvCartTotalItems.setText("Total · " + itemCount + " barang");
        TextView tvCartTotalPrice = findViewById(R.id.tvCartTotalPrice);
        tvCartTotalPrice.setText("Rp " + NumberFormat.getNumberInstance(new Locale("id", "ID")).format(totalPrice));

        TextView btnCheckout = findViewById(R.id.btnCheckout);
        if (btnCheckout != null) {
            btnCheckout.setOnClickListener(v -> {
                Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
                startActivity(intent);
            });
        }
    }
}
