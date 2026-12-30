package com.uas.jastipgo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.models.CartStoreModel;
import com.uas.jastipgo.R;
import com.uas.jastipgo.utils.CurrencyUtils;

import java.util.List;

public class CartStoreAdapter extends RecyclerView.Adapter<CartStoreAdapter.StoreViewHolder> {
    private final List<CartStoreModel> stores;
    private final CartProductAdapter.OnCartItemActionListener listener;

    public CartStoreAdapter(List<CartStoreModel> stores) {
        this(stores, null);
    }

    public CartStoreAdapter(List<CartStoreModel> stores, CartProductAdapter.OnCartItemActionListener listener) {
        this.stores = stores;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StoreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart_store_layout, parent, false);
        return new StoreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StoreViewHolder holder, int position) {
        CartStoreModel store = stores.get(position);
        holder.name.setText(store.getName());
        holder.info.setText(store.getInfo());
        long originalSubtotal;
        try {
            originalSubtotal = store.getSubtotal();
        } catch (ArithmeticException exception) {
            holder.subtotal.setText("Subtotal: -");
            holder.convertedSubtotal.setText("Subtotal IDR: -");
            holder.jastiperFee.setText("Service Fee (" + CurrencyUtils.formatPercentage(store.getServiceFeeBps()) + "): -");
            holder.total.setText("Total IDR: -");
            holder.products.setLayoutManager(new LinearLayoutManager(holder.itemView.getContext()));
            holder.products.setAdapter(new CartProductAdapter(store.getProducts(), listener));
            return;
        }
        holder.subtotal.setText("Subtotal: " + CurrencyUtils.formatPrice(originalSubtotal, store.getCurrencyCode()));
        if (store.getExchangeRate() == null) {
            String status = store.isRateFailed() ? "Kurs gagal dimuat" : "Memuat kurs...";
            holder.convertedSubtotal.setText("Subtotal IDR: " + status);
            holder.jastiperFee.setText("Service Fee (" + CurrencyUtils.formatPercentage(store.getServiceFeeBps()) + "): -");
            holder.total.setText("Total IDR: -");
        } else {
            try {
                holder.convertedSubtotal.setText("Subtotal IDR: " + CurrencyUtils.formatPrice(store.getConvertedSubtotal(), "IDR"));
                holder.jastiperFee.setText("Service fee (" + CurrencyUtils.formatPercentage(store.getServiceFeeBps()) + "): "
                        + CurrencyUtils.formatPrice(store.getServiceFee(), "IDR"));
                holder.total.setText("Total IDR: " + CurrencyUtils.formatPrice(store.getTotal(), "IDR"));
            } catch (ArithmeticException | IllegalArgumentException exception) {
                holder.convertedSubtotal.setText("Subtotal IDR: -");
                holder.jastiperFee.setText("Service Fee (" + CurrencyUtils.formatPercentage(store.getServiceFeeBps()) + "): -");
                holder.total.setText("Total IDR: -");
            }
        }
        holder.products.setLayoutManager(new LinearLayoutManager(holder.itemView.getContext()));
        holder.products.setAdapter(new CartProductAdapter(store.getProducts(), listener));
    }

    @Override
    public int getItemCount() {
        return stores.size();
    }

    static class StoreViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView info;
        final TextView subtotal;
        final TextView convertedSubtotal;
        final TextView jastiperFee;
        final TextView total;
        final RecyclerView products;

        StoreViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvCartStoreName);
            info = itemView.findViewById(R.id.tvCartStoreInfo);
            subtotal = itemView.findViewById(R.id.tvCartStoreSubtotal);
            convertedSubtotal = itemView.findViewById(R.id.tvCartStoreConvertedSubtotal);
            jastiperFee = itemView.findViewById(R.id.tvFeeJastiper);
            total = itemView.findViewById(R.id.tvCartStoreTotal);
            products = itemView.findViewById(R.id.recyclerViewCartProducts);
        }
    }
}
