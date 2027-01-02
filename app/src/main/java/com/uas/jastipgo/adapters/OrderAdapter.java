package com.uas.jastipgo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.R;

import java.util.List;
import java.util.Map;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    public interface OnOrderClickListener {
        void onOrderClick(Map<String, String> order);
    }

    private List<Map<String, String>> orderList;
    private final OnOrderClickListener listener;

    public OrderAdapter(List<Map<String, String>> orderList) {
        this(orderList, null);
    }

    public OrderAdapter(List<Map<String, String>> orderList, OnOrderClickListener listener) {
        this.orderList = orderList;
        this.listener = listener;
    }

    public void setOrders(List<Map<String, String>> orderList) {
        this.orderList = orderList;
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
        Map<String, String> order = orderList.get(position);
        holder.tvOrderId.setText(order.get("nomor"));
        holder.tvStatus.setText(order.get("label_status"));
        holder.tvProductTitle.setText(order.get("ringkasan"));
        holder.tvDestination.setText(order.get("kota"));
        holder.tvJastiper.setText(order.get("jastiper"));
        holder.tvItemCount.setText(order.get("kuantitas"));
        holder.tvPrice.setText(order.get("total"));
        TextView dp = holder.itemView.findViewById(R.id.tvOrderDp);
        if (dp != null) {
            String value = order.get("dp");
            dp.setText(value == null ? "" : "DP: Rp " + value);
            dp.setVisibility(value == null ? View.GONE : View.VISIBLE);
        }
        TextView date = holder.itemView.findViewById(R.id.tvOrderDate);
        if (date != null) {
            String orderDate = order.get("tanggal");
            date.setText(orderDate == null ? "" : "Dibuat " + orderDate);
            date.setVisibility(orderDate == null ? View.GONE : View.VISIBLE);
        }
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOrderClick(order);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvStatus, tvProductTitle, tvDestination, tvJastiper, tvItemCount, tvPrice;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.textView45);
            tvStatus = itemView.findViewById(R.id.textView46);
            tvProductTitle = itemView.findViewById(R.id.textView47);
            tvDestination = itemView.findViewById(R.id.textView63);
            tvJastiper = itemView.findViewById(R.id.textView62);
            tvItemCount = itemView.findViewById(R.id.textView48);
            tvPrice = itemView.findViewById(R.id.textView54);
        }
    }
}
