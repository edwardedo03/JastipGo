package com.uas.jastipgo;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class PaymentActivity extends AppCompatActivity {

    public static final String EXTRA_PAYMENT_AMOUNT = "payment_amount";
    public static final String EXTRA_ORDER_TOTAL = "order_total";

    private static final String[] METHOD_NAMES = {"QRIS", "Virtual Account", "E-Wallet"};
    private static final String[] PAYMENT_CODES = {
            "QRIS-JG-240115", "8808 2401 1570 115", "EW-JG-240115-329300"
    };
    private int selectedMethod;
    private TextView[] methodTabs;
    private ImageView paymentVisual;
    private TextView paymentCode;
    private TextView paymentStepTwo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_payment);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String amount = getIntent().getStringExtra(EXTRA_PAYMENT_AMOUNT);
        String orderTotal = getIntent().getStringExtra(EXTRA_ORDER_TOTAL);
        ((TextView) findViewById(R.id.tvPaymentAmount)).setText("Rp "
                + (amount == null ? "329.300" : amount));
        ((TextView) findViewById(R.id.tvOrderTotal)).setText("Total pesanan Rp "
                + (orderTotal == null ? "658.600" : orderTotal));

        ImageView back = findViewById(R.id.btnPaymentBack);
        back.setOnClickListener(v -> finish());
        findViewById(R.id.btnCancelPayment).setOnClickListener(v -> finish());
        findViewById(R.id.btnSimulatePayment).setOnClickListener(v -> showSuccessDialog());

        methodTabs = new TextView[]{
                findViewById(R.id.tabQris),
                findViewById(R.id.tabVirtualAccount),
                findViewById(R.id.tabEwallet)
        };
        paymentVisual = findViewById(R.id.imageView35);
        paymentCode = findViewById(R.id.tvPaymentCode);
        paymentStepTwo = findViewById(R.id.tvPaymentStepTwo);

        for (int i = 0; i < methodTabs.length; i++) {
            final int method = i;
            methodTabs[i].setOnClickListener(v -> selectMethod(method));
        }
        selectMethod(0);
    }

    private void selectMethod(int method) {
        selectedMethod = method;
        for (int i = 0; i < methodTabs.length; i++) {
            boolean selected = i == method;
            methodTabs[i].setSelected(selected);
            methodTabs[i].setTextColor(selected ? Color.WHITE : Color.parseColor("#868686"));
            methodTabs[i].setBackgroundResource(selected
                    ? R.drawable.bg_rounded_12_dark_pink : android.R.color.transparent);
        }

        paymentVisual.setVisibility(method == 0 ? View.VISIBLE : View.GONE);
        paymentVisual.setContentDescription("Metode pembayaran " + METHOD_NAMES[method]);
        paymentCode.setText(PAYMENT_CODES[method]);
        paymentStepTwo.setText(method == 0
                ? "Pindai kode QR simulasi di atas."
                : method == 1
                ? "Pilih transfer Virtual Account dan masukkan nomor di atas."
                : "Buka e-wallet dan masukkan kode pembayaran di atas.");
    }

    private void showSuccessDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Pembayaran simulasi berhasil")
                .setMessage("Status pesanan ini hanya contoh dan tidak memproses uang sungguhan.")
                .setPositiveButton("Kembali ke beranda", (dialog, which) -> {
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Tutup", null)
                .show();
    }
}
