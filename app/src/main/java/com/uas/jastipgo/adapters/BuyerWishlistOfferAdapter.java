package com.uas.jastipgo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.R;

import java.util.List;

public class BuyerWishlistOfferAdapter extends RecyclerView.Adapter<BuyerWishlistOfferAdapter.OfferHolder> {
    private final List<String[]> offers;
    private final OnOfferClickListener listener;

    public interface OnOfferClickListener { void onOfferClick(String[] offer); }

    public BuyerWishlistOfferAdapter(List<String[]> offers, OnOfferClickListener listener) {
        this.offers = offers;
        this.listener = listener;
    }

    @NonNull @Override public OfferHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new OfferHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.buyer_wishlist_offer_layout, parent, false));
    }

    @Override public void onBindViewHolder(@NonNull OfferHolder holder, int position) {
        String[] offer = offers.get(position);
        holder.name.setText(offer[0]);
        holder.price.setText(offer[1]);
        holder.description.setText("Produk " + offer[2] + " · Fee " + offer[3]);
        holder.itemView.setOnClickListener(v -> listener.onOfferClick(offer));
    }

    @Override public int getItemCount() { return offers.size(); }

    static class OfferHolder extends RecyclerView.ViewHolder {
        final TextView name, price, description;
        OfferHolder(View view) {
            super(view);
            name = view.findViewById(R.id.textView20);
            price = view.findViewById(R.id.textView27);
            description = view.findViewById(R.id.textView28);
        }
    }
}
