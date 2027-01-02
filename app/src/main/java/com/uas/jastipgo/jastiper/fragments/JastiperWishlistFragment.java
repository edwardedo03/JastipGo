package com.uas.jastipgo.jastiper.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.R;
import com.uas.jastipgo.adapters.WishlistDetailAdapter;
import com.uas.jastipgo.jastiper.activities.JastiperWishlistDetailActivity;
import com.uas.jastipgo.models.WishlistModel;
import com.uas.jastipgo.repositories.WishlistRepository;

import java.util.ArrayList;
import java.util.List;

public class JastiperWishlistFragment extends Fragment {
    private int selectedTab;
    private WishlistDetailAdapter adapter;
    private TextView empty;

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_jastiper_wishlist, container, false);
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        RecyclerView list = view.findViewById(R.id.recyclerWishlistJastiper);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        empty = view.findViewById(R.id.emptyWishlistJastiper);

        adapter = new WishlistDetailAdapter(new ArrayList<>(), empty, this::openDetail);

        list.setAdapter(adapter);

        LinearLayout[] tabs = {view.findViewById(R.id.tabWishlist), view.findViewById(R.id.tabWishlistSent)};

        TextView[] labels = {view.findViewById(R.id.labelWishlist), view.findViewById(R.id.labelWishlistSent)};

        View[] lines = {view.findViewById(R.id.lineWishlist), view.findViewById(R.id.lineWishlistSent)};

        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            tabs[i].setOnClickListener(v -> { selectedTab = index; update(tabs, labels, lines); render(); });
        }

        update(tabs, labels, lines);
        render();
    }

    private void render() {
        List<WishlistModel> all = WishlistRepository.getItems();
        ArrayList<WishlistModel> shown = selectedTab == 0 ? new ArrayList<>(all)
                : new ArrayList<>(all.subList(0, Math.min(2, all.size())));
        adapter.setItems(shown);
    }

    private void openDetail(WishlistModel item) {
        startActivity(new Intent(requireContext(), JastiperWishlistDetailActivity.class)
                .putExtra(JastiperWishlistDetailActivity.EXTRA_PRODUCT, item.getTitle())
                .putExtra(JastiperWishlistDetailActivity.EXTRA_COUNTRY, item.getCountry())
                .putExtra(JastiperWishlistDetailActivity.EXTRA_OFFERS, item.getOfferCount()));
    }

    private void update(LinearLayout[] tabs, TextView[] labels, View[] lines) {
        for (int i = 0; i < tabs.length; i++) {
            boolean active = i == selectedTab;
            tabs[i].setSelected(active);
            labels[i].setTypeface(null, active ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
            lines[i].setVisibility(active ? View.VISIBLE : View.INVISIBLE);
        }
    }
}
