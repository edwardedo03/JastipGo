package com.uas.jastipgo;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public class BuyerFormatUtils {

    private BuyerFormatUtils() {
    }

    public static String formatRupiah(long amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        DecimalFormat formatter = new DecimalFormat("#,###", symbols);
        formatter.setGroupingUsed(true);
        return formatter.format(amount);
    }

    public static String formatRupiahWithPrefix(long amount) {
        if (amount < 0) {
            return "-Rp " + formatRupiah(Math.abs(amount));
        }
        return "Rp " + formatRupiah(amount);
    }
}
