package com.uas.jastipgo;

import android.os.Bundle;
import android.graphics.Typeface;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

public class JastiperMainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.navHome).setOnClickListener(v -> loadFragment(new JastiperHomeFragment()));
        findViewById(R.id.navOrder).setOnClickListener(v -> loadFragment(new JastiperOrderFragment()));

        if (savedInstanceState == null) {
            loadFragment(new JastiperHomeFragment());
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainerView, fragment)
                .commit();

        boolean orderSelected = fragment instanceof JastiperOrderFragment;
        View navHome = findViewById(R.id.navHome);
        View navOrder = findViewById(R.id.navOrder);
        navHome.setSelected(!orderSelected);
        navOrder.setSelected(orderSelected);
        navHome.setContentDescription("Home" + (orderSelected ? "" : ", dipilih"));
        navOrder.setContentDescription("Order" + (orderSelected ? ", dipilih" : ""));
        ((TextView) findViewById(R.id.textView6)).setTypeface(null,
                orderSelected ? Typeface.NORMAL : Typeface.BOLD);
        ((TextView) findViewById(R.id.textView7)).setTypeface(null,
                orderSelected ? Typeface.BOLD : Typeface.NORMAL);
    }
}
