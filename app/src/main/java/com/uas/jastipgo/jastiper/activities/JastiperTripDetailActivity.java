package com.uas.jastipgo.jastiper.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.ProductModel;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.repositories.ProductRepository;
import com.uas.jastipgo.repositories.TripRepository;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.SessionManager;

import java.io.File;
import java.text.NumberFormat;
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
        findViewById(R.id.btnEditTrip).setOnClickListener(view ->
                startActivity(new Intent(this, JastiperEditTripActivity.class)
                        .putExtra(EXTRA_TRIP_ID, tripId)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTrip();
    }

    private void loadTrip() {
        SessionManager session = new SessionManager(this);
        TripModel trip = tripId < 0 ? null : tripRepository.getTripByIdForJastiper(tripId);
        if (trip == null || !session.isLoggedIn() || !session.isJastiper()
                || trip.getJastiperId() != session.getUserId()) {
            Toast.makeText(this, "Trip tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        ((TextView) findViewById(R.id.tvTripDestination)).setText(trip.getDestination());
        ((TextView) findViewById(R.id.tvTripCountry)).setText(trip.getCountry());
        ((TextView) findViewById(R.id.tvTripDescription)).setText(
                trip.getDescription() == null || trip.getDescription().trim().isEmpty()
                        ? "Belum ada deskripsi trip." : trip.getDescription());
        ((TextView) findViewById(R.id.tvTripDates)).setText("Berangkat: " + formatDate(trip.getDepartureDate())
                + "\nPulang: " + formatDate(trip.getReturnDate()));
        ((TextView) findViewById(R.id.tvTripDeadline)).setText("Deadline jastip: " + formatDate(trip.getJastipDeadline()));
        ((TextView) findViewById(R.id.tvTripQuota)).setText("Kuota terisi: " + trip.getQuotaFilled() + " / " + trip.getQuotaTotal());
        ((TextView) findViewById(R.id.tvTripStatus)).setText("Status: " + trip.getStatus());
        ImageView tripImage = findViewById(R.id.ivTripImage);
        File imageFile = LocalImageStorage.file(this, trip.getImagePath());
        if (imageFile != null && imageFile.isFile()) tripImage.setImageURI(Uri.fromFile(imageFile));
        else tripImage.setImageDrawable(null);

        LinearLayout container = findViewById(R.id.containerTripProducts);
        container.removeAllViews();
        List<ProductModel> products = productRepository.getProductsByTripForJastiper(tripId);
        findViewById(R.id.tvEmptyProducts).setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
        for (ProductModel product : products) addProductCard(container, product);
    }

    private void addProductCard(LinearLayout container, ProductModel product) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundResource(R.drawable.bg_rounded_18_white);
        card.setPadding(12, 12, 12, 12);
        ImageView image = new ImageView(this);
        image.setLayoutParams(new LinearLayout.LayoutParams(72, 72));
        image.setBackgroundResource(R.drawable.bg_rounded_12_soft_green);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        File imageFile = LocalImageStorage.file(this, product.getImagePath());
        if (imageFile != null && imageFile.isFile()) image.setImageURI(Uri.fromFile(imageFile));
        card.addView(image);
        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(12, 0, 0, 0);
        TextView name = new TextView(this);
        name.setText(product.getProductName());
        name.setTextColor(0xFF383D34);
        name.setTextSize(14);
        name.setTypeface(null, android.graphics.Typeface.BOLD);
        details.addView(name);
        TextView description = new TextView(this);
        description.setText((product.getDescription() == null || product.getDescription().isEmpty()
                ? "Tanpa deskripsi" : product.getDescription()) + "\nRp "
                + NumberFormat.getIntegerInstance(new Locale("id", "ID")).format(product.getPrice())
                + " · Stok " + product.getStock() + " · " + product.getStatus());
        description.setTextColor(0xFF786F72);
        description.setTextSize(12);
        details.addView(description);
        TextView edit = new TextView(this);
        edit.setText("Edit Produk");
        edit.setTextColor(0xFF68182F);
        edit.setTextSize(12);
        edit.setPadding(0, 7, 0, 0);
        edit.setOnClickListener(view -> startActivity(new Intent(this, JastiperEditProductActivity.class)
                .putExtra(EXTRA_PRODUCT_ID, product.getId()).putExtra(EXTRA_TRIP_ID, tripId)));
        details.addView(edit);
        card.addView(details, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = 10;
        container.addView(card, params);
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
