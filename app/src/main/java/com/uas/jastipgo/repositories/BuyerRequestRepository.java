package com.uas.jastipgo.repositories;

import com.uas.jastipgo.models.BuyerRequestModel;

import com.uas.jastipgo.R;

import java.util.Arrays;
import java.util.List;

public final class BuyerRequestRepository {
    private BuyerRequestRepository() {}

    public static List<BuyerRequestModel> getDummyRequests() {
        return Arrays.asList(
                new BuyerRequestModel("Tas C&K Alia - Hitam", "Edward", "Seoul", R.drawable.ic_location_24),
                new BuyerRequestModel("Album K-pop Edisi Spesial", "Nadia", "Seoul", R.drawable.ic_location_24),
                new BuyerRequestModel("Skincare Korea", "Rani", "Seoul", R.drawable.ic_location_24),
                new BuyerRequestModel("Sepatu limited edition", "Budi Santoso", "Seoul", R.drawable.ic_location_24));
    }
}
