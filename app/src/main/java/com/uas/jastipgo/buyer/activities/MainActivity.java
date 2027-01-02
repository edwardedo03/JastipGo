package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.graphics.Typeface;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.uas.jastipgo.ChatFragment;
import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.repositories.OrderRepository;
import com.uas.jastipgo.buyer.fragments.HomeFragment;
import com.uas.jastipgo.buyer.fragments.OrderFragment;
import com.uas.jastipgo.buyer.fragments.ProfileFragment;

public class MainActivity extends AppCompatActivity {
    @Override protected void onResume() {
        super.onResume();
        new OrderRepository(new DatabaseHelper(this)).expirePendingOrders();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (savedInstanceState == null && !handleOpenTab(getIntent())) {
            loadFragment(new HomeFragment());
        }

        LinearLayout navHome = findViewById(R.id.navHome);
        LinearLayout navOrder = findViewById(R.id.navOrder);
        LinearLayout navChat = findViewById(R.id.navChat);
        LinearLayout navProfile = findViewById(R.id.navProfile);

        if (navHome != null) {
            navHome.setOnClickListener(v -> loadFragment(new HomeFragment()));
        }

        if (navOrder != null) {
            navOrder.setOnClickListener(v -> loadFragment(new OrderFragment()));
        }

        if (navChat != null) {
            navChat.setOnClickListener(v -> loadFragment(new ChatFragment()));
        }

        if (navProfile != null) {
            navProfile.setOnClickListener(v -> loadFragment(new ProfileFragment()));
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleOpenTab(intent);
    }

    private boolean handleOpenTab(Intent intent) {
        if (intent != null && "order".equals(intent.getStringExtra("open_tab"))) {
            loadFragment(new OrderFragment());
            return true;
        }
        return false;
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainerView2, fragment)
                .commit();

        int[] labelIds = {R.id.textView6, R.id.textView7, R.id.textView8, R.id.textView9};
        int[] iconIds = {R.id.imageView2, R.id.imageView3, R.id.imageView4, R.id.imageView5};
        int[] tabIds = {R.id.navHome, R.id.navOrder, R.id.navChat, R.id.navProfile};
        int[] activeIcons = {R.drawable.ic_home_24, R.drawable.ic_receipt_24,
                R.drawable.ic_chat_24, R.drawable.ic_profile_24};
        int[] inactiveIcons = {R.drawable.ic_home_outline_24, R.drawable.ic_receipt_outline_24,
                R.drawable.ic_chat_outline_24, R.drawable.ic_profile_outline_24};
        int selectedTab = fragment instanceof OrderFragment ? 1
                : fragment instanceof ChatFragment ? 2
                : fragment instanceof ProfileFragment ? 3 : 0;
        int activeColor = getColor(R.color.jastip_green);
        int inactiveColor = getColor(R.color.jastip_nav_inactive);

        for (int i = 0; i < labelIds.length; i++) {
            boolean active = i == selectedTab;
            ImageView icon = findViewById(iconIds[i]);
            icon.setImageResource(active ? activeIcons[i] : inactiveIcons[i]);
            icon.setColorFilter(active ? activeColor : inactiveColor);
            icon.setScaleX(active ? 1.15f : 1f);
            icon.setScaleY(active ? 1.15f : 1f);

            TextView label = findViewById(labelIds[i]);
            label.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
            label.setTextSize(active ? 12 : 11);
            label.setTextColor(active ? activeColor : inactiveColor);
            findViewById(tabIds[i]).setSelected(active);
        }
    }
}
