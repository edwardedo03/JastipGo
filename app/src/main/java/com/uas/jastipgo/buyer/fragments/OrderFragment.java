package com.uas.jastipgo.buyer.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.R;
import com.uas.jastipgo.adapters.OrderAdapter;
import com.uas.jastipgo.buyer.activities.OrderDetailActivity;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.OrderModel;
import com.uas.jastipgo.models.OrderItemModel;
import com.uas.jastipgo.models.SubOrderModel;
import com.uas.jastipgo.repositories.OrderRepository;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.SessionManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderFragment extends Fragment {
    private OrderRepository repository;
    private SessionManager session;
    private OrderAdapter adapter;
    private int selectedTab;
    private List<OrderModel> orders = new ArrayList<>();
    private LinearLayout[] tabs;
    private TextView[] labels;
    private View[] indicators;

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_order, container, false);
    }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        repository = new OrderRepository(new DatabaseHelper(requireContext())); session = new SessionManager(requireContext());
        RecyclerView recycler = view.findViewById(R.id.recyclerView2); recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new OrderAdapter(new ArrayList<>(), this::openOrderDetail); recycler.setAdapter(adapter);
        labels = new TextView[]{view.findViewById(R.id.textView107), view.findViewById(R.id.textView108), view.findViewById(R.id.textView88)};
        tabs = new LinearLayout[labels.length]; indicators = new View[]{view.findViewById(R.id.view7), view.findViewById(R.id.view8), view.findViewById(R.id.view6)};
        for (int i=0;i<labels.length;i++) { tabs[i]=(LinearLayout)labels[i].getParent(); final int index=i; tabs[i].setOnClickListener(v->{selectedTab=index;updateTabs();render();}); }
        updateTabs();
    }
    @Override public void onResume() { super.onResume(); if (repository != null) { repository.expirePendingOrders(); orders = session.isLoggedIn() && session.isBuyer() ? repository.getOrdersByBuyer(session.getUserId()) : new ArrayList<>(); render(); } }
    private void render() {
        if (adapter == null) return;
        List<Map<String,String>> rows = new ArrayList<>();
        for (OrderModel order : orders) {
            boolean cancelled = "CANCELLED".equals(order.getOrderStatus()) || "EXPIRED".equals(order.getOrderStatus());
            boolean complete = "COMPLETED".equals(order.getOrderStatus());
            if (selectedTab == 1 && !complete || selectedTab == 2 && !cancelled || selectedTab == 0 && (complete || cancelled)) continue;
            List<SubOrderModel> subs = repository.getSubOrders(order.getOrderId(), session.getUserId()); int count=0;
            for (SubOrderModel sub : subs) for (OrderItemModel item : repository.getItemsForBuyer(sub.getSubOrderId(), session.getUserId())) count += (int)item.getQuantity();
            Map<String,String> row = new HashMap<>(); row.put("parent_id",String.valueOf(order.getOrderId())); row.put("nomor",order.getOrderNumber()); row.put("tanggal",order.getCreatedAt());
            row.put("label_status",statusLabel(order)); row.put("ringkasan",subs.size()+" pesanan"); row.put("kota",CurrencyUtils.formatPrice(order.getTotalAmount(),"IDR"));
            row.put("jastiper",count+" produk"); row.put("kuantitas",subs.size()+" pesanan · "+count+" produk"); row.put("total",String.format(java.util.Locale.US,"%,d",order.getTotalAmount())); rows.add(row);
            row.put("dp",String.format(java.util.Locale.US,"%,d",order.getDpAmount()));
        }
        adapter.setOrders(rows);
    }
    private String statusLabel(OrderModel order) {
        if ("EXPIRED".equals(order.getOrderStatus())) return "Kedaluwarsa";
        if ("CANCELLED".equals(order.getOrderStatus())) return "Dibatalkan";
        if ("PAID".equals(order.getPaymentStatus())) return "Lunas";
        if ("DP_PENDING_VERIFICATION".equals(order.getPaymentStatus()) || "FULL_PAYMENT_PENDING_VERIFICATION".equals(order.getPaymentStatus())) return "Menunggu Verifikasi";
        if ("WAITING_FULL_PAYMENT".equals(order.getPaymentStatus()))
            return repository.isReadyForRemainder(order.getOrderId()) ? "Menunggu Pelunasan" : "Menunggu struk jastiper";
        if ("DP_PAID".equals(order.getPaymentStatus())) return "DP Terverifikasi";
        return "Menunggu DP";
    }
    private void openOrderDetail(Map<String,String> order) {
        Intent intent = new Intent(requireContext(), OrderDetailActivity.class);
        intent.putExtra(OrderDetailActivity.EXTRA_PARENT_ORDER_ID, Long.parseLong(order.get("parent_id")));
        startActivity(intent);
    }
    private void updateTabs() {
        if (tabs == null) return;
        for (int i=0;i<tabs.length;i++) { boolean selected=i==selectedTab; tabs[i].setSelected(selected); tabs[i].setContentDescription(labels[i].getText()+(selected?", dipilih":"")); indicators[i].setVisibility(selected?View.VISIBLE:View.INVISIBLE); }
    }
}
