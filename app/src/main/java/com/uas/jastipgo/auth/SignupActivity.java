package com.uas.jastipgo.auth;

import android.os.Bundle;
import android.content.Intent;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;
import com.uas.jastipgo.buyer.activities.MainActivity;
import com.uas.jastipgo.jastiper.activities.JastiperMainActivity;

public class SignupActivity extends AppCompatActivity {
    private boolean buyerSelected = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_signup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnBack = findViewById(R.id.imageView29);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        LinearLayout buyerCard = findViewById(R.id.cardRoleBuyer);
        LinearLayout jastiperCard = findViewById(R.id.cardRoleJastiper);
        buyerCard.setOnClickListener(v -> {
            buyerSelected = true;
            updateRoleSelection(buyerCard, jastiperCard);
        });
        jastiperCard.setOnClickListener(v -> {
            buyerSelected = false;
            updateRoleSelection(buyerCard, jastiperCard);
        });
        updateRoleSelection(buyerCard, jastiperCard);

        findViewById(R.id.button).setOnClickListener(v -> {
            Class<?> destination = buyerSelected ? MainActivity.class : JastiperMainActivity.class;
            startActivity(new Intent(SignupActivity.this, destination));
            finish();
        });
    }

    private void updateRoleSelection(LinearLayout buyerCard, LinearLayout jastiperCard) {
        buyerCard.setBackgroundResource(buyerSelected
                ? R.drawable.bg_rounded_12_main_green_solid_stroke
                : R.drawable.bg_rounded_12_mono_stroke);
        jastiperCard.setBackgroundResource(buyerSelected
                ? R.drawable.bg_rounded_12_mono_stroke
                : R.drawable.bg_rounded_12_main_green_solid_stroke);

        ImageView buyerIcon = findViewById(R.id.imageView30);
        ImageView buyerCheck = findViewById(R.id.imageView31);
        ImageView jastiperIcon = findViewById(R.id.imageView32);
        ImageView jastiperCheck = findViewById(R.id.imageView33);
        buyerIcon.setBackgroundResource(buyerSelected ? R.drawable.bg_circle_dark_green : R.drawable.bg_circle_mono);
        buyerCheck.setBackgroundResource(buyerSelected ? R.drawable.bg_circle_dark_green : R.drawable.bg_circle_mono);
        jastiperIcon.setBackgroundResource(buyerSelected ? R.drawable.bg_circle_mono : R.drawable.bg_circle_dark_green);
        jastiperCheck.setBackgroundResource(buyerSelected ? R.drawable.bg_circle_mono : R.drawable.bg_circle_dark_green);
    }
}
