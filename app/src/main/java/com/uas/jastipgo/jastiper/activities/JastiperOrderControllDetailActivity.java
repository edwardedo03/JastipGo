package com.uas.jastipgo.jastiper.activities;

import android.content.Intent;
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

public class JastiperOrderControllDetailActivity extends AppCompatActivity {

    private static final String OPTION_SOLD_OUT = "Barang sold out → Refund";
    private static final String[] STATUS_OPTIONS = {
            "Dibeli Jastiper", "Menunggu Pelunasan", "Dalam Perjalanan", "Dikirim", OPTION_SOLD_OUT
    };

    private String status;
    private boolean strukUploaded = false;
    private TextView chipStatusCurrent;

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
        uploadStrukLauncher.launch(intent);
    }

    private void onStrukUploaded() {
        strukUploaded = true;
        setText(R.id.tvUploadTitle, "Struk sudah diunggah");
        setText(R.id.tvUploadSubtext, "Ketuk untuk mengganti foto");
        View layoutAlertWarning = findViewById(R.id.layoutAlertWarning);
        if (layoutAlertWarning != null) {
            layoutAlertWarning.setVisibility(View.GONE);
        }
        updateStatus("Menunggu Pelunasan");
        Toast.makeText(this, "Struk tersimpan, pelunasan ditagih ke pembeli", Toast.LENGTH_SHORT).show();
    }

    private void showStatusDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Ubah Status")
                .setItems(STATUS_OPTIONS, (dialog, which) -> {
                    String selected = STATUS_OPTIONS[which];
                    updateStatus(OPTION_SOLD_OUT.equals(selected) ? "Refund" : selected);
                    Toast.makeText(this, "Status diubah menjadi " + status, Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void markAsDone() {
        if (!strukUploaded) {
            Toast.makeText(this, "Pesanan tidak bisa diselesaikan sebelum foto struk diunggah", Toast.LENGTH_SHORT).show();
        } else if (!"Dikirim".equals(status)) {
            Toast.makeText(this, "Ubah status ke Dikirim terlebih dahulu", Toast.LENGTH_SHORT).show();
        } else {
            updateStatus("Selesai");
            Toast.makeText(this, "Pesanan selesai", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateStatus(String newStatus) {
        status = newStatus;
        if (chipStatusCurrent != null) {
            chipStatusCurrent.setText(newStatus);
        }
    }

    private void setText(int viewId, String text) {
        TextView view = findViewById(viewId);
        if (view != null && text != null) {
            view.setText(text);
        }
    }
}