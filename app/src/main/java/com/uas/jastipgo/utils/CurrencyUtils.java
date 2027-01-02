package com.uas.jastipgo.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CurrencyUtils {
    private static final Map<String, String> COUNTRY_CURRENCIES;
    private static final Map<String, String> CURRENCY_SYMBOLS;
    public static final List<String> COUNTRIES = Collections.unmodifiableList(Arrays.asList("Indonesia", "Japan", "South Korea", "United States", "Singapore", "Malaysia", "Thailand", "France", "China", "Taiwan", "Hong Kong", "Australia", "United Kingdom"));

    static {
        Map<String, String> countries = new LinkedHashMap<>();
        countries.put("Indonesia", "IDR");
        countries.put("Japan", "JPY");
        countries.put("South Korea", "KRW");
        countries.put("United States", "USD");
        countries.put("Singapore", "SGD");
        countries.put("Malaysia", "MYR");
        countries.put("Thailand", "THB");
        countries.put("France", "EUR");
        countries.put("China", "CNY");
        countries.put("Taiwan", "TWD");
        countries.put("Hong Kong", "HKD");
        countries.put("Australia", "AUD");
        countries.put("United Kingdom", "GBP");
        COUNTRY_CURRENCIES = Collections.unmodifiableMap(countries);

        Map<String, String> symbols = new LinkedHashMap<>();
        symbols.put("IDR", "Rp");
        symbols.put("JPY", "¥");
        symbols.put("KRW", "₩");
        symbols.put("USD", "$");
        symbols.put("SGD", "S$");
        symbols.put("MYR", "RM");
        symbols.put("THB", "฿");
        symbols.put("CNY", "¥");
        symbols.put("TWD", "NT$");
        symbols.put("HKD", "HK$");
        symbols.put("AUD", "A$");
        symbols.put("GBP", "£");
        symbols.put("EUR", "EUR");
        CURRENCY_SYMBOLS = Collections.unmodifiableMap(symbols);
    }

    private CurrencyUtils() {
    }

    public static String getCurrencyCode(String country) {
        if (country == null) return null;
        String normalized = country.trim().toLowerCase(Locale.ROOT);
        String direct = codeForCountry(normalized);
        if (direct != null) return direct;
        int separator = normalized.lastIndexOf(',');
        if (separator >= 0) return codeForCountry(normalized.substring(separator + 1).trim());
        for (String alias : Arrays.asList("south korea", "korea selatan", "united states", "amerika serikat", "united kingdom", "inggris")) {
            if (normalized.endsWith(" " + alias)) return codeForCountry(alias);
        }
        return null;
    }

    private static String codeForCountry(String normalized) {
        if ("jepang".equals(normalized)) return "JPY";
        if ("korea selatan".equals(normalized) || "korea, republic of".equals(normalized)) return "KRW";
        if ("amerika serikat".equals(normalized) || "usa".equals(normalized) || "united states of america".equals(normalized)) return "USD";
        if ("inggris".equals(normalized) || "uk".equals(normalized)) return "GBP";
        if ("prancis".equals(normalized) || "france".equals(normalized)) return "EUR";
        for (Map.Entry<String, String> entry : COUNTRY_CURRENCIES.entrySet()) {
            if (entry.getKey().toLowerCase(Locale.ROOT).equals(normalized)) return entry.getValue();
        }
        return null;
    }

    public static String getCanonicalCountry(String country) {
        if (country == null) return null;
        String code = getCurrencyCode(country);
        if (code == null) return null;
        for (Map.Entry<String, String> entry : COUNTRY_CURRENCIES.entrySet()) {
            if (entry.getValue().equals(code)) return entry.getKey();
        }
        return null;
    }

    public static String getCurrencySymbol(String currencyCode) {
        if (currencyCode == null) return null;
        return CURRENCY_SYMBOLS.get(currencyCode.toUpperCase(Locale.ROOT));
    }

    public static boolean isSupportedCurrency(String currencyCode) {
        return currencyCode != null && CURRENCY_SYMBOLS.containsKey(currencyCode.toUpperCase(Locale.ROOT));
    }

    public static String formatPrice(long amount, String currencyCode) {
        String symbol = getCurrencySymbol(currencyCode);
        if (symbol == null) throw new IllegalArgumentException("Mata uang tidak didukung");
        return symbol + " " + NumberFormat.getIntegerInstance(new Locale("id", "ID")).format(amount);
    }

    public static int percentageToBasisPoints(String percentage) {
        if (percentage == null || percentage.trim().isEmpty()) {
            throw new IllegalArgumentException("Fee wajib diisi");
        }
        try {
            String normalized = percentage.trim().replace(',', '.');
            BigDecimal value = new BigDecimal(normalized).setScale(2, RoundingMode.UNNECESSARY);
            if (value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Fee harus antara 0% dan 100%");
            }
            return value.movePointRight(2).intValueExact();
        } catch (NumberFormatException | ArithmeticException exception) {
            throw new IllegalArgumentException("Format fee tidak valid", exception);
        }
    }

    public static String formatPercentage(int basisPoints) {
        return BigDecimal.valueOf(basisPoints, 2).stripTrailingZeros().toPlainString() + "%";
    }

    public static long convertToIdr(long originalSubtotal, BigDecimal rate) {
        if (originalSubtotal < 0 || rate == null || rate.signum() <= 0) {
            throw new IllegalArgumentException("Subtotal atau kurs tidak valid");
        }
        return BigDecimal.valueOf(originalSubtotal).multiply(rate).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    public static long calculateServiceFeeIdr(long convertedSubtotalIdr, int serviceFeeBps) {
        if (convertedSubtotalIdr < 0 || serviceFeeBps < 0 || serviceFeeBps > 10000) {
            throw new IllegalArgumentException("Subtotal atau fee tidak valid");
        }
        return BigDecimal.valueOf(convertedSubtotalIdr).multiply(BigDecimal.valueOf(serviceFeeBps)).divide(BigDecimal.valueOf(10000), 0, RoundingMode.HALF_UP).longValueExact();
    }
}
