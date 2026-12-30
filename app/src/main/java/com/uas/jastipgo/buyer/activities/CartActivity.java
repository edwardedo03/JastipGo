package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.R;
import com.uas.jastipgo.adapters.CartProductAdapter;
import com.uas.jastipgo.adapters.CartStoreAdapter;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.CartItemModel;
import com.uas.jastipgo.models.CartProductModel;
import com.uas.jastipgo.models.CartStoreModel;
import com.uas.jastipgo.repositories.CartRepository;
import com.uas.jastipgo.utils.SessionManager;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CartActivity extends AppCompatActivity {
    private CartRepository cartRepository;
    private SessionManager session;
    private RecyclerView storesRecyclerView;
    private TextView tvCartTotalItems, tvCartTotalPrice, tvCartEmpty, btnCheckout;
    private View layoutInformation;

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
        cartRepository = new CartRepository(new DatabaseHelper(this));
        session = new SessionManager(this);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        storesRecyclerView = findViewById(R.id.recyclerViewCartStores);
        storesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        tvCartTotalItems = findViewById(R.id.tvCartTotalItems);
        tvCartTotalPrice = findViewById(R.id.tvCartTotalPrice);
        tvCartEmpty = findViewById(R.id.tvCartEmpty);
        layoutInformation = findViewById(R.id.layoutInformation);
        btnCheckout = findViewById(R.id.btnCheckout);
        btnCheckout.setOnClickListener(v -> startActivity(new Intent(this, CheckoutActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCart();
    }

    private void loadCart() {
        List<CartItemModel> items = session.isLoggedIn() && session.isBuyer()
                ? cartRepository.getCartItems(session.getUserId()) : new ArrayList<>();
        Map<Long, List<CartProductModel>> grouped = new LinkedHashMap<>();
        Map<Long, String> names = new LinkedHashMap<>();
        Map<Long, String> infos = new LinkedHashMap<>();
        Map<Long, String> currencies = new LinkedHashMap<>();
        long totalQuantity = 0;
        for (CartItemModel item : items) {
            grouped.computeIfAbsent(item.getTripId(), key -> new ArrayList<>()).add(new CartProductModel(
                    item.getCartItemId(), item.getProductId(), item.getProductName(), item.getProductDescription(),
                    item.getProductImagePath(), item.getProductPrice(), item.getQuantity(), item.getProductStock(),
                    item.getCurrencyCode()));
            names.put(item.getTripId(), item.getTripDestination() + ", " + item.getTripCountry());
            infos.put(item.getTripId(), item.getJastiperName() + " · Deadline " + item.getTripDeadline());
            currencies.put(item.getTripId(), item.getCurrencyCode());
            totalQuantity += item.getQuantity();
        }
        List<CartStoreModel> stores = new ArrayList<>();
        for (Long tripId : grouped.keySet()) {
            stores.add(new CartStoreModel(names.get(tripId), infos.get(tripId), grouped.get(tripId), currencies.get(tripId)));
        }
        CartProductAdapter.OnCartItemActionListener listener = new CartProductAdapter.OnCartItemActionListener() {
            @Override public void onQuantityChanged(CartProductModel product, int quantity) {
                if (!cartRepository.updateQuantity(product.getCartItemId(), session.getUserId(), quantity)) {
                    Toast.makeText(CartActivity.this, "Jumlah tidak dapat diperbarui. Periksa stok produk.", Toast.LENGTH_SHORT).show();
                }
                loadCart();
            }

            @Override public void onRemove(CartProductModel product) {
                if (!cartRepository.removeCartItem(product.getCartItemId(), session.getUserId())) {
                    Toast.makeText(CartActivity.this, "Produk gagal dihapus dari keranjang", Toast.LENGTH_SHORT).show();
                }
                loadCart();
            }
        };
        storesRecyclerView.setAdapter(new CartStoreAdapter(stores, listener));
        boolean empty = items.isEmpty();
        tvCartEmpty.setVisibility(empty ? TextView.VISIBLE : TextView.GONE);
        layoutInformation.setVisibility(empty ? View.GONE : View.VISIBLE);
        tvCartTotalItems.setText("Total · " + totalQuantity + " barang");
        tvCartTotalPrice.setVisibility(View.GONE);
        btnCheckout.setEnabled(!empty);
        btnCheckout.setAlpha(empty ? 0.5f : 1f);
    }
}
