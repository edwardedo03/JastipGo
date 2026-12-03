package com.uas.jastipgo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BuyerDummyData {

    public static final String TRIP_DESTINATION = "Seoul";
    public static final String TRIP_COUNTRY = "Korea Selatan";
    public static final String TRIP_JASTIPER = "Hafiz Kurniawan";
    public static final double TRIP_RATE = 11.8;
    public static final long TRIP_JASTIP_FEE = 25000L;
    public static final int TRIP_QUOTA_CURRENT = 19;
    public static final int TRIP_QUOTA_MAX = 50;

    public static class DummyProduct {
        private final String title;
        private final long storePriceWon;
        private final String description;

        public DummyProduct(String title, long storePriceWon, String description) {
            this.title = title;
            this.storePriceWon = storePriceWon;
            this.description = description;
        }

        public String getTitle() {
            return title;
        }

        public long getStorePriceWon() {
            return storePriceWon;
        }

        public String getDescription() {
            return description;
        }
    }

    private static final List<DummyProduct> PRODUCT_LIST = new ArrayList<>();
    private static final List<OrderModel> ORDER_LIST = new ArrayList<>();
    private static int nextOrderNumber = 100242;

    static {
        PRODUCT_LIST.add(new DummyProduct(
                "Serum Glow 30ml - Olive Young",
                18000L,
                "Serum pencerah wajah bestseller dari Olive Young Seoul dengan kandungan niacinamide dan vitamin C untuk kulit tampak lebih cerah dan lembap."
        ));
        PRODUCT_LIST.add(new DummyProduct(
                "Lip Tint Velvet 4g - Rom&nd",
                11000L,
                "Lip tint tekstur velvet ringan dan tahan lama dengan pilihan warna favorit langsung dari gerai resmi di Myeongdong, Seoul."
        ));
        PRODUCT_LIST.add(new DummyProduct(
                "Snack Honey Butter Almond 210g",
                8500L,
                "Almond panggang rasa madu dan mentega khas Korea Selatan dengan kemasan ziplock praktis untuk camilan maupun oleh-oleh."
        ));
        PRODUCT_LIST.add(new DummyProduct(
                "Album K-Pop Limited Ver. - Ktown4u",
                24000L,
                "Album resmi tersegel lengkap dengan photobook, CD, dan photocard edisi terbatas langsung dari toko musik resmi di Seoul."
        ));

        ORDER_LIST.add(new OrderModel(
                "#JG-100241",
                "Hafiz Kurniawan",
                "Seoul",
                "Serum Glow 30ml - Olive Young",
                1,
                237400L,
                118700L,
                118700L,
                "JNE Reg",
                "Menunggu DP"
        ));
        ORDER_LIST.add(new OrderModel(
                "#JG-100240",
                "Hafiz Kurniawan",
                "Seoul",
                "Lip Tint Velvet 4g - Rom&nd",
                2,
                309600L,
                154800L,
                154800L,
                "J&T Express",
                "Dibeli"
        ));
        ORDER_LIST.add(new OrderModel(
                "#JG-100238",
                "Budi Santoso",
                "Tokyo",
                "Kaos Band Edisi Tour Tokyo",
                1,
                237400L,
                118700L,
                118700L,
                "SiCepat",
                "Menunggu Pelunasan"
        ));
        ORDER_LIST.add(new OrderModel(
                "#JG-100235",
                "Hafiz Kurniawan",
                "Seoul",
                "Album K-Pop Limited Ver. - Ktown4u",
                1,
                308200L,
                154100L,
                154100L,
                "JNE Reg",
                "Dalam Perjalanan"
        ));
        ORDER_LIST.add(new OrderModel(
                "#JG-100231",
                "Siti Rahma",
                "Seoul",
                "Snack Honey Butter Almond 210g",
                3,
                375900L,
                187950L,
                187950L,
                "SiCepat",
                "Dikirim"
        ));
        ORDER_LIST.add(new OrderModel(
                "#JG-100224",
                "Budi Santoso",
                "Tokyo",
                "Matcha Uji Ceremonial 100g",
                1,
                285000L,
                142500L,
                142500L,
                "JNE Reg",
                "Selesai"
        ));
        ORDER_LIST.add(new OrderModel(
                "#JG-100219",
                "Hafiz Kurniawan",
                "Seoul",
                "Cushion Matte SPF 50 - Laneige",
                1,
                380000L,
                190000L,
                190000L,
                "J&T Express",
                "Dibatalkan"
        ));
        ORDER_LIST.add(new OrderModel(
                "#JG-100215",
                "Siti Rahma",
                "Seoul",
                "Toner Calming 200ml - Round Lab",
                1,
                265000L,
                132500L,
                132500L,
                "JNE Reg",
                "Refund"
        ));
    }

    private BuyerDummyData() {
    }

    public static List<DummyProduct> getDummyProducts() {
        return new ArrayList<>(PRODUCT_LIST);
    }

    public static long calculateFinalUnitPrice(long storePriceWon) {
        long converted = Math.round(storePriceWon * TRIP_RATE);
        return converted + TRIP_JASTIP_FEE;
    }

    public static List<OrderModel> getOrders() {
        return new ArrayList<>(ORDER_LIST);
    }

    public static void addOrder(OrderModel order) {
        if (order != null) {
            ORDER_LIST.add(0, order);
        }
    }

    public static String generateOrderId() {
        String id = String.format(Locale.US, "#JG-%06d", nextOrderNumber);
        nextOrderNumber++;
        return id;
    }
}
