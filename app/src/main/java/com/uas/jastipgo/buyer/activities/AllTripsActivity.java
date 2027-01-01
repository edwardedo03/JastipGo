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

import com.uas.jastipgo.R;
import com.uas.jastipgo.adapters.TripAdapter;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.repositories.TripRepository;

import java.util.List;

public class AllTripsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_all_trips);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView trips = findViewById(R.id.recyclerViewTrips);
        trips.setLayoutManager(new LinearLayoutManager(this));

        DatabaseHelper databaseHelper = new DatabaseHelper(this);
        TripRepository tripRepository = new TripRepository(databaseHelper);

        List<TripModel> tripList = tripRepository.getOpenTrips();

        trips.setAdapter(new TripAdapter(tripList, trip -> {
            Intent intent = new Intent(this, TripDetailActivity.class);

            intent.putExtra("destination", trip.getDestination());
            intent.putExtra("country", trip.getCountry());
            intent.putExtra("trip_id", trip.getId());

            startActivity(intent);
        }));
    }
}
