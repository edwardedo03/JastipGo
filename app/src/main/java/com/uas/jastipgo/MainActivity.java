package com.uas.jastipgo;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.fragment.app.Fragment;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_OPEN_TAB = "open_tab";
    public static final String TAB_VALUE_ORDER = "order";

    private static final String STATE_ACTIVE_TAB = "state_active_tab";
    private static final int TAB_HOME = 0;
    private static final int TAB_ORDER = 1;
    private static final int TAB_CHAT = 2;
    private static final int TAB_PROFILE = 3;

    private int currentTab = TAB_HOME;
    private ImageView ivHome, ivOrder, ivChat, ivProfile;
    private TextView tvHome, tvOrder, tvChat, tvProfile;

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

        LinearLayout navHome = findViewById(R.id.navHome);
        LinearLayout navOrder = findViewById(R.id.navOrder);
        LinearLayout navChat = findViewById(R.id.navChat);
        LinearLayout navProfile = findViewById(R.id.navProfile);

        ivHome = findViewById(R.id.imageView2);
        ivOrder = findViewById(R.id.imageView3);
        ivChat = findViewById(R.id.imageView4);
        ivProfile = findViewById(R.id.imageView5);

        tvHome = findViewById(R.id.textView6);
        tvOrder = findViewById(R.id.textView7);
        tvChat = findViewById(R.id.textView8);
        tvProfile = findViewById(R.id.textView9);

        if (savedInstanceState == null) {
            if (shouldOpenOrderTab(getIntent())) {
                openOrderTab();
            } else {
                openHomeTab();
            }
        } else {
            currentTab = savedInstanceState.getInt(STATE_ACTIVE_TAB, TAB_HOME);
            setActiveTab(currentTab);
        }

        if (navHome != null) {
            navHome.setOnClickListener(v -> openHomeTab());
        }

        if (navOrder != null) {
            navOrder.setOnClickListener(v -> openOrderTab());
        }

        if (navChat != null) {
            navChat.setOnClickListener(v -> {
                loadFragment(new ChatFragment());
                setActiveTab(TAB_CHAT);
            });
        }

        if (navProfile != null) {
            navProfile.setOnClickListener(v -> {
                loadFragment(new ProfileFragment());
                setActiveTab(TAB_PROFILE);
            });
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_ACTIVE_TAB, currentTab);
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (shouldOpenOrderTab(intent)) {
            openOrderTab();
        }
    }

    private boolean shouldOpenOrderTab(Intent intent) {
        return intent != null && TAB_VALUE_ORDER.equals(intent.getStringExtra(EXTRA_OPEN_TAB));
    }

    public void openHomeTab() {
        loadFragment(new HomeFragment());
        setActiveTab(TAB_HOME);
    }

    public void openOrderTab() {
        loadFragment(new OrderFragment());
        setActiveTab(TAB_ORDER);
    }

    private void setActiveTab(int activeTab) {
        currentTab = activeTab;
        int activeColor = ContextCompat.getColor(this, R.color.accent);
        int inactiveColor = ContextCompat.getColor(this, R.color.text_secondary);

        updateTabVisual(ivHome, tvHome, activeTab == TAB_HOME, activeColor, inactiveColor);
        updateTabVisual(ivOrder, tvOrder, activeTab == TAB_ORDER, activeColor, inactiveColor);
        updateTabVisual(ivChat, tvChat, activeTab == TAB_CHAT, activeColor, inactiveColor);
        updateTabVisual(ivProfile, tvProfile, activeTab == TAB_PROFILE, activeColor, inactiveColor);
    }

    private void updateTabVisual(ImageView icon, TextView label, boolean isActive, int activeColor, int inactiveColor) {
        int color = isActive ? activeColor : inactiveColor;
        if (icon != null) {
            ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(color));
        }
        if (label != null) {
            label.setTextColor(color);
            label.setTypeface(null, isActive ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainerView2, fragment)
                .commit();
    }
}
