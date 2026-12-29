package com.uas.jastipgo.repositories;

import com.uas.jastipgo.models.WishlistModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class WishlistRepository {
    // shortcut: wishlist data resets when the process ends, use persistent storage when saved items must survive restarts.
    private static final ArrayList<WishlistModel> ITEMS = new ArrayList<>(Arrays.asList(
            new WishlistModel("Kaos Band Edisi Tour Tokyo", "Jepang", 2),
            new WishlistModel("Tas Vintage Paris Limited Edition", "Prancis", 4),
            new WishlistModel("Sneakers Retro Edition", "Jepang", 1),
            new WishlistModel("Skincare Set", "Korea Selatan", 3)));

    private WishlistRepository() {}

    public static ArrayList<WishlistModel> getItems() {
        return ITEMS;
    }

    public static List<WishlistModel> getPreviewItems() {
        return new ArrayList<>(ITEMS.subList(0, Math.min(2, ITEMS.size())));
    }
}
