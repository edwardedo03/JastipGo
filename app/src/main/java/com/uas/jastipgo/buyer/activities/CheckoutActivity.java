package com.uas.jastipgo.buyer.activities;

import android.os.Bundle;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.models.CourierModel;
import com.uas.jastipgo.R;
import com.uas.jastipgo.utils.SessionManager;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity {

    private int selectedCourierPosition = 0;
    private List<CourierModel> courierList;
    private LinearLayout containerCouriers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_checkout);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        containerCouriers = findViewById(R.id.containerCouriers);
        if (containerCouriers != null) {
            courierList = new ArrayList<>();
            courierList.add(new CourierModel("JNE REG", "2 - 3", "18.000"));
            courierList.add(new CourierModel("JNT Express", "1 - 2", "20.000"));
            courierList.add(new CourierModel("SiCepat HALU", "3 - 4", "15.000"));
            renderCouriers();
        }

        renderOrderItems();
        SessionManager session = new SessionManager(this);
        ((TextView) findViewById(R.id.tvNamaPenerima)).setText(valueOrDash(session.getFullName()));
        ((TextView) findViewById(R.id.textView113)).setText(valueOrDash(session.getPhone()));
        ((TextView) findViewById(R.id.tvAlamatLengkap)).setText(valueOrDash(session.getAddress()));
        findViewById(R.id.textView145).setOnClickListener(v -> {
            Intent intent = new Intent(this, PaymentActivity.class);
            intent.putExtra(PaymentActivity.EXTRA_PAYMENT_AMOUNT,
                    ((TextView) findViewById(R.id.textView136)).getText().toString());
            intent.putExtra(PaymentActivity.EXTRA_ORDER_TOTAL,
                    ((TextView) findViewById(R.id.textView135)).getText().toString());
            startActivity(intent);
        });
    }

    private String valueOrDash(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }

    private void renderCouriers() {
        containerCouriers.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < courierList.size(); i++) {
            final int position = i;
            CourierModel courier = courierList.get(position);
            boolean isSelected = (position == selectedCourierPosition);

            int layoutRes = isSelected ? R.layout.selected_courier_layout : R.layout.unselected_courier_layout;
            View itemView = inflater.inflate(layoutRes, containerCouriers, false);

            TextView tvName = itemView.findViewById(R.id.textView121);
            TextView tvDays = itemView.findViewById(R.id.textView123);
            TextView tvPrice = itemView.findViewById(R.id.textView120);

            if (tvName != null) tvName.setText(courier.getName());
            if (tvDays != null) tvDays.setText(courier.getEstimation());
            if (tvPrice != null) tvPrice.setText(courier.getPrice());

            itemView.setOnClickListener(v -> {
                selectedCourierPosition = position;
                renderCouriers();
            });

            containerCouriers.addView(itemView);
        }
    }

    private void renderOrderItems() {
        LinearLayout container = findViewById(R.id.containerOrderItems);
        List<CheckoutItem> items = Arrays.asList(
                new CheckoutItem("Kaos Band Edisi Tour Tokyo", 237_400, 1),
                new CheckoutItem("Album K-pop Edisi Spesial", 102_700, 2),
                new CheckoutItem("Gantungan Kunci Tokyo", 92_000, 1),
                new CheckoutItem("Tote Bag Tokyo", 105_800, 1));
        NumberFormat rupiah = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
        LayoutInflater inflater = LayoutInflater.from(this);

        container.removeAllViews();
        for (CheckoutItem item : items) {
            View itemView = inflater.inflate(R.layout.checkout_item_layout, container, false);
            ImageView image = itemView.findViewById(R.id.imageOrderItem);
            image.setImageResource(R.drawable.ic_launcher_background);
            image.setContentDescription("Foto " + item.name);
            ((TextView) itemView.findViewById(R.id.textOrderItemName)).setText(item.name);
            ((TextView) itemView.findViewById(R.id.textOrderItemPrice))
                    .setText("Harga: Rp " + rupiah.format(item.unitPrice));
            ((TextView) itemView.findViewById(R.id.textOrderItemQuantity))
                    .setText("Jumlah: " + item.quantity);
            ((TextView) itemView.findViewById(R.id.textOrderItemTotal))
                    .setText("Total: Rp " + rupiah.format(item.unitPrice * item.quantity));
            container.addView(itemView);
        }

        ((TextView) findViewById(R.id.textView115)).setText(String.valueOf(items.size()));
    }

    private static class CheckoutItem {
        final String name;
        final long unitPrice;
        final int quantity;

        CheckoutItem(String name, long unitPrice, int quantity) {
            this.name = name;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
        }
    }
}
