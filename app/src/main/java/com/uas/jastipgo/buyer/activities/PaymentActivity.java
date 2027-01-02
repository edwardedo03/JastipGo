package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.OrderModel;
import com.uas.jastipgo.models.SubOrderModel;
import com.uas.jastipgo.repositories.OrderRepository;
import com.uas.jastipgo.repositories.PaymentRepository;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class PaymentActivity extends AppCompatActivity {
    public static final String EXTRA_PARENT_ORDER_ID = "parent_order_id";
    public static final String EXTRA_PAYMENT_AMOUNT = "payment_amount";
    public static final String EXTRA_ORDER_TOTAL = "order_total";
    public static final String EXTRA_ORDER_NUMBER = "order_number";
    public static final String EXTRA_IS_REMAINING = "payment_is_remaining";
    private static final int REQUEST_PROOF = 701;
    private static final String[] METHOD_NAMES = {"QRIS", "Virtual Account", "E-Wallet"};
    private static final String[] PAYMENT_CODES = {"QRIS-JG", "8808", "EW-JG"};
    private TextView[] methodTabs;
    private ImageView paymentVisual;
    private TextView paymentCode, paymentStepTwo;
    private OrderRepository orderRepository;
    private PaymentRepository paymentRepository;
    private SessionManager session;
    private OrderModel order;
    private int selectedMethod;
    private final List<SubOrderModel> subOrders = new ArrayList<>();
    private boolean isRemainder;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_payment);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom); return insets;
        });
        DatabaseHelper helper = new DatabaseHelper(this);
        orderRepository = new OrderRepository(helper); paymentRepository = new PaymentRepository(helper);
        session = new SessionManager(this);
        isRemainder = getIntent().getBooleanExtra(EXTRA_IS_REMAINING, false);
        findViewById(R.id.btnPaymentBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnCancelPayment).setOnClickListener(v -> finish());
        findViewById(R.id.btnSimulatePayment).setOnClickListener(v -> chooseProof());
        methodTabs = new TextView[]{findViewById(R.id.tabQris), findViewById(R.id.tabVirtualAccount), findViewById(R.id.tabEwallet)};
        paymentVisual = findViewById(R.id.imageView35); paymentCode = findViewById(R.id.tvPaymentCode);
        paymentStepTwo = findViewById(R.id.tvPaymentStepTwo);
        for (int i = 0; i < methodTabs.length; i++) { final int index = i; methodTabs[i].setOnClickListener(v -> selectMethod(index)); }
        selectMethod(0);
        loadOrder();
    }

    @Override protected void onResume() { super.onResume(); if (orderRepository != null) loadOrder(); }

    private void loadOrder() {
        if (session == null || !session.isLoggedIn() || !session.isBuyer()) { finish(); return; }
        orderRepository.expirePendingOrders();
        long id = getIntent().getLongExtra(EXTRA_PARENT_ORDER_ID, -1);
        order = orderRepository.getParentOrder(id, session.getUserId());
        if (order == null) { Toast.makeText(this, "Pesanan tidak ditemukan.", Toast.LENGTH_LONG).show(); finish(); return; }
        subOrders.clear(); subOrders.addAll(orderRepository.getSubOrders(order.getOrderId(), session.getUserId()));
        long amount = isRemainder ? Math.max(0, order.getTotalAmount() - order.getVerifiedAmount()) : order.getDpAmount();
        ((TextView) findViewById(R.id.tvPaymentAmount)).setText(CurrencyUtils.formatPrice(amount, "IDR"));
        ((TextView) findViewById(R.id.tvPaymentLabel)).setText((isRemainder ? "Pelunasan · " : "DP · ") + order.getOrderNumber());
        ((TextView) findViewById(R.id.tvPaymentTitle)).setText(isRemainder ? "Pembayaran Pelunasan" : "Pembayaran DP");
        ((TextView) findViewById(R.id.tvPaymentDeadline)).setText("Batas pembayaran: " + order.getPaymentDeadline());
        StringBuilder summary = new StringBuilder("Ringkasan trip\n");
        for (SubOrderModel sub : subOrders) if (!"CANCELLED".equals(sub.getStatus())) summary.append("• ").append(orderRepository.getTripLabel(sub.getTripId())).append(" · ")
                .append(orderRepository.getUserName(sub.getJastiperId())).append(" · ")
                .append(CurrencyUtils.formatPrice(sub.getTotalAmount(), "IDR")).append('\n');
        ((TextView) findViewById(R.id.tvPaymentSubOrders)).setText(summary.toString().trim());
        boolean validStatus = isRemainder ? "WAITING_FULL_PAYMENT".equals(order.getPaymentStatus()) : "WAITING_DP".equals(order.getPaymentStatus());
        boolean waitingReceipt = isRemainder && validStatus && !orderRepository.isReadyForRemainder(order.getOrderId());
        boolean valid = validStatus && !waitingReceipt && !"EXPIRED".equals(order.getOrderStatus()) && !"CANCELLED".equals(order.getOrderStatus());
        TextView button = findViewById(R.id.btnSimulatePayment); button.setEnabled(valid); button.setAlpha(valid ? 1f : 0.5f);
        button.setText(valid ? "Unggah bukti pembayaran" : waitingReceipt ? "Menunggu struk jastiper" : "Pembayaran tidak tersedia");
    }

    private void chooseProof() {
        if (order == null) return;
        Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT); picker.setType("image/*");
        picker.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(picker, REQUEST_PROOF);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_PROOF || resultCode != RESULT_OK || data == null || data.getData() == null || order == null) return;
        Uri uri = data.getData();
        try { getContentResolver().takePersistableUriPermission(uri, data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION); }
        catch (SecurityException ignored) { }
        boolean saved = paymentRepository.submitProof(order.getOrderId(), session.getUserId(), isRemainder ? "REMAINDER" : "DP",
                METHOD_NAMES[selectedMethod], uri.toString());
        Toast.makeText(this, saved ? "Bukti pembayaran dikirim untuk diverifikasi." : "Bukti gagal dikirim. Periksa status pesanan.", Toast.LENGTH_LONG).show();
        loadOrder();
    }

    private void selectMethod(int method) {
        selectedMethod = method;
        for (int i = 0; i < methodTabs.length; i++) {
            boolean selected = i == method; methodTabs[i].setSelected(selected);
            methodTabs[i].setTextColor(selected ? Color.WHITE : Color.parseColor("#868686"));
            methodTabs[i].setBackgroundResource(selected ? R.drawable.bg_rounded_12_dark_pink : android.R.color.transparent);
        }
        paymentVisual.setVisibility(method == 0 ? View.VISIBLE : View.GONE);
        paymentVisual.setContentDescription("Metode pembayaran " + METHOD_NAMES[method]);
        paymentCode.setText(PAYMENT_CODES[method]);
        paymentStepTwo.setText("Pilih " + METHOD_NAMES[method] + ", lakukan pembayaran, lalu unggah bukti pembayaran.");
    }
}
