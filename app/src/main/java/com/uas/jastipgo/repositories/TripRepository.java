package com.uas.jastipgo.repositories;

import com.uas.jastipgo.models.TripModel;

import java.util.Arrays;
import java.util.List;

public class TripRepository {
    public static List<TripModel> getOpenTrips() {
        return Arrays.asList(
                new TripModel("Seoul", "Korea Selatan", "Siti Rahma", "12 Des 2026", "2 Hari Lagi", 19, 50),
                new TripModel("Tokyo", "Jepang", "Budi Santoso", "18 Des 2026", "5 Hari Lagi", 30, 50),
                new TripModel("Paris", "Prancis", "Dewi Lestari", "22 Des 2026", "1 Minggu Lagi", 12, 30));
    }
}
