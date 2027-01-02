package com.uas.jastipgo.jastiper.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.R;
import com.uas.jastipgo.adapters.OrderAdapter;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.jastiper.activities.JastiperOrderControllDetailActivity;
import com.uas.jastipgo.models.OrderItemModel;
import com.uas.jastipgo.models.SubOrderModel;
import com.uas.jastipgo.repositories.OrderRepository;
import com.uas.jastipgo.utils.SessionManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JastiperOrderFragment extends Fragment {
    private OrderRepository repository;
    private SessionManager session;
    private OrderAdapter adapter;
    private Spinner tripSpinner;
    private List<SubOrderModel> allOrders = new ArrayList<>();
    private final List<String> sourceKeys = new ArrayList<>();
    private int selectedStatusIndex;

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_jastiper_order, container, false);
    }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        repository = new OrderRepository(new DatabaseHelper(requireContext())); session = new SessionManager(requireContext());
        RecyclerView recycler = view.findViewById(R.id.recyclerViewJastiperOrders); recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new OrderAdapter(new ArrayList<>(), this::openOrderDetail); recycler.setAdapter(adapter);
        tripSpinner = view.findViewById(R.id.spinnerTrip);
        TextView[] labels = {view.findViewById(R.id.textProcess),view.findViewById(R.id.textComplete),view.findViewById(R.id.textCancelled)};
        LinearLayout[] tabs = {view.findViewById(R.id.tabProcess),view.findViewById(R.id.tabComplete),view.findViewById(R.id.tabCancelled)};
        View[] indicators = {view.findViewById(R.id.indicatorProcess),view.findViewById(R.id.indicatorComplete),view.findViewById(R.id.indicatorCancelled)};
        for (int i=0;i<tabs.length;i++) { final int index=i; tabs[i].setOnClickListener(v->{selectedStatusIndex=index;updateTabs(index,tabs,labels,indicators);render();}); }
        tripSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View item, int position, long id) { render(); }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        updateTabs(0,tabs,labels,indicators);
    }
    @Override public void onResume() {
        super.onResume(); if (repository == null) return;
        repository.expirePendingOrders(); allOrders = session.isLoggedIn() && session.isJastiper() ? repository.getSubOrdersByJastiper(session.getUserId()) : new ArrayList<>();
        LinkedHashMap<String,String> trips = new LinkedHashMap<>(); for (SubOrderModel sub : allOrders) trips.put(sourceKey(sub), repository.getSubOrderLabel(sub));
        sourceKeys.clear(); sourceKeys.addAll(trips.keySet()); List<String> names = new ArrayList<>(); names.add("Semua Pesanan"); names.addAll(trips.values());
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(), R.layout.dropdown_current_item, R.id.txtSpinner, names);
        spinnerAdapter.setDropDownViewResource(R.layout.dropdown_item); tripSpinner.setAdapter(spinnerAdapter); render();
    }
    private void render() {
        if (adapter == null) return; List<Map<String,String>> rows = new ArrayList<>();
        int selection = tripSpinner == null || tripSpinner.getSelectedItemPosition() <= 0 ? -1 : tripSpinner.getSelectedItemPosition()-1;
        for (SubOrderModel sub : allOrders) {
            if (selection >= 0 && (selection >= sourceKeys.size() || !sourceKeys.get(selection).equals(sourceKey(sub)))) continue;
            boolean complete = "COMPLETED".equals(sub.getStatus()); boolean cancelled = "CANCELLED".equals(sub.getStatus());
            if (selectedStatusIndex == 1 && !complete || selectedStatusIndex == 2 && !cancelled || selectedStatusIndex == 0 && (complete || cancelled)) continue;
            String paymentStatus = repository.getParentPaymentStatusForSubOrder(sub.getSubOrderId(), session.getUserId());
            int quantity=0; StringBuilder products = new StringBuilder();
            for (OrderItemModel item : repository.getItemsForJastiper(sub.getSubOrderId(), session.getUserId())) { quantity += (int)item.getQuantity(); if (products.length() > 0) products.append(", "); products.append(item.getProductName()); }
            Map<String,String> row = new HashMap<>(); row.put("sub_order_id",String.valueOf(sub.getSubOrderId())); row.put("parent_id",String.valueOf(sub.getParentOrderId()));
            row.put("tanggal",sub.getCreatedAt());
            row.put("nomor",repository.getParentOrderNumberForSubOrder(sub.getSubOrderId(),session.getUserId()));
            row.put("label_status", OrderRepository.statusLabel(sub.getStatus(), paymentStatus));
            row.put("ringkasan",products.toString()); row.put("kota",repository.getSubOrderLabel(sub));
            row.put("jastiper",repository.getUserName(repository.getBuyerIdForSubOrder(sub.getSubOrderId(),session.getUserId())));
            row.put("kuantitas",quantity+" produk"); row.put("total",String.format(java.util.Locale.US,"%,d",sub.getTotalAmount()));
            row.put("dp",String.format(java.util.Locale.US,"%,d",sub.getDpAmount())); rows.add(row);
        }
        adapter.setOrders(rows);
    }
    private String sourceKey(SubOrderModel sub) { return "WISHLIST".equals(sub.getSourceType()) ? "WISHLIST:"+sub.getWishlistOfferId() : "TRIP:"+sub.getTripId(); }
    private void openOrderDetail(Map<String,String> row) {
        Intent intent = new Intent(requireContext(), JastiperOrderControllDetailActivity.class);
        intent.putExtra(JastiperOrderControllDetailActivity.EXTRA_SUB_ORDER_ID, Long.parseLong(row.get("sub_order_id")));
        startActivity(intent);
    }
    private void updateTabs(int selected, LinearLayout[] tabs, TextView[] labels, View[] indicators) {
        for(int i=0;i<tabs.length;i++){boolean active=i==selected;tabs[i].setSelected(active);tabs[i].setContentDescription(labels[i].getText()+(active?", dipilih":""));indicators[i].setVisibility(active?View.VISIBLE:View.INVISIBLE);}
    }
}
