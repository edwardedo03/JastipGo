package com.uas.jastipgo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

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

        containerCouriers = findViewById(R.id.containerCouriers);
        if (containerCouriers != null) {
            courierList = new ArrayList<>();
            courierList.add(new CourierModel("JNE REG", "2 - 3", "18.000"));
            courierList.add(new CourierModel("JNT Express", "1 - 2", "20.000"));
            courierList.add(new CourierModel("SiCepat HALU", "3 - 4", "15.000"));

            renderCouriers();
        }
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
}
