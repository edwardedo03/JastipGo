package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import com.uas.jastipgo.models.ExchangeRateModel;
import com.uas.jastipgo.repositories.CartRepository;
import com.uas.jastipgo.repositories.ExchangeRateRepository;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.SessionManager;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CartActivity extends AppCompatActivity {
    private CartRepository cartRepository;
    private SessionManager session;
    private RecyclerView storesRecyclerView;
    private TextView tvCartTotalItems, tvCartTotalPrice, tvCartEmpty, btnCheckout;
    private View layoutInformation;
    private CartStoreAdapter storeAdapter;
    private final ExchangeRateRepository exchangeRateRepository = new ExchangeRateRepository();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private int cartLoadVersion;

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
        int loadVersion = ++cartLoadVersion;
        List<CartItemModel> items = session.isLoggedIn() && session.isBuyer() ? cartRepository.getCartItems(session.getUserId()) : new ArrayList<>();
        Map<Long, List<CartProductModel>> grouped = new LinkedHashMap<>();
        Map<Long, String> names = new LinkedHashMap<>();
        Map<Long, String> infos = new LinkedHashMap<>();
        Map<Long, String> currencies = new LinkedHashMap<>();
        Map<Long, Integer> serviceFees = new LinkedHashMap<>();
        long totalQuantity = 0;
        for (CartItemModel item : items) {
            grouped.computeIfAbsent(item.getTripId(), key -> new ArrayList<>()).add(new CartProductModel(item.getCartItemId(), item.getProductId(), item.getProductName(), item.getProductDescription(), item.getProductImagePath(), item.getProductPrice(), item.getQuantity(), item.getProductStock(), item.getCurrencyCode()));
            names.put(item.getTripId(), item.getTripDestination() + ", " + item.getTripCountry());
            infos.put(item.getTripId(), item.getJastiperName() + " · Deadline " + item.getTripDeadline());
            currencies.put(item.getTripId(), item.getCurrencyCode());
            serviceFees.put(item.getTripId(), item.getServiceFeeBps());

            totalQuantity += item.getQuantity();
        }
        List<CartStoreModel> stores = new ArrayList<>();
        for (Long tripId : grouped.keySet()) {
            CartStoreModel store = new CartStoreModel(names.get(tripId), infos.get(tripId), grouped.get(tripId), currencies.get(tripId), serviceFees.getOrDefault(tripId, 1000));
            if ("IDR".equalsIgnoreCase(store.getCurrencyCode())) {
                store.setExchangeRate(BigDecimal.ONE);
            }
            stores.add(store);
        }
        CartProductAdapter.OnCartItemActionListener listener = new CartProductAdapter.OnCartItemActionListener() {
            @Override
            public void onQuantityChanged(CartProductModel product, int quantity) {
                if (!cartRepository.updateQuantity(product.getCartItemId(), session.getUserId(), quantity)) {
                    Toast.makeText(CartActivity.this, "Jumlah tidak dapat diperbarui. Periksa stok produk.", Toast.LENGTH_SHORT).show();
                }
                loadCart();
            }

            @Override
            public void onRemove(CartProductModel product) {
                if (!cartRepository.removeCartItem(product.getCartItemId(), session.getUserId())) {
                    Toast.makeText(CartActivity.this, "Produk gagal dihapus dari keranjang", Toast.LENGTH_SHORT).show();
                }
                loadCart();
            }
        };
        storeAdapter = new CartStoreAdapter(stores, listener);
        storesRecyclerView.setAdapter(storeAdapter);
        loadExchangeRates(stores, loadVersion);
        boolean empty = items.isEmpty();
        tvCartEmpty.setVisibility(empty ? TextView.VISIBLE : TextView.GONE);
        layoutInformation.setVisibility(empty ? View.GONE : View.VISIBLE);
        tvCartTotalItems.setText("Total · " + totalQuantity + " barang");
        tvCartTotalPrice.setText("-");
        btnCheckout.setEnabled(false);
        btnCheckout.setAlpha(0.5f);
    }


    private void loadExchangeRates(List<CartStoreModel> stores, int loadVersion) {
        Set<String> currencies = new LinkedHashSet<>();

        for (CartStoreModel store : stores) {
            if (!"IDR".equalsIgnoreCase(store.getCurrencyCode())) {
                currencies.add(store.getCurrencyCode());
            }
        }

        if (currencies.isEmpty()) {
            updateCartTotal(stores);
            return;
        }

        executor.execute(() -> {
            boolean allRatesLoaded = true;

            for (String currency : currencies) {
                try {
                    ExchangeRateModel rate = exchangeRateRepository.getRate(currency, "IDR");

                    for (CartStoreModel store : stores) {
                        if (currency.equalsIgnoreCase(store.getCurrencyCode())) {
                            store.setExchangeRate(rate.getRate());
                        }
                    }

                } catch (Exception exception) {
                    allRatesLoaded = false;

                    for (CartStoreModel store : stores) {
                        if (currency.equalsIgnoreCase(store.getCurrencyCode())) {
                            store.setRateFailed();
                        }
                    }
                }
            }

            boolean finalAllRatesLoaded = allRatesLoaded;

            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed() || loadVersion != cartLoadVersion) {
                    return;
                }

                storeAdapter.notifyDataSetChanged();

                if (finalAllRatesLoaded) {
                    updateCartTotal(stores);
                } else {
                    tvCartTotalPrice.setText("-");
                }
            });
        });
    }


    private void updateCartTotal(List<CartStoreModel> stores) {
        long grandTotal = 0;

        for (CartStoreModel store : stores) {
            grandTotal = Math.addExact(grandTotal, store.getTotal());
        }

        tvCartTotalPrice.setText(
                CurrencyUtils.formatPrice(grandTotal, "IDR")
        );

        btnCheckout.setEnabled(!stores.isEmpty());
        btnCheckout.setAlpha(stores.isEmpty() ? 0.5f : 1f);
    }

    @Override
    protected void onDestroy() {
        ++cartLoadVersion;
        executor.shutdownNow();
        super.onDestroy();
    }
}
