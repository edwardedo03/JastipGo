package com.uas.jastipgo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.R;
import com.uas.jastipgo.models.WishlistModel;
import com.uas.jastipgo.utils.LocalImageStorage;
import java.io.File;

import java.util.ArrayList;

public class WishlistDetailAdapter extends RecyclerView.Adapter<WishlistDetailAdapter.WishlistViewHolder> {
    private ArrayList<WishlistModel> items;
    private final TextView emptyState;
    private final OnWishlistClickListener listener;

    public interface OnWishlistClickListener {
        void onWishlistClick(WishlistModel item);
    }

    public WishlistDetailAdapter(ArrayList<WishlistModel> items, TextView emptyState) {
        this(items, emptyState, null);
    }

    public WishlistDetailAdapter(ArrayList<WishlistModel> items, TextView emptyState, OnWishlistClickListener listener) {
        this.items = items;
        this.emptyState = emptyState;
        this.listener = listener;
        updateEmptyState();
    }

    public void setItems(ArrayList<WishlistModel> items) {
        this.items = items;
        notifyDataSetChanged();
        updateEmptyState();
    }

    @NonNull
    @Override
    public WishlistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.wishlist_detail_item, parent, false);
        return new WishlistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WishlistViewHolder holder, int position) {
        WishlistModel item = items.get(position);
        holder.title.setText(item.getTitle());
        holder.country.setText(item.getCountry());
        holder.offerCount.setText(item.getOfferCount() + " penawaran");
        File image = LocalImageStorage.file(holder.itemView.getContext(), item.getImagePath());
        if (image != null && image.isFile()) holder.photo.setImageURI(android.net.Uri.fromFile(image));
        else holder.photo.setImageResource(R.drawable.ic_launcher_background);
        holder.itemView.setOnClickListener(view -> {
            int itemPosition = holder.getBindingAdapterPosition();
            if (listener != null && itemPosition != RecyclerView.NO_POSITION) listener.onWishlistClick(items.get(itemPosition));
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private void updateEmptyState() {
        emptyState.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    static class WishlistViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView country;
        final TextView offerCount;
        final android.widget.ImageView photo;

        WishlistViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textWishlistTitle);
            country = itemView.findViewById(R.id.textWishlistCountry);
            offerCount = itemView.findViewById(R.id.textWishlistOffers);
            photo = itemView.findViewById(R.id.imageWishlistProduct);
        }
    }
}
