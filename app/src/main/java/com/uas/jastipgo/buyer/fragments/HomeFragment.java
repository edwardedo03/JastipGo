package com.uas.jastipgo.buyer.fragments;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.uas.jastipgo.adapters.HaulAdapter;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.HaulModel;
import com.uas.jastipgo.NotificationActivity;
import com.uas.jastipgo.R;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.repositories.TripRepository;
import com.uas.jastipgo.buyer.activities.AllTripsActivity;
import com.uas.jastipgo.buyer.activities.CartActivity;
import com.uas.jastipgo.buyer.activities.TripDetailActivity;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    public HomeFragment() {
        // Required empty public constructor
    }

    public static HomeFragment newInstance(String param1, String param2) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View btnCart = view.findViewById(R.id.btnCart);
        if (btnCart != null) {
            btnCart.setOnClickListener(v -> {
                Intent intent = new Intent(getContext(), CartActivity.class);
                startActivity(intent);
            });
        }

        View btnNotifications = view.findViewById(R.id.imageView8);
        if (btnNotifications != null) {
            btnNotifications.setOnClickListener(v -> startActivity(new Intent(requireContext(), NotificationActivity.class)));
        }

        LinearLayout containerTrips = view.findViewById(R.id.containerTrips);
        if (containerTrips != null) {
            containerTrips.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(getContext());

            List<TripModel> tripList = new TripRepository(new DatabaseHelper(requireContext())).getOpenTrips();

            int limit = Math.min(tripList.size(), 3);

            for (int i = 0; i < limit; i++) {
                TripModel trip = tripList.get(i);
                View itemView = inflater.inflate(R.layout.home_trip_layout, containerTrips, false);

                TextView tvDestination = itemView.findViewById(R.id.textView19);
                TextView tvCountry = itemView.findViewById(R.id.textView24);
                TextView tvTimeRemaining = itemView.findViewById(R.id.textView20);
                TextView tvInfo = itemView.findViewById(R.id.textView21);
                TextView tvQuotaCurrent = itemView.findViewById(R.id.textView22);
                TextView tvQuotaMax = itemView.findViewById(R.id.textView25);

                if (tvDestination != null) tvDestination.setText(trip.getDestination());
                if (tvCountry != null) tvCountry.setText(trip.getCountry());
                if (tvTimeRemaining != null) tvTimeRemaining.setText(trip.getJastipDeadline());
                if (tvInfo != null) tvInfo.setText("Berangkat " + trip.getDepartureDate());
                if (tvQuotaCurrent != null) tvQuotaCurrent.setText(String.valueOf(trip.getQuotaCurrent()));
                if (tvQuotaMax != null) tvQuotaMax.setText(String.valueOf(trip.getQuotaMax()));

                itemView.setOnClickListener(v -> {
                    Intent intent = new Intent(getContext(), TripDetailActivity.class);
                    intent.putExtra("destination", trip.getDestination());
                    intent.putExtra("country", trip.getCountry());
                    intent.putExtra("trip_id", trip.getId());
                    startActivity(intent);
                });

                containerTrips.addView(itemView);
            }
        }

        view.findViewById(R.id.textView16).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AllTripsActivity.class)));

        LinearLayout containerHauls = view.findViewById(R.id.containerHauls);
        if (containerHauls != null) {
            List<HaulModel> haulList = new ArrayList<>();
            haulList.add(new HaulModel("Seoul Shopping Haul", "Skincare, sneakers & merch K-pop", "Seoul, Korea Selatan", "12 item"));
            haulList.add(new HaulModel("Tokyo Streetwear Finds", "Streetwear dan koleksi edisi terbatas", "Tokyo, Jepang", "8 item"));
            haulList.add(new HaulModel("Paris Beauty Picks", "Parfum dan produk kecantikan pilihan", "Paris, Prancis", "10 item"));
            new HaulAdapter(haulList).attachTo(containerHauls);
        }
    }
}
