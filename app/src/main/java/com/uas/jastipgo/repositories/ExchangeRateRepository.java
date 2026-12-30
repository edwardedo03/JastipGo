package com.uas.jastipgo.repositories;

import com.uas.jastipgo.models.ExchangeRateModel;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ExchangeRateRepository {

    private static final String BASE_URL = "https://api.frankfurter.dev/v2/rate/";

    private static final long CACHE_DURATION_MS = 30 * 60 * 1000L;

    private static final Map<String, CachedRate> CACHE = new ConcurrentHashMap<>();

    private static class CachedRate {
        final ExchangeRateModel model;
        final long cachedAt;

        CachedRate(ExchangeRateModel model) {
            this.model = model;
            this.cachedAt = System.currentTimeMillis();
        }

        boolean isValid() {
            return System.currentTimeMillis() - cachedAt < CACHE_DURATION_MS;
        }
    }

    public ExchangeRateModel getRate(String base, String quote) throws IOException {

        if (base == null || quote == null) {
            throw new IllegalArgumentException("Kode mata uang tidak boleh kosong");
        }

        base = base.trim().toUpperCase(Locale.ROOT);
        quote = quote.trim().toUpperCase(Locale.ROOT);

        if (!base.matches("[A-Z]{3}") || !quote.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Format kode mata uang tidak valid");
        }

        if (base.equals(quote)) {
            return new ExchangeRateModel(java.time.LocalDate.now().toString(), base, quote, BigDecimal.ONE);
        }

        String cacheKey = base + "_" + quote;

        CachedRate cached = CACHE.get(cacheKey);

        if (cached != null && cached.isValid()) {
            return cached.model;
        }

        HttpURLConnection connection = null;

        try {
            URL url = new URL(BASE_URL + base + "/" + quote);

            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            connection.setRequestProperty("Accept", "application/json");

            int responseCode = connection.getResponseCode();

            InputStream stream = responseCode >= 200 && responseCode < 300 ? connection.getInputStream() : connection.getErrorStream();

            String response = readResponse(stream);

            if (responseCode < 200 || responseCode >= 300) {
                throw new IOException("Gagal mengambil kurs. HTTP " + responseCode + ": " + response);
            }

            JSONObject json = new JSONObject(response);

            String date = json.getString("date");
            String responseBase = json.getString("base");
            String responseQuote = json.getString("quote");

            BigDecimal rate = new BigDecimal(json.get("rate").toString());

            if (!base.equalsIgnoreCase(responseBase) || !quote.equalsIgnoreCase(responseQuote)) {
                throw new IOException("Pasangan mata uang dari API tidak sesuai");
            }

            ExchangeRateModel model = new ExchangeRateModel(date, responseBase, responseQuote, rate);

            CACHE.put(cacheKey, new CachedRate(model));

            return model;

        } catch (org.json.JSONException | NumberFormatException exception) {

            throw new IOException("Format respons kurs tidak valid", exception);

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String readResponse(InputStream stream) throws IOException {

        if (stream == null) {
            return "";
        }

        StringBuilder builder = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;

            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }

        return builder.toString();
    }

    public static void clearCache() {
        CACHE.clear();
    }
}
