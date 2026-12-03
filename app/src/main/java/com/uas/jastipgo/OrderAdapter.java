package com.uas.jastipgo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<OrderModel> orderList;

    public OrderAdapter(List<OrderModel> orderList) {
        this.orderList = orderList;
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
        holder.tvOrderId.setText(order.getOrderId());
        holder.tvStatus.setText(order.getStatus());
        holder.tvProductTitle.setText(order.getProductTitle());
        holder.tvDestination.setText(order.getDestination());
        holder.tvJastiper.setText(order.getJastiper());
        holder.tvItemCount.setText(order.getItemCount());
        holder.tvPrice.setText(order.getPrice());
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
