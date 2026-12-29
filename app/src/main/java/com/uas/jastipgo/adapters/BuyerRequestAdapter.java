package com.uas.jastipgo.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.models.BuyerRequestModel;
import com.uas.jastipgo.R;
import com.uas.jastipgo.jastiper.activities.JastiperRequestDetailActivity;

import java.util.List;

public class BuyerRequestAdapter extends RecyclerView.Adapter<BuyerRequestAdapter.RequestViewHolder> {
    private final List<BuyerRequestModel> requests;

    public BuyerRequestAdapter(List<BuyerRequestModel> requests) {
        this.requests = requests;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.jastiper_request_item_layout, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        BuyerRequestModel request = requests.get(position);
        holder.cityImage.setImageResource(request.getCityImage());
        holder.productName.setText(request.getProductName());
        holder.buyerName.setText("Diminta oleh " + request.getBuyerName());
        holder.city.setText(request.getCity());
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), JastiperRequestDetailActivity.class);
            intent.putExtra(JastiperRequestDetailActivity.EXTRA_PRODUCT_NAME, request.getProductName());
            intent.putExtra(JastiperRequestDetailActivity.EXTRA_BUYER_NAME, request.getBuyerName());
            intent.putExtra(JastiperRequestDetailActivity.EXTRA_CITY, request.getCity());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        final ImageView cityImage;
        final TextView productName;
        final TextView buyerName;
        final TextView city;

        RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            cityImage = itemView.findViewById(R.id.imageRequestCity);
            productName = itemView.findViewById(R.id.textRequestProduct);
            buyerName = itemView.findViewById(R.id.textRequestBuyer);
            city = itemView.findViewById(R.id.textRequestCity);
        }
    }
}
