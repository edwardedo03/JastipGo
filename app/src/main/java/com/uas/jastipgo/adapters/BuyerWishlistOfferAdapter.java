package com.uas.jastipgo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.uas.jastipgo.R;
import com.uas.jastipgo.models.WishlistOfferModel;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.LocalImageStorage;
import java.io.File;
import java.util.List;

public class BuyerWishlistOfferAdapter extends RecyclerView.Adapter<BuyerWishlistOfferAdapter.OfferHolder> {
    private final List<WishlistOfferModel> offers;
    private final OnOfferClickListener listener;
    public interface OnOfferClickListener { void onOfferClick(WishlistOfferModel offer); }
    public BuyerWishlistOfferAdapter(List<WishlistOfferModel> offers, OnOfferClickListener listener) { this.offers=offers; this.listener=listener; }
    @NonNull @Override public OfferHolder onCreateViewHolder(@NonNull ViewGroup parent,int type) {
        return new OfferHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.buyer_wishlist_offer_layout,parent,false));
    }
    @Override public void onBindViewHolder(@NonNull OfferHolder h,int position) {
        WishlistOfferModel offer=offers.get(position);
        h.name.setText(offer.getJastiperName());
        h.price.setText(CurrencyUtils.formatPrice(offer.getProductPriceOriginal(),offer.getCurrencyCode()));
        h.fee.setText(CurrencyUtils.formatPrice(offer.getServiceFee(),"IDR"));
        h.description.setText("Total " + CurrencyUtils.formatPrice(offer.getOfferedPrice(),"IDR") + " · Kurs " + offer.getExchangeRate()+" · "+offer.getStatus());
        File image=LocalImageStorage.file(h.itemView.getContext(),offer.getImagePath());
        if(image!=null&&image.isFile())h.photo.setImageURI(android.net.Uri.fromFile(image));else h.photo.setImageResource(R.drawable.ic_launcher_background);
        h.itemView.setOnClickListener(v -> listener.onOfferClick(offer));
    }
    @Override public int getItemCount(){return offers.size();}
    static class OfferHolder extends RecyclerView.ViewHolder {
        final TextView name,price,fee,description; final android.widget.ImageView photo;
        OfferHolder(View v){super(v);name=v.findViewById(R.id.textView20);price=v.findViewById(R.id.textView27);fee=v.findViewById(R.id.textView35);description=v.findViewById(R.id.textView28);photo=v.findViewById(R.id.imageView39);}
    }
}
