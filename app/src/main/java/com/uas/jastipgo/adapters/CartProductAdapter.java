package com.uas.jastipgo.adapters;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.R;
import com.uas.jastipgo.models.CartProductModel;
import com.uas.jastipgo.utils.LocalImageStorage;

import java.io.File;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartProductAdapter extends RecyclerView.Adapter<CartProductAdapter.ProductViewHolder> {
    public interface OnCartItemActionListener {
        void onQuantityChanged(CartProductModel product, int quantity);
        void onRemove(CartProductModel product);
    }

    private final List<CartProductModel> products;
    private final OnCartItemActionListener listener;

    public CartProductAdapter(List<CartProductModel> products) {
        this(products, null);
    }

    public CartProductAdapter(List<CartProductModel> products, OnCartItemActionListener listener) {
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ProductViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart_product_layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        CartProductModel product = products.get(position);
        holder.name.setText(product.getName());
        holder.originalPrice.setText("Rp " + formatPrice(product.getPrice()));
        holder.stock.setText("Stok: " + product.getStock());
        holder.price.setText("Subtotal: Rp " + formatPrice(product.getSubtotal()));
        holder.quantity.setText(String.valueOf(product.getQuantity()));
        File image = LocalImageStorage.file(holder.itemView.getContext(), product.getImagePath());
        if (image != null && image.isFile()) holder.image.setImageURI(Uri.fromFile(image));
        else holder.image.setImageResource(R.drawable.ic_launcher_foreground);

        holder.increase.setEnabled(product.getQuantity() < product.getStock());
        holder.increase.setAlpha(holder.increase.isEnabled() ? 1f : 0.45f);
        holder.increase.setOnClickListener(view -> {
            if (product.getQuantity() >= product.getStock()) {
                Toast.makeText(view.getContext(), "Jumlah sudah mencapai stok tersedia", Toast.LENGTH_SHORT).show();
            } else if (listener != null) listener.onQuantityChanged(product, product.getQuantity() + 1);
        });
        holder.decrease.setOnClickListener(view -> {
            if (listener == null) return;
            if (product.getQuantity() == 1) {
                new AlertDialog.Builder(view.getContext())
                        .setMessage("Hapus produk ini dari keranjang?")
                        .setNegativeButton("Batal", null)
                        .setPositiveButton("Hapus", (dialog, which) -> listener.onRemove(product))
                        .show();
            } else listener.onQuantityChanged(product, product.getQuantity() - 1);
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    private static String formatPrice(long price) {
        return NumberFormat.getNumberInstance(new Locale("id", "ID")).format(price);
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView name, originalPrice, stock, price, quantity, decrease, increase;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.ivCartProduct);
            name = itemView.findViewById(R.id.tvCartProductName);
            originalPrice = itemView.findViewById(R.id.tvCartProductOriginalPrice);
            stock = itemView.findViewById(R.id.tvCartProductStock);
            price = itemView.findViewById(R.id.tvCartProductPrice);
            quantity = itemView.findViewById(R.id.tvCartProductQuantity);
            decrease = itemView.findViewById(R.id.btnDecreaseCartProduct);
            increase = itemView.findViewById(R.id.btnIncreaseCartProduct);
        }
    }
}
