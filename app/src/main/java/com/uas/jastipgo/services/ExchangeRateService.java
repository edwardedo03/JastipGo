package com.uas.jastipgo.services;

import android.os.Handler;
import android.os.Looper;

import com.uas.jastipgo.utils.CurrencyUtils;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExchangeRateService implements AutoCloseable {
    public interface Callback {
        void onSuccess(BigDecimal rate, String rateDate);
        void onError(String message);
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public void fetchRate(String baseCurrency, String quoteCurrency, Callback callback) {
        if (callback == null) throw new IllegalArgumentException("Callback wajib diisi");
        if (!CurrencyUtils.isSupportedCurrency(baseCurrency) || !CurrencyUtils.isSupportedCurrency(quoteCurrency)) {
            mainHandler.post(() -> callback.onError("Mata uang tidak didukung"));
            return;
        }
        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL("https://api.frankfurter.dev/v2/rate/"
                        + baseCurrency.toUpperCase(java.util.Locale.ROOT) + "/"
                        + quoteCurrency.toUpperCase(java.util.Locale.ROOT));
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                int status = connection.getResponseCode();
                if (status < 200 || status >= 300) {
                    postError(callback, "Kurs gagal dimuat (HTTP " + status + "). Coba lagi.");
                    return;
                }
                try (InputStream input = connection.getInputStream();
                     BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) response.append(line);
                    JSONObject json = new JSONObject(response.toString());
                    BigDecimal rate = new BigDecimal(json.getString("rate"));
                    String rateDate = json.getString("date");
                    if (rate.signum() <= 0 || rateDate.trim().isEmpty()) {
                        postError(callback, "Response kurs tidak valid. Coba lagi.");
                        return;
                    }
                    mainHandler.post(() -> callback.onSuccess(rate, rateDate));
                }
            } catch (Exception exception) {
                postError(callback, "Kurs tidak dapat dimuat. Periksa koneksi lalu coba lagi.");
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private void postError(Callback callback, String message) {
        mainHandler.post(() -> callback.onError(message));
    }

    @Override
    public void close() {
        executor.shutdownNow();
    }
}
