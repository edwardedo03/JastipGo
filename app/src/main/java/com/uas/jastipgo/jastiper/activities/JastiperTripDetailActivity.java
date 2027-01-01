package com.uas.jastipgo.jastiper.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.R;
import com.uas.jastipgo.adapters.ProductAdapter;
import com.uas.jastipgo.buyer.activities.ProductDetailActivity;
import com.uas.jastipgo.buyer.activities.TripDetailActivity;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.ProductModel;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.repositories.ProductRepository;
import com.uas.jastipgo.repositories.TripRepository;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.SessionManager;
import com.uas.jastipgo.utils.CurrencyUtils;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class JastiperTripDetailActivity extends AppCompatActivity {
    public static final String EXTRA_TRIP_ID = "trip_id";
    public static final String EXTRA_PRODUCT_ID = "product_id";
    private long tripId;
    private TripRepository tripRepository;
    private ProductRepository productRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_trip_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        tripId = getIntent().getLongExtra(EXTRA_TRIP_ID, -1);
        DatabaseHelper helper = new DatabaseHelper(this);
        tripRepository = new TripRepository(helper);
        productRepository = new ProductRepository(helper);
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnEditTrip).setOnClickListener(view -> startActivity(new Intent(this, JastiperEditTripActivity.class).putExtra(EXTRA_TRIP_ID, tripId)));
        findViewById(R.id.btnDeleteTrip).setOnClickListener(view -> confirmDeleteTrip());
        findViewById(R.id.btnAddTripProduct).setOnClickListener(view -> startActivity(new Intent(this, JastiperCreateTripAddProductsActivity.class).putExtra(JastiperCreateTripAddProductsActivity.EXTRA_EXISTING_TRIP_ID, tripId)));
    }

    private void confirmDeleteTrip() {
        new AlertDialog.Builder(this).setTitle("Hapus Trip?").setMessage("Seluruh produk yang terhubung dengan trip ini dan produk terkait di keranjang buyer juga akan dihapus. Trip yang memiliki riwayat pesanan tidak dapat dihapus.").setNegativeButton("Batal", null).setPositiveButton("Hapus", (dialog, which) -> deleteTrip()).show();
    }

    private void deleteTrip() {
        SessionManager session = new SessionManager(this);
        if (!session.isLoggedIn() || !session.isJastiper()) {
            Toast.makeText(this, "Sesi Jastiper tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }
        TripRepository.DeleteTripResult result = tripRepository.deleteTrip(tripId, session.getUserId());
        switch (result.status) {
            case DELETED:
                for (String path : result.unusedImagePaths) LocalImageStorage.delete(this, path);
                Toast.makeText(this, "Trip berhasil dihapus", Toast.LENGTH_SHORT).show();
                finish();
                break;
            case HAS_ORDERS:
                Toast.makeText(this, "Trip tidak dapat dihapus karena sudah memiliki riwayat pesanan", Toast.LENGTH_LONG).show();
                break;
            case NOT_ELIGIBLE:
                Toast.makeText(this, "Trip hanya dapat dihapus jika kuota terisi 0 atau tanggal pulang sudah lewat", Toast.LENGTH_LONG).show();
                break;
            case NOT_OWNER:
            case NOT_FOUND:
                Toast.makeText(this, "Trip tidak ditemukan atau bukan milik Anda", Toast.LENGTH_SHORT).show();
                break;
            default:
                Toast.makeText(this, "Trip gagal dihapus", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTrip();
    }

    private void loadTrip() {
        SessionManager session = new SessionManager(this);
        TripModel trip = tripId < 0 ? null : tripRepository.getTripByIdForJastiper(tripId);
        if (trip == null || !session.isLoggedIn() || !session.isJastiper() || trip.getJastiperId() != session.getUserId()) {
            Toast.makeText(this, "Trip tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        ((TextView) findViewById(R.id.tvTripDestination)).setText(trip.getDestination());
        ((TextView) findViewById(R.id.tvTripCountry)).setText(trip.getCountry());
        ((TextView) findViewById(R.id.tvTripDescription)).setText(trip.getDescription() == null || trip.getDescription().trim().isEmpty() ? "Belum ada deskripsi trip." : trip.getDescription());
        ((TextView) findViewById(R.id.tvTripDates)).setText("Berangkat: " + formatDate(trip.getDepartureDate()) + "\nPulang: " + formatDate(trip.getReturnDate()));
        ((TextView) findViewById(R.id.tvTripDeadline)).setText("Deadline jastip: " + formatDate(trip.getJastipDeadline()));
        ((TextView) findViewById(R.id.tvTripQuota)).setText("Kuota terisi: " + trip.getQuotaFilled() + " / " + trip.getQuotaTotal());
        ((TextView) findViewById(R.id.tvTripStatus)).setText("Status: " + trip.getStatus());

        ImageView tripImage = findViewById(R.id.ivTripImage);
        View tripImageLayout = findViewById(R.id.ivTripImageLayout);

        File imageFile = LocalImageStorage.file(this, trip.getImagePath());

        if (imageFile != null && imageFile.isFile()) {
            tripImage.setImageURI(Uri.fromFile(imageFile));
            tripImageLayout.setVisibility(View.VISIBLE);
        } else {
            tripImage.setImageDrawable(null);
            tripImageLayout.setVisibility(View.GONE);
        }

        LinearLayout container = findViewById(R.id.containerTripProducts);
        container.removeAllViews();
        List<ProductModel> products = productRepository.getProductsByTripForJastiper(tripId);
        findViewById(R.id.tvEmptyProducts).setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
        for (ProductModel product : products) addProductCard(container, product, trip.getCurrencyCode());
//        productsGrid(trip, );

    }

//    private void productsGrid(TripModel trip, ProductModel product, String currencyyCode) {
//        RecyclerView recyclerViewProducts = findViewById(R.id.rvProducts);
//
//        if (recyclerViewProducts != null) {
//            recyclerViewProducts.setLayoutManager(new GridLayoutManager(this, 2));
//
//            List<ProductModel> productList = trip == null ? java.util.Collections.emptyList() : new ProductRepository(new DatabaseHelper(this)).getProductsByTripForJastiper(tripId);
////            ((TextView) findViewById(R.id.textView83)).setText(String.valueOf(productList.size()));
//
//            ProductAdapter adapter = new ProductAdapter(productList, products -> {
//                Intent intent = new Intent(this, JastiperEditProductActivity.class);
//                intent.putExtra("product_title", product.getProductName());
//                intent.putExtra("product_price", product.getPrice());
//                intent.putExtra("product_id", product.getId());
//                startActivity(intent);
//            }, trip == null ? "IDR" : trip.getCurrencyCode());
//            recyclerViewProducts.setAdapter(adapter);
//        }
//    }

    private void addProductCard(LinearLayout container, ProductModel product, String currencyCode) {
        View card = getLayoutInflater().inflate(R.layout.product_catalog_layout, container, false);
        ImageView image = card.findViewById(R.id.imageView19);
        File imageFile = LocalImageStorage.file(this, product.getImagePath());
        if (imageFile != null && imageFile.isFile()) image.setImageURI(Uri.fromFile(imageFile));
        ((TextView) card.findViewById(R.id.textView40)).setText(product.getProductName());
        ((TextView) card.findViewById(R.id.textView44)).setText(CurrencyUtils.getCurrencySymbol(currencyCode));
        ((TextView) card.findViewById(R.id.textView41)).setText(java.text.NumberFormat.getIntegerInstance(new Locale("id", "ID")).format(product.getPrice()));
        ((TextView) card.findViewById(R.id.tvProductDescription)).setText(product.getDescription() == null || product.getDescription().trim().isEmpty() ? "Belum ada deskripsi" : product.getDescription());
        ((TextView) card.findViewById(R.id.tvProductStock)).setText("Stok: " + product.getStock() + " · " + product.getStatus());
        TextView edit = new TextView(this);
        edit.setText("Edit Produk");
        edit.setTextColor(0xFF68182F);
        edit.setTextSize(12);
        edit.setTypeface(null, android.graphics.Typeface.BOLD);
        edit.setPadding(0, 9, 0, 0);
        edit.setOnClickListener(view -> startActivity(new Intent(this, JastiperEditProductActivity.class).putExtra(EXTRA_PRODUCT_ID, product.getId()).putExtra(EXTRA_TRIP_ID, tripId)));
        ((LinearLayout) card.findViewById(R.id.productCardContent)).addView(edit);
        container.addView(card);
    }

    private String formatDate(String value) {
        if (value == null) return "-";
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value);
            return date == null ? value : new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID")).format(date);
        } catch (ParseException exception) {
            return value;
        }
    }
}
