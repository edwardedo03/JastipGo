package com.uas.jastipgo;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<OrderModel> orderList;
    private final OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(OrderModel order);
    }

    public OrderAdapter(List<OrderModel> orderList, OnOrderClickListener listener) {
        this.orderList = orderList;
        this.listener = listener;
    }

    public void updateData(List<OrderModel> newOrders) {
        this.orderList = newOrders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_list_layout, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderModel order = orderList.get(position);
        Context context = holder.itemView.getContext();

        if (holder.tvOrderId != null) {
            holder.tvOrderId.setText(order.getOrderId());
        }
        if (holder.tvStatus != null) {
            String status = order.getStatus() != null ? order.getStatus() : "";
            holder.tvStatus.setText(status);

            int chipColorRes;
            int textColorRes = R.color.text_on_accent;
            if ("Dibatalkan".equalsIgnoreCase(status) || "Refund".equalsIgnoreCase(status)) {
                chipColorRes = R.color.danger;
            } else if ("Selesai".equalsIgnoreCase(status)) {
                chipColorRes = R.color.brand_main;
                textColorRes = R.color.brand_main_text;
            } else {
                chipColorRes = R.color.accent;
            }

            ViewCompat.setBackgroundTintList(
                    holder.tvStatus,
                    ColorStateList.valueOf(ContextCompat.getColor(context, chipColorRes))
            );
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, textColorRes));
        }
        if (holder.tvItemName != null) {
            holder.tvItemName.setText(order.getItemName());
        }
        if (holder.tvCity != null) {
            holder.tvCity.setText(order.getCity());
        }
        if (holder.tvJastiper != null) {
            holder.tvJastiper.setText(order.getJastiperName());
        }
        if (holder.tvItemCount != null) {
            holder.tvItemCount.setText(String.valueOf(order.getItemCount()));
        }
        if (holder.tvTotal != null) {
            holder.tvTotal.setText(BuyerFormatUtils.formatRupiah(order.getTotal()));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOrderClick(order);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList != null ? orderList.size() : 0;
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvStatus, tvItemName, tvCity, tvJastiper, tvItemCount, tvTotal;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.textView45);
            tvStatus = itemView.findViewById(R.id.textView46);
            tvItemName = itemView.findViewById(R.id.textView47);
            tvCity = itemView.findViewById(R.id.textView63);
            tvJastiper = itemView.findViewById(R.id.textView62);
            tvItemCount = itemView.findViewById(R.id.textView48);
            tvTotal = itemView.findViewById(R.id.textView54);
        }
    }
}
