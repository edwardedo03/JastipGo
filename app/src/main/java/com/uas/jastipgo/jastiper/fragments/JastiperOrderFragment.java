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

import com.uas.jastipgo.adapters.OrderAdapter;
import com.uas.jastipgo.jastiper.activities.JastiperOrderControllDetailActivity;
import com.uas.jastipgo.R;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JastiperOrderFragment extends Fragment {

    private static final List<String> TRIPS = Arrays.asList(
            "Seoul, 12 Des 2026", "Tokyo, 18 Des 2026", "Paris, 22 Des 2026");

    private int selectedStatusIndex;

    public JastiperOrderFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_jastiper_order, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        selectedStatusIndex = 0;

        List<List<List<Map<String, String>>>> ordersByTrip = createDummyOrders();
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewJastiperOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        OrderAdapter adapter = new OrderAdapter(ordersByTrip.get(0).get(0), this::openOrderDetail);
        recyclerView.setAdapter(adapter);

        Spinner tripSpinner = view.findViewById(R.id.spinnerTrip);
        ArrayAdapter<String> tripAdapter = new ArrayAdapter<>(requireContext(),
                R.layout.dropdown_current_item, TRIPS) {
            @NonNull
            @Override
            public View getView(int position, View convertView,
                                @NonNull ViewGroup parent) {

                View view = LayoutInflater.from(requireContext())
                        .inflate(R.layout.dropdown_current_item, parent, false);

                TextView text = view.findViewById(R.id.txtSpinner);
                text.setText(getItem(position));

                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView,
                                        @NonNull ViewGroup parent) {

                View view = LayoutInflater.from(requireContext())
                        .inflate(R.layout.dropdown_item, parent, false);

                TextView text = (TextView) view;
                text.setText(getItem(position));

                return view;
            }
        };
        tripAdapter.setDropDownViewResource(R.layout.dropdown_item);
        tripSpinner.setAdapter(tripAdapter);

        TextView[] labels = {
                view.findViewById(R.id.textProcess),
                view.findViewById(R.id.textComplete),
                view.findViewById(R.id.textCancelled)
        };
        LinearLayout[] tabs = {
                view.findViewById(R.id.tabProcess),
                view.findViewById(R.id.tabComplete),
                view.findViewById(R.id.tabCancelled)
        };
        View[] indicators = {
                view.findViewById(R.id.indicatorProcess),
                view.findViewById(R.id.indicatorComplete),
                view.findViewById(R.id.indicatorCancelled)
        };
        updateSelectedTab(0, tabs, labels, indicators);

        for (int i = 0; i < tabs.length; i++) {
            final int statusIndex = i;
            tabs[i].setOnClickListener(tab -> {
                selectedStatusIndex = statusIndex;
                adapter.setOrders(ordersByTrip.get(tripSpinner.getSelectedItemPosition())
                        .get(selectedStatusIndex));
                updateSelectedTab(statusIndex, tabs, labels, indicators);
            });
        }

        tripSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View item, int position, long id) {
                adapter.setOrders(ordersByTrip.get(position).get(selectedStatusIndex));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void openOrderDetail(Map<String, String> order) {
        Intent intent = new Intent(requireContext(), JastiperOrderControllDetailActivity.class);
        intent.putExtra("order_number", order.get("nomor"));
        intent.putExtra("order_status", order.get("label_status"));
        intent.putExtra("order_summary", order.get("ringkasan"));
        // Di sisi jastiper, key "jastiper" berisi nama pembeli
        intent.putExtra("order_customer", order.get("jastiper"));
        intent.putExtra("order_city", order.get("kota"));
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
            indicators[i].setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
        }
    }

    private static List<List<List<Map<String, String>>>> createDummyOrders() {
        return Arrays.asList(
                Arrays.asList(
                        Arrays.asList(
                                order("#JG-S101", "Menunggu Pembayaran", "K-beauty Skincare Set", "Seoul", "Nadia", "2", "315.000"),
                                order("#JG-S102", "Dibeli Jastiper", "Album K-pop Edisi Spesial", "Seoul", "Budi Santoso", "1", "425.000")),
                        Arrays.asList(order("#JG-S103", "Pesanan Diterima", "Matcha Snack Box", "Seoul", "Rina", "3", "185.000")),
                        Arrays.asList(order("#JG-S104", "Dibatalkan", "Jaket Vintage Korea", "Seoul", "Ayu", "1", "560.000"))
                ),
                Arrays.asList(
                        Arrays.asList(
                                order("#JG-T201", "Dibeli Jastiper", "Album Edisi Terbatas", "Tokyo", "Salsa", "2", "390.000"),
                                order("#JG-T202", "Dalam Perjalanan", "Camilan Jepang +1 lainnya", "Tokyo", "Rafi", "4", "220.000")),
                        Arrays.asList(order("#JG-T203", "Pesanan Diterima", "Figure Koleksi", "Tokyo", "Nina", "1", "610.000")),
                        Arrays.asList(order("#JG-T204", "Dibatalkan", "Tas Kanvas", "Tokyo", "Dewi", "1", "175.000"))
                ),
                Arrays.asList(
                        Arrays.asList(
                                order("#JG-P301", "Menunggu Pembayaran", "Parfum Prancis", "Paris", "Maya", "1", "720.000"),
                                order("#JG-P302", "Dibeli Jastiper", "Cokelat Artisan +2 lainnya", "Paris", "Ardi", "3", "340.000")),
                        Arrays.asList(order("#JG-P303", "Pesanan Diterima", "Syal Wol", "Paris", "Tari", "1", "485.000")),
                        Arrays.asList(order("#JG-P304", "Dibatalkan", "Gantungan Kunci", "Paris", "Lala", "2", "95.000"))
                )
        );
    }

    private static Map<String, String> order(String number, String status, String item,
                                             String city, String customer, String quantity,
                                             String total) {
        Map<String, String> data = new HashMap<>();
        data.put("nomor", number);
        data.put("label_status", status);
        data.put("ringkasan", item);
        data.put("kota", city);
        data.put("jastiper", customer);
        data.put("kuantitas", quantity);
        data.put("total", total);
        return data;
    }

}
