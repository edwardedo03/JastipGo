package com.uas.jastipgo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.models.CartProductModel;
import com.uas.jastipgo.R;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartProductAdapter extends RecyclerView.Adapter<CartProductAdapter.ProductViewHolder> {
    private final List<CartProductModel> products;

    public CartProductAdapter(List<CartProductModel> products) {
        this.products = products;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart_product_layout, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        CartProductModel product = products.get(position);
        holder.name.setText(product.getName());
        holder.originalPrice.setText(product.getOriginalPrice());
        holder.price.setText("Rp " + formatPrice(product.getPrice() * product.getQuantity()));
        holder.quantity.setText(String.valueOf(product.getQuantity()));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    private static String formatPrice(int price) {
        return NumberFormat.getNumberInstance(new Locale("id", "ID")).format(price);
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView originalPrice;
        final TextView price;
        final TextView quantity;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvCartProductName);
            originalPrice = itemView.findViewById(R.id.tvCartProductOriginalPrice);
            price = itemView.findViewById(R.id.tvCartProductPrice);
            quantity = itemView.findViewById(R.id.tvCartProductQuantity);
        }
    }
}
