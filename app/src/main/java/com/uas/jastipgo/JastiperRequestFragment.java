package com.uas.jastipgo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Arrays;
import java.util.List;

public class JastiperRequestFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_jastiper_request, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        List<BuyerRequestModel> requests = Arrays.asList(
                new BuyerRequestModel("Tas C&K Alia - Hitam", "Edward", "Seoul", R.drawable.ic_location_24),
                new BuyerRequestModel("Album K-pop Edisi Spesial", "Nadia", "Seoul", R.drawable.ic_location_24),
                new BuyerRequestModel("Skincare Korea", "Rani", "Seoul", R.drawable.ic_location_24),
                new BuyerRequestModel("Sepatu limited edition", "Budi Santoso", "Seoul", R.drawable.ic_location_24));

        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewBuyerRequests);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(new BuyerRequestAdapter(requests));
    }
}
