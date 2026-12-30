package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.adapters.ProductAdapter;
import com.uas.jastipgo.models.ProductModel;
import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.UserModel;
import com.uas.jastipgo.repositories.ProductRepository;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.repositories.TripRepository;
import com.uas.jastipgo.repositories.UserRepository;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TripDetailActivity extends AppCompatActivity {

    private CountDownTimer countDownTimer;

    UserModel jastiper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_trip_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.imageView18);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        TextView btnReqBarang = findViewById(R.id.btnReqBarang);
        if (btnReqBarang != null) {
            btnReqBarang.setOnClickListener(v -> {
                Intent intent = new Intent(TripDetailActivity.this, RequestBarangActivity.class);
                startActivity(intent);
            });
        }

        ImageView btnCart = findViewById(R.id.imageView20);
        if (btnCart != null) {
            btnCart.setOnClickListener(v -> {
                Intent intent = new Intent(TripDetailActivity.this, CartActivity.class);
                startActivity(intent);
            });
        }

        long tripId = getIntent().getLongExtra("trip_id", -1);

        TripModel trip = tripId < 0 ? null : new TripRepository(new DatabaseHelper(this)).getTripById(tripId);

        long jastiperId = trip.getJastiperId();

        jastiper = new UserRepository(new DatabaseHelper(this)).getUserById(jastiperId);

        ((TextView) findViewById(R.id.tvDestination)).setText("");
        ((TextView) findViewById(R.id.tvCountry)).setText("");
        ((TextView) findViewById(R.id.textView74)).setText("");
        ((TextView) findViewById(R.id.textView76)).setText("");
        ((TextView) findViewById(R.id.tvJastiperName)).setText("");
        ((TextView) findViewById(R.id.tvJastiperRating)).setText("");
        ((TextView) findViewById(R.id.tvJastiperJoin)).setText("");
        ((TextView) findViewById(R.id.tvDays)).setText("");
        ((TextView) findViewById(R.id.tvHours)).setText("");
        ((TextView) findViewById(R.id.tvMinutes)).setText("");
        ((TextView) findViewById(R.id.tvSeconds)).setText("");

        if (trip != null) {
            Date deadlineDate = parseTripDate(trip.getJastipDeadline());

            if (deadlineDate != null) {
                startCountdown(deadlineDate);
            }

            ((TextView) findViewById(R.id.tvDestination)).setText(trip.getDestination());
            ((TextView) findViewById(R.id.tvCountry)).setText(trip.getCountry());
            ((TextView) findViewById(R.id.textView74)).setText(String.valueOf(trip.getQuotaFilled()));
            ((TextView) findViewById(R.id.textView76)).setText(String.valueOf(trip.getQuotaTotal()));
            android.widget.ProgressBar quota = findViewById(R.id.progressQuota);
            quota.setMax(trip.getQuotaTotal());
            quota.setProgress(trip.getQuotaFilled());
            ((TextView) findViewById(R.id.tvJastiperName)).setText(jastiper.getFullName());
//            ((TextView) findViewById(R.id.tvJastiperRating)).setText("");
            ((TextView) findViewById(R.id.tvJastiperJoin)).setText(getJastiperJoinedYear(jastiper.getCreatedAt()));
        }

        RecyclerView recyclerViewProducts = findViewById(R.id.recyclerViewProducts);
        if (recyclerViewProducts != null) {
            recyclerViewProducts.setLayoutManager(new GridLayoutManager(this, 2));

            List<ProductModel> productList = trip == null ? java.util.Collections.emptyList() : new ProductRepository(new DatabaseHelper(this)).getProductsByTrip(tripId);
            ((TextView) findViewById(R.id.textView83)).setText(String.valueOf(productList.size()));

            ProductAdapter adapter = new ProductAdapter(productList, product -> {
                Intent intent = new Intent(TripDetailActivity.this, ProductDetailActivity.class);
                intent.putExtra("product_title", product.getProductName());
                intent.putExtra("product_price", product.getPrice());
                intent.putExtra("product_id", product.getId());
                startActivity(intent);
            }, trip == null ? "IDR" : trip.getCurrencyCode());
            recyclerViewProducts.setAdapter(adapter);
        }
    }

    private String getJastiperJoinedYear(String date) {
        if (date != null && date.length() >= 4) {
            String year = date.substring(0, 4);
            return year;
        }
        return "-";
    }

    private Date parseTripDate(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(
                    "yyyy-MM-dd", Locale.getDefault()
            );
            sdf.setLenient(false);
            return sdf.parse(dateString);
        } catch (Exception e) {
            return null;
        }
    }

    private void startCountdown(Date deadlineDate) {
        TextView tvDays = findViewById(R.id.tvDays);
        TextView tvHours = findViewById(R.id.tvHours);
        TextView tvMinutes = findViewById(R.id.tvMinutes);
        TextView tvSeconds = findViewById(R.id.tvSeconds);

        long deadlineMillis = deadlineDate.getTime();
        long remainingMillis = deadlineMillis - System.currentTimeMillis();

        if (remainingMillis <= 0) {
            tvDays.setText("00");
            tvHours.setText("00");
            tvMinutes.setText("00");
            tvSeconds.setText("00");
            return;
        }

        countDownTimer = new CountDownTimer(remainingMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long days = millisUntilFinished / (24 * 60 * 60 * 1000);
                long hours = (millisUntilFinished / (60 * 60 * 1000)) % 24;
                long minutes = (millisUntilFinished / (60 * 1000)) % 60;
                long seconds = (millisUntilFinished / 1000) % 60;

                tvDays.setText(String.format(Locale.getDefault(), "%02d", days));
                tvHours.setText(String.format(Locale.getDefault(), "%02d", hours));
                tvMinutes.setText(String.format(Locale.getDefault(), "%02d", minutes));
                tvSeconds.setText(String.format(Locale.getDefault(), "%02d", seconds));
            }

            @Override
            public void onFinish() {
                tvDays.setText("00");
                tvHours.setText("00");
                tvMinutes.setText("00");
                tvSeconds.setText("00");
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        super.onDestroy();
    }
}
