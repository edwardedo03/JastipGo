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
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.repositories.ProductRepository;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.repositories.TripRepository;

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

        long tripId = getIntent().getLongExtra("trip_id", -1);
        TripModel trip = tripId < 0 ? null
                : new TripRepository(new DatabaseHelper(this)).getTripById(tripId);
        ((TextView) findViewById(R.id.textView39)).setText("");
        ((TextView) findViewById(R.id.textView60)).setText("");
        ((TextView) findViewById(R.id.textView74)).setText("");
        ((TextView) findViewById(R.id.textView76)).setText("");
        ((TextView) findViewById(R.id.textView64)).setText("");
        ((TextView) findViewById(R.id.textView55)).setText("");
        ((TextView) findViewById(R.id.textView57)).setText("");
        ((TextView) findViewById(R.id.textView59)).setText("");
        ((TextView) findViewById(R.id.textView65)).setText("");
        ((TextView) findViewById(R.id.textView67)).setText("");
        ((TextView) findViewById(R.id.textView69)).setText("");
        ((TextView) findViewById(R.id.textView71)).setText("");
        if (trip != null) {
            ((TextView) findViewById(R.id.textView39)).setText(trip.getDestination());
            ((TextView) findViewById(R.id.textView60)).setText(trip.getCountry());
            ((TextView) findViewById(R.id.textView74)).setText(String.valueOf(trip.getQuotaFilled()));
            ((TextView) findViewById(R.id.textView76)).setText(String.valueOf(trip.getQuotaTotal()));
            ((TextView) findViewById(R.id.textView64)).setText("Deadline titip: " + trip.getJastipDeadline());
            android.widget.ProgressBar quota = findViewById(R.id.progressQuota);
            quota.setMax(trip.getQuotaTotal());
            quota.setProgress(trip.getQuotaFilled());
        }

        RecyclerView recyclerViewProducts = findViewById(R.id.recyclerViewProducts);
        if (recyclerViewProducts != null) {
            recyclerViewProducts.setLayoutManager(new GridLayoutManager(this, 2));

            List<ProductModel> productList = trip == null ? java.util.Collections.emptyList()
                    : new ProductRepository(new DatabaseHelper(this)).getProductsByTrip(tripId);
            ((TextView) findViewById(R.id.textView83)).setText(String.valueOf(productList.size()));

            ProductAdapter adapter = new ProductAdapter(productList, product -> {
                Intent intent = new Intent(TripDetailActivity.this, ProductDetailActivity.class);
                intent.putExtra("product_title", product.getProductName());
                intent.putExtra("product_price", product.getPrice());
                intent.putExtra("product_id", product.getId());
                startActivity(intent);
            });
            recyclerViewProducts.setAdapter(adapter);
        }
    }
}
