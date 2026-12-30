package com.uas.jastipgo.jastiper.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.repositories.TripRepository;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.SessionManager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class JastiperMyTripsActivity extends AppCompatActivity {
    private LinearLayout container;
    private TextView emptyState;
    private TripRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_my_trips);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        container = findViewById(R.id.containerMyTrips);
        emptyState = findViewById(R.id.tvEmptyTrips);
        repository = new TripRepository(new DatabaseHelper(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTrips();
    }

    private void loadTrips() {
        container.removeAllViews();
        SessionManager session = new SessionManager(this);
        List<TripModel> trips = session.isLoggedIn() && session.isJastiper()
                ? repository.getTripsByJastiper(session.getUserId()) : Collections.emptyList();
        emptyState.setVisibility(trips.isEmpty() ? View.VISIBLE : View.GONE);
        for (TripModel trip : trips) {

            View card = getLayoutInflater().inflate(R.layout.jastiper_home_trip_layout, container, false);

            ((TextView) card.findViewById(R.id.tvDestination)).setText(trip.getDestination());
            ((TextView) card.findViewById(R.id.tvCountry)).setText(trip.getCountry());

            ((TextView) card.findViewById(R.id.tvDuration)).setText(
                    formatDate(trip.getDepartureDate()) + " – " + formatDate(trip.getReturnDate()));

            ((TextView) card.findViewById(R.id.tvDeadline)).setText(getRemainingTime(trip.getJastipDeadline()));
            ((TextView) card.findViewById(R.id.textView22)).setText(String.valueOf(trip.getQuotaFilled()));
            ((TextView) card.findViewById(R.id.textView25)).setText(String.valueOf(trip.getQuotaTotal()));

            ImageView image = card.findViewById(R.id.imageView21);

            java.io.File file = LocalImageStorage.file(this, trip.getImagePath());

            if (file != null && file.isFile()) image.setImageURI(Uri.fromFile(file));
            else image.setImageDrawable(null);

            TextView status = new TextView(this);
            status.setText("Status: " + trip.getStatus());
            status.setTextColor(0xFF68182F);
            status.setTextSize(12);
            status.setPadding(8, 8, 8, 0);

            ((LinearLayout) card).addView(status, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            card.setOnClickListener(view -> startActivity(new Intent(this, JastiperTripDetailActivity.class)
                    .putExtra(JastiperTripDetailActivity.EXTRA_TRIP_ID, trip.getId())));

            container.addView(card);
        }
    }

    private String getRemainingTime(String deadlineDbDate) {
        if (deadlineDbDate == null || deadlineDbDate.isEmpty()) {
            return "-";
        }

        // Gabungkan tanggal dari DB dengan jam tutup akhir hari (23:59:59)
        SimpleDateFormat fullFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);

        try {
            Date deadlineDate = fullFormat.parse(deadlineDbDate + " 23:59:59");
            if (deadlineDate == null) return "-";

            long nowMillis = System.currentTimeMillis();
            long diffMillis = deadlineDate.getTime() - nowMillis;

            // Jika waktu sekarang sudah melewati deadline
            if (diffMillis <= 0) {
                return "Sudah ditutup";
            }

            // Hitung total jam dan sisa menitnya
            long hours = TimeUnit.MILLISECONDS.toHours(diffMillis);
            long minutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis) % 60;

            return String.format(Locale.getDefault(), "%d jam %d menit", hours, minutes);

        } catch (ParseException e) {
            return "-";
        }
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
