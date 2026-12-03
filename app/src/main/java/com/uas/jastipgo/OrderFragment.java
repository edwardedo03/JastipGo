package com.uas.jastipgo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class OrderFragment extends Fragment {

    private static final int TAB_PROSES = 0;
    private static final int TAB_SELESAI = 1;
    private static final int TAB_DIBATALKAN = 2;

    private int currentTab = TAB_PROSES;
    private RecyclerView recyclerViewOrders;
    private TextView tvEmptyOrders;
    private TextView tvTabProses, tvTabSelesai, tvTabDibatalkan;
    private View indicatorProses, indicatorSelesai, indicatorDibatalkan;
    private OrderAdapter orderAdapter;

    public OrderFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.imageView15);
        tvTabProses = view.findViewById(R.id.textView107);
        tvTabSelesai = view.findViewById(R.id.textView108);
        tvTabDibatalkan = view.findViewById(R.id.textView88);
        indicatorProses = view.findViewById(R.id.view7);
        indicatorSelesai = view.findViewById(R.id.view8);
        indicatorDibatalkan = view.findViewById(R.id.view6);
        recyclerViewOrders = view.findViewById(R.id.recyclerView2);
        tvEmptyOrders = view.findViewById(R.id.tvEmptyOrders);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).openHomeTab();
                } else {
                    requireActivity().getOnBackPressedDispatcher().onBackPressed();
                }
            });
        }

        if (recyclerViewOrders != null) {
            recyclerViewOrders.setLayoutManager(new LinearLayoutManager(getContext()));
            orderAdapter = new OrderAdapter(new ArrayList<>(), order -> {
                // TODO: Buka halaman detail pesanan saat sudah dibuat oleh anggota tim
                Toast.makeText(getContext(), "Detail pesanan " + order.getOrderId(), Toast.LENGTH_SHORT).show();
            });
            recyclerViewOrders.setAdapter(orderAdapter);
        }

        View tabProsesContainer = view.findViewById(R.id.tabProses);
        View tabSelesaiContainer = view.findViewById(R.id.tabSelesai);
        View tabDibatalkanContainer = view.findViewById(R.id.tabDibatalkan);

        if (tabProsesContainer != null) {
            tabProsesContainer.setOnClickListener(v -> selectTab(TAB_PROSES));
        } else if (tvTabProses != null) {
            tvTabProses.setOnClickListener(v -> selectTab(TAB_PROSES));
        }

        if (tabSelesaiContainer != null) {
            tabSelesaiContainer.setOnClickListener(v -> selectTab(TAB_SELESAI));
        } else if (tvTabSelesai != null) {
            tvTabSelesai.setOnClickListener(v -> selectTab(TAB_SELESAI));
        }

        if (tabDibatalkanContainer != null) {
            tabDibatalkanContainer.setOnClickListener(v -> selectTab(TAB_DIBATALKAN));
        } else if (tvTabDibatalkan != null) {
            tvTabDibatalkan.setOnClickListener(v -> selectTab(TAB_DIBATALKAN));
        }

        selectTab(currentTab);
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshOrders();
    }

    private void selectTab(int tab) {
        currentTab = tab;
        updateTabUI();
        refreshOrders();
    }

    private void updateTabUI() {
        if (!isAdded()) return;
        int activeColor = ContextCompat.getColor(requireContext(), R.color.accent);
        int inactiveColor = ContextCompat.getColor(requireContext(), R.color.text_secondary);
        int inactiveIndicator = ContextCompat.getColor(requireContext(), R.color.accent_soft);

        applyTabStyle(tvTabProses, indicatorProses, currentTab == TAB_PROSES, activeColor, inactiveColor, inactiveIndicator);
        applyTabStyle(tvTabSelesai, indicatorSelesai, currentTab == TAB_SELESAI, activeColor, inactiveColor, inactiveIndicator);
        applyTabStyle(tvTabDibatalkan, indicatorDibatalkan, currentTab == TAB_DIBATALKAN, activeColor, inactiveColor, inactiveIndicator);
    }

    private void applyTabStyle(TextView tvTab, View indicator, boolean isActive,
                               int activeColor, int inactiveColor, int inactiveIndicator) {
        if (tvTab != null) {
            tvTab.setTextColor(isActive ? activeColor : inactiveColor);
        }
        if (indicator != null) {
            indicator.setVisibility(View.VISIBLE);
            indicator.setBackgroundColor(isActive ? activeColor : inactiveIndicator);
        }
    }

    private void refreshOrders() {
        if (orderAdapter == null) return;

        List<OrderModel> allOrders = BuyerDummyData.getOrders();
        List<OrderModel> filtered = new ArrayList<>();

        for (OrderModel order : allOrders) {
            String status = order.getStatus();
            if (currentTab == TAB_PROSES && isProsesStatus(status)) {
                filtered.add(order);
            } else if (currentTab == TAB_SELESAI && "Selesai".equalsIgnoreCase(status)) {
                filtered.add(order);
            } else if (currentTab == TAB_DIBATALKAN && isDibatalkanStatus(status)) {
                filtered.add(order);
            }
        }

        orderAdapter.updateData(filtered);

        if (tvEmptyOrders != null && recyclerViewOrders != null) {
            if (filtered.isEmpty()) {
                tvEmptyOrders.setVisibility(View.VISIBLE);
                recyclerViewOrders.setVisibility(View.GONE);
            } else {
                tvEmptyOrders.setVisibility(View.GONE);
                recyclerViewOrders.setVisibility(View.VISIBLE);
            }
        }
    }

    private boolean isProsesStatus(String status) {
        return "Menunggu DP".equalsIgnoreCase(status)
                || "Dibeli".equalsIgnoreCase(status)
                || "Menunggu Pelunasan".equalsIgnoreCase(status)
                || "Dalam Perjalanan".equalsIgnoreCase(status)
                || "Dikirim".equalsIgnoreCase(status);
    }

    private boolean isDibatalkanStatus(String status) {
        return "Dibatalkan".equalsIgnoreCase(status)
                || "Refund".equalsIgnoreCase(status);
    }
}
