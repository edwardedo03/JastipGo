package com.uas.jastipgo.buyer.fragments;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.uas.jastipgo.adapters.OrderAdapter;
import com.uas.jastipgo.R;
import com.uas.jastipgo.buyer.activities.OrderDetailActivity;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderFragment extends Fragment {

    public OrderFragment() {

    }

    public static OrderFragment newInstance(String param1, String param2) {
        OrderFragment fragment = new OrderFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView2);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<Map<String, String>> processingOrders = Arrays.asList(
                order("#JG-240117", "Menunggu Pembayaran", "K-beauty Skincare Set", "Seoul", "Nadia", "2", "315.000"),
                order("#JG-240118", "Dibeli Jastiper", "Album K-pop Edisi Spesial", "Busan", "Budi Santoso", "1", "425.000"),
                order("#JG-240123", "Menunggu Pelunasan", "Serum Glow 30ml - Olive Young", "Seoul", "Hafiz Kurniawan", "1", "237.400"));
        List<Map<String, String>> completedOrders = Arrays.asList(
                order("#JG-240119", "Pesanan Diterima", "Matcha Kit Kat +2 lainnya", "Tokyo", "Rina", "3", "185.000"),
                order("#JG-240120", "Selesai", "Sandal Zori Handmade", "Kyoto", "Dimas", "1", "275.000"));
        List<Map<String, String>> cancelledOrders = Arrays.asList(
                order("#JG-240121", "Dibatalkan", "Jaket Vintage Jepang", "Osaka", "Ayu", "1", "560.000"),
                order("#JG-240122", "Dibatalkan", "Lip Tint Set", "Seoul", "Nadia", "2", "210.000"));
        List<List<Map<String, String>>> ordersByTab = Arrays.asList(
                processingOrders, completedOrders, cancelledOrders);
        OrderAdapter adapter = new OrderAdapter(processingOrders, this::openOrderDetail);
        recyclerView.setAdapter(adapter);

        TextView[] labels = {
                view.findViewById(R.id.textView107),
                view.findViewById(R.id.textView108),
                view.findViewById(R.id.textView88)
        };
        LinearLayout[] tabs = new LinearLayout[labels.length];
        for (int i = 0; i < labels.length; i++) {
            tabs[i] = (LinearLayout) labels[i].getParent();
            tabs[i].setClickable(true);
            tabs[i].setFocusable(true);
        }
        View[] indicators = {
                view.findViewById(R.id.view7),
                view.findViewById(R.id.view8),
                view.findViewById(R.id.view6)
        };
        updateSelectedTab(0, tabs, labels, indicators);

        for (int i = 0; i < tabs.length; i++) {
            final int tabIndex = i;
            tabs[i].setOnClickListener(tab -> {
                adapter.setOrders(ordersByTab.get(tabIndex));
                updateSelectedTab(tabIndex, tabs, labels, indicators);
            });
        }
    }

    private void openOrderDetail(Map<String, String> order) {
        Intent intent = new Intent(requireContext(), OrderDetailActivity.class);
        intent.putExtra("order_number", order.get("nomor"));
        intent.putExtra("order_status", order.get("label_status"));
        intent.putExtra("order_summary", order.get("ringkasan"));
        intent.putExtra("order_city", order.get("kota"));
        intent.putExtra("order_jastiper", order.get("jastiper"));
        intent.putExtra("order_quantity", order.get("kuantitas"));
        intent.putExtra("order_total", order.get("total"));
        startActivity(intent);
    }

    private void updateSelectedTab(int selectedIndex, LinearLayout[] tabs,
                                   TextView[] labels, View[] indicators) {
        for (int i = 0; i < tabs.length; i++) {
            boolean selected = i == selectedIndex;
            tabs[i].setSelected(selected);
            tabs[i].setContentDescription(labels[i].getText()
                    + (selected ? ", dipilih" : ""));
            indicators[i].setVisibility(selected ? View.VISIBLE : View.INVISIBLE); // kalo lagi selected, indicatornya dibuat visible
        }
    }

    private static Map<String, String> order(String number, String status, String item,
                                              String city, String courier, String quantity,
                                              String total) {
        Map<String, String> data = new HashMap<>();
        data.put("nomor", number);
        data.put("label_status", status);
        data.put("ringkasan", item);
        data.put("kota", city);
        data.put("jastiper", courier);
        data.put("kuantitas", quantity);
        data.put("total", total);
        return data;
    }

}
