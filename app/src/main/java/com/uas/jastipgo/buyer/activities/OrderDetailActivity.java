package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;

import java.util.Locale;

public class OrderDetailActivity extends AppCompatActivity {

    private static final int[] STEP_IDS = {
            R.id.tvStep1, R.id.tvStep2, R.id.tvStep3, R.id.tvStep4, R.id.tvStep5, R.id.tvStep6
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_order_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        Intent data = getIntent();
        String status = data.getStringExtra("order_status");
        String quantity = data.getStringExtra("order_quantity");
        String total = data.getStringExtra("order_total");

        setText(R.id.tvOrderNumber, data.getStringExtra("order_number"));
        setText(R.id.chipOrderStatus, status);
        setText(R.id.tvOrderSummary, data.getStringExtra("order_summary"));
        setText(R.id.tvOrderCity, data.getStringExtra("order_city"));
        setText(R.id.tvOrderJastiper, data.getStringExtra("order_jastiper"));
        if (quantity != null) {
            setText(R.id.tvOrderQuantity, quantity + " barang");
        }

        showStatus(status);
        if (total != null) {
            setText(R.id.tvOrderTotal, "Rp " + total);
            showPayment(status, total);
        }
    }

    private void showStatus(String status) {
        boolean cancelled = "Dibatalkan".equals(status) || "Refund".equals(status);
        View layoutOrderSteps = findViewById(R.id.layoutOrderSteps);
        if (layoutOrderSteps != null) {
            layoutOrderSteps.setVisibility(cancelled ? View.GONE : View.VISIBLE);
        }
        View tvOrderCancelled = findViewById(R.id.tvOrderCancelled);
        if (tvOrderCancelled != null) {
            tvOrderCancelled.setVisibility(cancelled ? View.VISIBLE : View.GONE);
        }

        int currentStep = getStep(status);
        for (int i = 0; i < STEP_IDS.length; i++) {
            TextView step = findViewById(STEP_IDS[i]);
            if (step != null) {
                boolean reached = i < currentStep;
                step.setTextColor(reached ? getColor(R.color.jastip_green) : Color.parseColor("#868686"));
                step.setTypeface(null, reached ? Typeface.BOLD : Typeface.NORMAL);
            }
        }
    }

    // Mengubah teks status menjadi nomor langkah 1-6 (0 jika tidak dikenal)
    private int getStep(String status) {
        if (status == null) {
            return 0;
        }
        switch (status) {
            case "Menunggu Pembayaran":
            case "Menunggu DP":
                return 1;
            case "Dibeli Jastiper":
            case "Dibeli":
                return 2;
            case "Menunggu Pelunasan":
                return 3;
            case "Dalam Perjalanan":
                return 4;
            case "Dikirim":
                return 5;
            case "Pesanan Diterima":
            case "Selesai":
                return 6;
            default:
                return 0;
        }
    }

    private void showPayment(String status, String total) {
        long totalAmount;
        try {
            totalAmount = Long.parseLong(total.replace(".", ""));
        } catch (NumberFormatException e) {
            return;
        }
        long dp = totalAmount / 2;
        String dpText = formatRupiah(dp);
        String remaining = formatRupiah(totalAmount - dp);
        setText(R.id.tvPaymentDp, "Rp " + dpText);
        setText(R.id.tvPaymentRemaining, "Rp " + remaining);

        // Tombol bayar menyesuaikan status: DP, pelunasan, atau disembunyikan
        int step = getStep(status);
        boolean isRemaining = step == 3;
        TextView btnPay = findViewById(R.id.btnPay);
        if (btnPay != null) {
            btnPay.setVisibility(step == 1 || isRemaining ? View.VISIBLE : View.GONE);
            btnPay.setText(isRemaining ? "Bayar Pelunasan" : "Bayar DP");
            btnPay.setOnClickListener(v -> {
                Intent intent = new Intent(this, PaymentActivity.class);
                intent.putExtra(PaymentActivity.EXTRA_PAYMENT_AMOUNT, isRemaining ? remaining : dpText);
                intent.putExtra(PaymentActivity.EXTRA_ORDER_TOTAL, total);
                intent.putExtra(PaymentActivity.EXTRA_ORDER_NUMBER, getIntent().getStringExtra("order_number"));
                intent.putExtra(PaymentActivity.EXTRA_IS_REMAINING, isRemaining);
                startActivity(intent);
            });
        }
    }

    private static String formatRupiah(long amount) {
        return String.format(new Locale("id", "ID"), "%,d", amount);
    }

    private void setText(int viewId, String text) {
        TextView view = findViewById(viewId);
        if (view != null && text != null) {
            view.setText(text);
        }
    }
}
