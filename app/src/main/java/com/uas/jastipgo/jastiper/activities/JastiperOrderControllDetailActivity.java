package com.uas.jastipgo.jastiper.activities;

import android.content.Intent;
import android.net.Uri;
import android.widget.ImageView;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.ChatConversationActivity;
import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.OrderItemModel;
import com.uas.jastipgo.models.PaymentModel;
import com.uas.jastipgo.models.SubOrderModel;
import com.uas.jastipgo.repositories.OrderRepository;
import com.uas.jastipgo.repositories.PaymentRepository;
import com.uas.jastipgo.repositories.WishlistOfferRepository;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.SessionManager;


public class JastiperOrderControllDetailActivity extends AppCompatActivity {

    public static final String EXTRA_SUB_ORDER_ID = "sub_order_id";
    private static final String[] STATUS_OPTIONS = {"Dibeli Jastiper", "Dalam Perjalanan", "Selesai"};
    private static final String SOLD_OUT_OPTION = "Barang sold out → Refund";

    private String status;
    private boolean strukUploaded = false;
    private TextView chipStatusCurrent;
    private OrderRepository repository;
    private SessionManager session;
    private SubOrderModel subOrder;
    private PaymentRepository paymentRepository;

    private final ActivityResultLauncher<Intent> uploadStrukLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    onStrukUploaded();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_order_controll_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        chipStatusCurrent = findViewById(R.id.chipStatusCurrent);
        repository = new OrderRepository(new DatabaseHelper(this));
        session = new SessionManager(this);
        paymentRepository = new PaymentRepository(new DatabaseHelper(this));
        showOrderData();

        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        View btnChatBuyer = findViewById(R.id.btnChatBuyer);
        if (btnChatBuyer != null) {
            btnChatBuyer.setOnClickListener(v -> openChat());
        }

        View layoutBoxUploadStruk = findViewById(R.id.layoutBoxUploadStruk);
        if (layoutBoxUploadStruk != null) {
            layoutBoxUploadStruk.setOnClickListener(v -> openUploadStruk());
        }

        View btnUbahStatus = findViewById(R.id.btnUbahStatus);
        if (btnUbahStatus != null) {
            btnUbahStatus.setOnClickListener(v -> showStatusDialog());
        }

        View btnTandaiSelesai = findViewById(R.id.btnTandaiSelesai);
        if (btnTandaiSelesai != null) {
            btnTandaiSelesai.setOnClickListener(v -> markAsDone());
        }
    }

    private void showOrderData() {
        Intent data = getIntent();
        long subId = data.getLongExtra(EXTRA_SUB_ORDER_ID, -1);
        if (subId > 0) {
            repository.expirePendingOrders();
            if (!session.isLoggedIn() || !session.isJastiper()) { finish(); return; }
            subOrder = repository.getSubOrder(subId, session.getUserId());
            if (subOrder == null) { Toast.makeText(this, "Sub-order tidak ditemukan.", Toast.LENGTH_LONG).show(); finish(); return; }
            setText(R.id.tvOrderTitleHeader, "Pesanan " + repository.getParentOrderNumberForSubOrder(subId, session.getUserId()));
            long buyerId = repository.getBuyerIdForSubOrder(subId, session.getUserId());
            setText(R.id.tvBuyerName, repository.getUserName(buyerId));
            StringBuilder names = new StringBuilder(); int quantity = 0;
            for (OrderItemModel item : repository.getItemsForJastiper(subId, session.getUserId())) { if (names.length()>0) names.append(", "); names.append(item.getProductName()); quantity += item.getQuantity(); }
            setText(R.id.tvBuyerSubdetail, repository.getSubOrderLabel(subOrder) + " · " + quantity + " produk");
            setText(R.id.tvProductName, names.toString()); setText(R.id.tvProductPrice, CurrencyUtils.formatPrice(subOrder.getTotalAmount(), "IDR"));
            if ("WISHLIST".equals(subOrder.getSourceType())) {
                com.uas.jastipgo.models.WishlistOfferModel offer = new WishlistOfferRepository(this)
                        .getOfferById(subOrder.getWishlistOfferId(), session.getUserId(), false);
                if (offer != null) {
                    setText(R.id.tvProductPrice, "Harga " + CurrencyUtils.formatPrice(offer.getProductPriceOriginal(), offer.getCurrencyCode())
                            + "\nKurs snapshot: " + offer.getExchangeRate()
                            + "\nProduk IDR: " + CurrencyUtils.formatPrice(offer.getProductPriceIdr(), "IDR")
                            + "\nFee jastip: " + CurrencyUtils.formatPrice(offer.getServiceFee(), "IDR")
                            + "\nTotal: " + CurrencyUtils.formatPrice(offer.getOfferedPrice(), "IDR"));
                    java.io.File offerImage = LocalImageStorage.file(this, offer.getImagePath());
                    ImageView productImage = findViewById(R.id.ivProductImage);
                    if (offerImage != null && offerImage.isFile()) productImage.setImageURI(Uri.fromFile(offerImage));
                }
            }
            status = displayStatus(subOrder.getStatus());
            String paymentStatus = repository.getParentPaymentStatusForSubOrder(subId, session.getUserId());
            if (chipStatusCurrent != null) chipStatusCurrent.setText(OrderRepository.statusLabel(subOrder.getStatus(), paymentStatus));
            showPayment(paymentStatus, buyerId);
            String buyer = repository.getUserName(buyerId).trim();
            setText(R.id.tvBuyerAvatar, buyer.substring(0, Math.min(2, buyer.length())).toUpperCase(java.util.Locale.ROOT));
            setText(R.id.tvProductVariant, quantity + " barang");
            setText(R.id.tvShippingInfo, "Ongkir: " + CurrencyUtils.formatPrice(subOrder.getShippingFee(), "IDR"));
            boolean canProcess = !"WAITING_PAYMENT".equals(subOrder.getStatus()) && !"CANCELLED".equals(subOrder.getStatus());
            View update = findViewById(R.id.btnUbahStatus); if (update != null) update.setEnabled(canProcess);
            View done = findViewById(R.id.btnTandaiSelesai); if (done != null) done.setEnabled(canProcess);
            return;
        }
        String number = data.getStringExtra("order_number");
        String city = data.getStringExtra("order_city");
        String quantity = data.getStringExtra("order_quantity");
        String total = data.getStringExtra("order_total");

        // Tanpa extra, teks bawaan dari layout dibiarkan
        if (number != null) {
            setText(R.id.tvOrderTitleHeader, "Pesanan " + number);
        }
        setText(R.id.tvBuyerName, data.getStringExtra("order_customer"));
        if (city != null && quantity != null) {
            setText(R.id.tvBuyerSubdetail, city + " • JNE REG • " + quantity + " barang");
        }
        setText(R.id.tvProductName, data.getStringExtra("order_summary"));
        if (total != null) {
            setText(R.id.tvProductPrice, "Rp " + total);
        }

        String orderStatus = data.getStringExtra("order_status");
        if (orderStatus != null) {
            updateStatus(orderStatus);
        } else if (chipStatusCurrent != null) {
            status = chipStatusCurrent.getText().toString();
        }
    }

    private void showPayment(String paymentStatus, long buyerId) {
        boolean dpPaid = "WAITING_FULL_PAYMENT".equals(paymentStatus) || "FULL_PAYMENT_PENDING_VERIFICATION".equals(paymentStatus) || "PAID".equals(paymentStatus);
        boolean cancelled = "CANCELLED".equals(subOrder.getStatus());
        setText(R.id.tvDpInfo, CurrencyUtils.formatPrice(subOrder.getDpAmount(), "IDR") + " • " + (cancelled ? (repository.isDpVerified(subOrder.getParentOrderId()) ? "dikembalikan (simulasi)" : "dibatalkan")
                : dpPaid ? "lunas" : "DP_PENDING_VERIFICATION".equals(paymentStatus) ? "menunggu verifikasi" : "belum dibayar"));
        setText(R.id.tvPelunasanInfo, CurrencyUtils.formatPrice(subOrder.getRemainingAmount(), "IDR") + " • " + (cancelled ? "dibatalkan"
                : "PAID".equals(paymentStatus) ? "lunas" : "FULL_PAYMENT_PENDING_VERIFICATION".equals(paymentStatus) ? "menunggu verifikasi" : "belum dibayar"));
        PaymentModel pending = null;
        if (!cancelled) for (PaymentModel payment : paymentRepository.getPayments(subOrder.getParentOrderId(), buyerId))
            if ("PENDING".equals(payment.getStatus())) pending = payment;
        View button = findViewById(R.id.btnVerifikasiPembayaran);
        button.setVisibility(pending == null ? View.GONE : View.VISIBLE);
        PaymentModel selected = pending;
        button.setOnClickListener(v -> showVerifyDialog(selected));
    }

    private void showVerifyDialog(PaymentModel payment) {
        ImageView proof = new ImageView(this);
        proof.setAdjustViewBounds(true);
        proof.setMaxHeight((int) (320 * getResources().getDisplayMetrics().density));
        String missing = null;
        try (java.io.InputStream in = getContentResolver().openInputStream(Uri.parse(payment.getProofPath()))) {
            proof.setImageURI(Uri.parse(payment.getProofPath()));
        } catch (java.io.IOException | SecurityException exception) {
            missing = "Gambar bukti tidak bisa dibuka di perangkat ini.";
        }
        // DP dan pelunasan dibayar per pesanan induk, bisa mencakup lebih dari satu trip
        new AlertDialog.Builder(this)
                .setTitle(("DP".equals(payment.getType()) ? "Verifikasi DP " : "Verifikasi pelunasan ")
                        + CurrencyUtils.formatPrice(payment.getAmount(), "IDR"))
                .setMessage(missing)
                .setView(proof)
                .setPositiveButton("Terima", (dialog, which) -> finishVerification(paymentRepository.verifyPayment(payment.getPaymentId()), "Pembayaran diterima"))
                .setNegativeButton("Tolak", (dialog, which) -> finishVerification(paymentRepository.rejectPayment(payment.getPaymentId()), "Pembayaran ditolak"))
                .setNeutralButton("Nanti", null)
                .show();
    }

    private void finishVerification(boolean success, String message) {
        Toast.makeText(this, success ? message : "Verifikasi gagal", Toast.LENGTH_SHORT).show();
        showOrderData();
    }

    private void openChat() {
        TextView tvBuyerName = findViewById(R.id.tvBuyerName);
        Intent intent = new Intent(this, ChatConversationActivity.class);
        if (tvBuyerName != null) {
            intent.putExtra("chat_name", tvBuyerName.getText().toString());
        }
        startActivity(intent);
    }

    private void openUploadStruk() {
        Intent data = getIntent();
        Intent intent = new Intent(this, JastiperUploadStrukActivity.class);
        intent.putExtra("order_number", data.getStringExtra("order_number"));
        intent.putExtra("order_summary", data.getStringExtra("order_summary"));
        intent.putExtra("order_customer", data.getStringExtra("order_customer"));
        intent.putExtra("order_total", data.getStringExtra("order_total"));
        if (subOrder != null) {
            intent.putExtra("order_number", repository.getParentOrderNumberForSubOrder(subOrder.getSubOrderId(), session.getUserId()));
            intent.putExtra("order_summary", ((TextView)findViewById(R.id.tvProductName)).getText().toString());
            intent.putExtra("order_customer", ((TextView)findViewById(R.id.tvBuyerName)).getText().toString());
            intent.putExtra("order_total", String.format(java.util.Locale.US, "%,d", subOrder.getTotalAmount()));
        }
        uploadStrukLauncher.launch(intent);
    }

    private void onStrukUploaded() {
        // Gagal ubah status: updateStatus sudah menampilkan alasannya
        if (!updateStatus("PURCHASED")) return;
        strukUploaded = true;
        setText(R.id.tvUploadTitle, "Struk sudah diunggah");
        setText(R.id.tvUploadSubtext, "Ketuk untuk mengganti foto");
        View layoutAlertWarning = findViewById(R.id.layoutAlertWarning);
        if (layoutAlertWarning != null) {
            layoutAlertWarning.setVisibility(View.GONE);
        }
        Toast.makeText(this, "Struk tersimpan", Toast.LENGTH_SHORT).show();
    }

    private void showStatusDialog() {
        java.util.List<String> options = new java.util.ArrayList<>(java.util.Arrays.asList(STATUS_OPTIONS));
        if (subOrder != null) {
            subOrder = repository.getSubOrder(subOrder.getSubOrderId(), session.getUserId());
            if (subOrder != null && OrderRepository.canRefund(subOrder.getStatus(),
                    repository.getParentPaymentStatusForSubOrder(subOrder.getSubOrderId(), session.getUserId()))) options.add(SOLD_OUT_OPTION);
        }
        new AlertDialog.Builder(this)
                .setTitle("Ubah Status")
                .setItems(options.toArray(new String[0]), (dialog, which) -> {
                    String selected = options.get(which);
                    if (SOLD_OUT_OPTION.equals(selected)) { confirmSoldOut(); return; }
                    if (updateStatus(selected)) Toast.makeText(this, "Status diubah menjadi " + status, Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void confirmSoldOut() {
        new AlertDialog.Builder(this)
                .setTitle("Barang sold out?")
                .setMessage("Seluruh pesanan trip ini akan dibatalkan dan DP " + CurrencyUtils.formatPrice(subOrder.getDpAmount(), "IDR")
                        + " dikembalikan ke pembeli (simulasi). Stok tidak dikembalikan. Tindakan ini tidak bisa diurungkan.")
                .setNegativeButton("Kembali", null)
                .setPositiveButton("Refund", (dialog, which) -> {
                    boolean done = repository.refundSoldOut(subOrder.getSubOrderId(), session.getUserId());
                    Toast.makeText(this, done ? "Pesanan dibatalkan, DP dikembalikan (simulasi)." : "Refund tidak bisa dilakukan pada status ini.", Toast.LENGTH_LONG).show();
                    showOrderData();
                })
                .show();
    }

    private void markAsDone() {
        if (subOrder == null && !strukUploaded) {
            Toast.makeText(this, "Pesanan tidak bisa diselesaikan sebelum foto struk diunggah", Toast.LENGTH_SHORT).show();
        } else if (isWaitingRemainder()) {
            Toast.makeText(this, OrderRepository.SHIP_BLOCKED_REASON, Toast.LENGTH_LONG).show();
        } else if (!"Dalam Perjalanan".equals(status)) {
            Toast.makeText(this, "Ubah status ke Dikirim terlebih dahulu", Toast.LENGTH_SHORT).show();
        } else {
            if (updateStatus("Selesai")) Toast.makeText(this, "Pesanan selesai", Toast.LENGTH_SHORT).show();
        }
    }

    /** Barang sudah dibeli tetapi pelunasan belum diverifikasi. */
    private boolean isWaitingRemainder() {
        if (subOrder == null) return false;
        SubOrderModel current = repository.getSubOrder(subOrder.getSubOrderId(), session.getUserId());
        return current != null && "PURCHASED".equals(current.getStatus())
                && !OrderRepository.canShip(repository.getParentPaymentStatusForSubOrder(current.getSubOrderId(), session.getUserId()));
    }

    private boolean updateStatus(String newStatus) {
        if (subOrder != null) {
            String target = "Dibeli Jastiper".equals(newStatus) ? "PROCESSING"
                    : "Dalam Perjalanan".equals(newStatus) ? "IN_TRANSIT"
                    : "Selesai".equals(newStatus) ? "COMPLETED" : newStatus;
            if (!repository.updateSubOrderStatus(subOrder.getSubOrderId(), session.getUserId(), target)) {
                Toast.makeText(this, "IN_TRANSIT".equals(target) && isWaitingRemainder() ? OrderRepository.SHIP_BLOCKED_REASON
                        : "Status tidak dapat diubah. DP harus terverifikasi dan urutannya valid.", Toast.LENGTH_LONG).show();
                return false;
            }
            status = displayStatus(target);
        } else status = newStatus;
        if (chipStatusCurrent != null) {
            chipStatusCurrent.setText(status);
        }
        return true;
    }

    private String displayStatus(String value) {
        if ("WAITING_PAYMENT".equals(value)) return "Menunggu DP";
        if ("WAITING_PROCESSING".equals(value)) return "Siap diproses";
        if ("PROCESSING".equals(value)) return "Dibeli Jastiper";
        if ("PURCHASED".equals(value)) return "Produk dibeli";
        if ("IN_TRANSIT".equals(value)) return "Dalam Perjalanan";
        if ("COMPLETED".equals(value)) return "Selesai";
        return value;
    }

    private void setText(int viewId, String text) {
        TextView view = findViewById(viewId);
        if (view != null && text != null) {
            view.setText(text);
        }
    }
}
