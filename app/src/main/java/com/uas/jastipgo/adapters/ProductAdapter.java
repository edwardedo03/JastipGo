package com.uas.jastipgo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.net.Uri;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.models.ProductModel;
import com.uas.jastipgo.R;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.CurrencyUtils;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<ProductModel> productList;
    private OnProductClickListener listener;
    private final String currencyCode;

    public interface OnProductClickListener {
        void onProductClick(ProductModel product);
    }

    public ProductAdapter(List<ProductModel> productList, OnProductClickListener listener) {
        this(productList, listener, "IDR");
    }

    public ProductAdapter(List<ProductModel> productList, OnProductClickListener listener, String currencyCode) {
        this.productList = productList;
        this.listener = listener;
        this.currencyCode = CurrencyUtils.isSupportedCurrency(currencyCode) ? currencyCode : "IDR";
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_catalog_layout, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        ProductModel product = productList.get(position);
        holder.tvTitle.setText(product.getProductName());
        holder.tvCurrency.setText(CurrencyUtils.getCurrencySymbol(currencyCode));
        holder.tvPrice.setText(java.text.NumberFormat.getIntegerInstance(new java.util.Locale("id", "ID"))
                .format(product.getPrice()));
        holder.tvDescription.setText(product.getDescription() == null || product.getDescription().trim().isEmpty()
                ? "Belum ada deskripsi" : product.getDescription());
        holder.tvStock.setText("Stok: " + product.getStock());
        java.io.File image = LocalImageStorage.file(holder.itemView.getContext(), product.getImagePath());
        if (image != null && image.isFile()) holder.ivImage.setImageURI(Uri.fromFile(image));
        else holder.ivImage.setImageDrawable(null);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductClick(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvPrice, tvCurrency, tvDescription, tvStock;
        ImageView ivImage;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.textView40);
            tvPrice = itemView.findViewById(R.id.textView41);
            tvCurrency = itemView.findViewById(R.id.textView44);
            tvDescription = itemView.findViewById(R.id.tvProductDescription);
            tvStock = itemView.findViewById(R.id.tvProductStock);
            ivImage = itemView.findViewById(R.id.imageView19);
        }
    }
}
