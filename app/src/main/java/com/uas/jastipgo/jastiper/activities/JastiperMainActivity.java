package com.uas.jastipgo.jastiper.activities;

import android.os.Bundle;
import android.graphics.Typeface;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.uas.jastipgo.jastiper.fragments.JastiperChatFragment;
import com.uas.jastipgo.jastiper.fragments.JastiperHomeFragment;
import com.uas.jastipgo.jastiper.fragments.JastiperOrderFragment;
import com.uas.jastipgo.jastiper.fragments.JastiperProfileFragment;
import com.uas.jastipgo.jastiper.fragments.JastiperRequestFragment;
import com.uas.jastipgo.jastiper.fragments.JastiperWishlistFragment;
import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.repositories.OrderRepository;

public class JastiperMainActivity extends AppCompatActivity {

    @Override protected void onResume() {
        super.onResume();
        new OrderRepository(new DatabaseHelper(this)).expirePendingOrders();
    }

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
        findViewById(R.id.navRequest).setOnClickListener(v -> loadFragment(new JastiperRequestFragment()));
        findViewById(R.id.navWishlist).setOnClickListener(v -> loadFragment(new JastiperWishlistFragment()));
        findViewById(R.id.navChat).setOnClickListener(v -> loadFragment(new JastiperChatFragment()));
        findViewById(R.id.navProfile).setOnClickListener(v -> loadFragment(new JastiperProfileFragment()));

        if (savedInstanceState == null) {
            loadFragment(new JastiperHomeFragment());
        }
    }

    public void openOrderTab() {
        loadFragment(new JastiperOrderFragment());
    }

    public void openRequestTab() {
        loadFragment(new JastiperRequestFragment());
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainerView, fragment)
                .commit();

        boolean orderSelected = fragment instanceof JastiperOrderFragment;
        boolean requestSelected = fragment instanceof JastiperRequestFragment;
        boolean wishlistSelected = fragment instanceof JastiperWishlistFragment;
        boolean chatSelected = fragment instanceof JastiperChatFragment;
        boolean profileSelected = fragment instanceof JastiperProfileFragment;
        View navHome = findViewById(R.id.navHome);
        View navOrder = findViewById(R.id.navOrder);
        View navRequest = findViewById(R.id.navRequest);
        View navChat = findViewById(R.id.navChat);
        View navProfile = findViewById(R.id.navProfile);
        navHome.setSelected(!orderSelected && !requestSelected && !wishlistSelected && !chatSelected && !profileSelected);
        navOrder.setSelected(orderSelected);
        navRequest.setSelected(requestSelected);
        View navWishlist = findViewById(R.id.navWishlist);
        navWishlist.setSelected(wishlistSelected);
        navChat.setSelected(chatSelected);
        navProfile.setSelected(profileSelected);
        navHome.setContentDescription("Home" + (!orderSelected && !requestSelected && !wishlistSelected && !chatSelected && !profileSelected ? ", dipilih" : ""));
        navOrder.setContentDescription("Order" + (orderSelected ? ", dipilih" : ""));
        navRequest.setContentDescription("Request" + (requestSelected ? ", dipilih" : ""));
        navWishlist.setContentDescription("Wishlist" + (wishlistSelected ? ", dipilih" : ""));
        navChat.setContentDescription("Chat" + (chatSelected ? ", dipilih" : ""));
        navProfile.setContentDescription("Profile" + (profileSelected ? ", dipilih" : ""));

        int[] labelIds = {R.id.textView6, R.id.textView7, R.id.textWishlist, R.id.textView10, R.id.textView8, R.id.textView9};
        int[] iconIds = {R.id.imageView2, R.id.imageView3, R.id.imageWishlist, R.id.imageView6, R.id.imageView4, R.id.imageView5};
        int[] activeIcons = {R.drawable.ic_home_24, R.drawable.ic_receipt_24,
                R.drawable.ic_request_24, R.drawable.ic_request_24, R.drawable.ic_chat_24, R.drawable.ic_profile_24};
        int[] inactiveIcons = {R.drawable.ic_home_outline_24, R.drawable.ic_receipt_outline_24,
                R.drawable.ic_request_outline_24, R.drawable.ic_request_outline_24, R.drawable.ic_chat_outline_24,
                R.drawable.ic_profile_outline_24};
        int selectedTab = orderSelected ? 1 : wishlistSelected ? 2 : requestSelected ? 3 : chatSelected ? 4 : profileSelected ? 5 : 0;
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
        }
    }
}
