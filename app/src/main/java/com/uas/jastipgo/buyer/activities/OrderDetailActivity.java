package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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
import com.uas.jastipgo.repositories.WishlistOfferRepository;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.SessionManager;

import java.util.Locale;
import java.util.List;

public class OrderDetailActivity extends AppCompatActivity {
    public static final String EXTRA_PARENT_ORDER_ID = "parent_order_id";

    private static final int[] STEP_IDS = {
            R.id.tvStep1, R.id.tvStep2, R.id.tvStep3, R.id.tvStep4, R.id.tvStep5, R.id.tvStep6
    };

    @Override protected void onResume() {
        super.onResume();
        long parentId = getIntent().getLongExtra(EXTRA_PARENT_ORDER_ID, -1);
        if (parentId > 0) loadParentOrder(parentId);
    }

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
        long parentId = data.getLongExtra(EXTRA_PARENT_ORDER_ID, -1);
        if (parentId > 0) {
            loadParentOrder(parentId);
            return;
        }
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

    private void loadParentOrder(long parentId) {
        SessionManager session = new SessionManager(this);
        OrderRepository repository = new OrderRepository(new DatabaseHelper(this));
        if (!session.isLoggedIn() || !session.isBuyer()) { finish(); return; }
        repository.expirePendingOrders();
        OrderModel order = repository.getParentOrder(parentId, session.getUserId());
        if (order == null) { finish(); return; }
        String status = order.getPaymentStatus();
        String statusText = "WAITING_DP".equals(status) ? "Menunggu DP"
                : "DP_PENDING_VERIFICATION".equals(status) ? "Menunggu Verifikasi DP"
                : "DP_PAID".equals(status) ? "DP Terverifikasi"
                : "WAITING_FULL_PAYMENT".equals(status) ? "Menunggu Pelunasan"
                : "FULL_PAYMENT_PENDING_VERIFICATION".equals(status) ? "Menunggu Verifikasi Pelunasan"
                : "PAID".equals(status) ? "Lunas" : "EXPIRED".equals(status) ? "Kedaluwarsa" : "Dibatalkan";
        boolean waitingReceipt = "WAITING_FULL_PAYMENT".equals(status) && !repository.isReadyForRemainder(parentId);
        if (waitingReceipt) statusText = "Menunggu struk jastiper";
        setText(R.id.tvOrderNumber, order.getOrderNumber()); setText(R.id.chipOrderStatus, statusText);
        List<SubOrderModel> subs = repository.getSubOrders(parentId, session.getUserId());
        WishlistOfferRepository offerRepository = new WishlistOfferRepository(this);
        StringBuilder detail = new StringBuilder(); int products = 0;
        for (SubOrderModel sub : subs) {
            detail.append(repository.getSubOrderLabel(sub)).append(" · ")
                    .append(repository.getUserName(sub.getJastiperId())).append(" · ")
                    .append("CANCELLED".equals(sub.getStatus()) ? "Dibatalkan" : sub.getStatus()).append("\n")
                    .append("Alamat: ").append(sub.getShippingAddress()).append("\n");
            for (com.uas.jastipgo.models.OrderItemModel item : repository.getItemsForBuyer(sub.getSubOrderId(), session.getUserId())) {
                detail.append("  • ").append(item.getProductName()).append(" × ").append(item.getQuantity()).append("\n");
                products += item.getQuantity();
            }
            if ("WISHLIST".equals(sub.getSourceType())) {
                com.uas.jastipgo.models.WishlistOfferModel offer = offerRepository.getOfferById(sub.getWishlistOfferId(), session.getUserId(), true);
                if (offer != null) detail.append("  Harga disepakati: ").append(CurrencyUtils.formatPrice(offer.getProductPriceOriginal(), offer.getCurrencyCode()))
                        .append(" · Kurs snapshot: ").append(offer.getExchangeRate()).append("\n")
                        .append("  Produk IDR: ").append(CurrencyUtils.formatPrice(offer.getProductPriceIdr(), "IDR"))
                        .append(" · Fee jastip: ").append(CurrencyUtils.formatPrice(offer.getServiceFee(), "IDR")).append("\n");
            }
            detail.append("  Total pesanan: ").append(CurrencyUtils.formatPrice(sub.getTotalAmount(), "IDR")).append("\n");
            if ("CANCELLED".equals(sub.getStatus()) && repository.isDpVerified(parentId)) {
                detail.append("  Sold out: tidak ditagih, DP ").append(CurrencyUtils.formatPrice(sub.getDpAmount(), "IDR"))
                        .append(" dikembalikan (simulasi)\n");
            }
        }
        detail.append("Batas DP: ").append(order.getPaymentDeadline());
        setText(R.id.tvOrderSummary, detail.toString().trim());
        setText(R.id.tvOrderCity, subs.size() + " pesanan"); setText(R.id.tvOrderJastiper, "Rincian pesanan");
        setText(R.id.tvOrderQuantity, products + " barang");
        setText(R.id.tvOrderTotal, CurrencyUtils.formatPrice(order.getTotalAmount(), "IDR"));
        setText(R.id.tvPaymentDp, CurrencyUtils.formatPrice(order.getDpAmount(), "IDR"));
        setText(R.id.tvPaymentRemaining, CurrencyUtils.formatPrice(Math.max(0, order.getTotalAmount()-order.getVerifiedAmount()), "IDR"));
        showStatus(statusText);
        boolean remainder = "WAITING_FULL_PAYMENT".equals(status);
        boolean canPay = (remainder && !waitingReceipt) || "WAITING_DP".equals(status);
        TextView button = findViewById(R.id.btnPay);
        button.setVisibility(canPay ? View.VISIBLE : View.GONE);
        button.setText(remainder ? "Bayar Pelunasan" : "Bayar DP");
        button.setOnClickListener(v -> {
            Intent payment = new Intent(this, PaymentActivity.class);
            payment.putExtra(PaymentActivity.EXTRA_PARENT_ORDER_ID, order.getOrderId());
            payment.putExtra(PaymentActivity.EXTRA_IS_REMAINING, remainder);
            startActivity(payment);
        });
        TextView cancel = findViewById(R.id.btnCancelParentOrder);
        boolean canCancel = "WAITING_DP".equals(status) && "WAITING_PAYMENT".equals(order.getOrderStatus());
        cancel.setVisibility(canCancel ? View.VISIBLE : View.GONE);
        cancel.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Batalkan pesanan?")
                .setMessage("Pesanan dan seluruh sub-order akan dibatalkan. Stok yang masih direservasi akan dikembalikan.")
                .setNegativeButton("Kembali", null)
                .setPositiveButton("Batalkan", (dialog, which) -> {
                    boolean cancelled = repository.cancelPendingOrder(parentId, session.getUserId());
                    Toast.makeText(this, cancelled ? "Pesanan dibatalkan." : "Pesanan tidak dapat dibatalkan pada status ini.", Toast.LENGTH_LONG).show();
                    loadParentOrder(parentId);
                }).show());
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
            case "Menunggu struk jastiper":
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
