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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.adapters.ProductAdapter;
import com.uas.jastipgo.models.ProductModel;
import com.uas.jastipgo.R;

import java.util.ArrayList;
import java.util.List;

public class TripDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_trip_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.imageView18);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        TextView btnReqBarang = findViewById(R.id.btnReqBarang);
        if (btnReqBarang != null) {
            btnReqBarang.setOnClickListener(v -> {
                Intent intent = new Intent(TripDetailActivity.this, RequestBarangActivity.class);
                startActivity(intent);
            });
        }

        ImageView btnCart = findViewById(R.id.imageView20);
        if (btnCart != null) {
            btnCart.setOnClickListener(v -> {
                Intent intent = new Intent(TripDetailActivity.this, CartActivity.class);
                startActivity(intent);
            });
        }

        RecyclerView recyclerViewProducts = findViewById(R.id.recyclerViewProducts);
        if (recyclerViewProducts != null) {
            recyclerViewProducts.setLayoutManager(new GridLayoutManager(this, 2));

            List<ProductModel> productList = new ArrayList<>();
            productList.add(new ProductModel("Kaos Band Edisi Tour Tokyo", "237.400"));
            productList.add(new ProductModel("Sneakers K-Pop Limited Edition", "1.450.000"));
            productList.add(new ProductModel("Skincare Snail Essence Set", "420.000"));
            productList.add(new ProductModel("Hoodie Oversized Seoul Edition", "650.000"));

            ProductAdapter adapter = new ProductAdapter(productList, product -> {
                Intent intent = new Intent(TripDetailActivity.this, ProductDetailActivity.class);
                intent.putExtra("product_title", product.getTitle());
                intent.putExtra("product_price", product.getPrice());
                startActivity(intent);
            });
            recyclerViewProducts.setAdapter(adapter);
        }
    }
}
