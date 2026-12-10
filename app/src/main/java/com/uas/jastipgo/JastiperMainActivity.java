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
        findViewById(R.id.navRequest).setOnClickListener(v -> loadFragment(new JastiperRequestFragment()));
        findViewById(R.id.navChat).setOnClickListener(v -> loadFragment(new JastiperChatFragment()));
        findViewById(R.id.navProfile).setOnClickListener(v -> loadFragment(new JastiperProfileFragment()));

        if (savedInstanceState == null) {
            loadFragment(new JastiperHomeFragment());
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainerView, fragment)
                .commit();

        boolean orderSelected = fragment instanceof JastiperOrderFragment;
        boolean requestSelected = fragment instanceof JastiperRequestFragment;
        boolean chatSelected = fragment instanceof JastiperChatFragment;
        boolean profileSelected = fragment instanceof JastiperProfileFragment;
        View navHome = findViewById(R.id.navHome);
        View navOrder = findViewById(R.id.navOrder);
        View navRequest = findViewById(R.id.navRequest);
        View navChat = findViewById(R.id.navChat);
        View navProfile = findViewById(R.id.navProfile);
        navHome.setSelected(!orderSelected && !requestSelected && !chatSelected && !profileSelected);
        navOrder.setSelected(orderSelected);
        navRequest.setSelected(requestSelected);
        navChat.setSelected(chatSelected);
        navProfile.setSelected(profileSelected);
        navHome.setContentDescription("Home" + (!orderSelected && !requestSelected && !chatSelected && !profileSelected ? ", dipilih" : ""));
        navOrder.setContentDescription("Order" + (orderSelected ? ", dipilih" : ""));
        navRequest.setContentDescription("Request" + (requestSelected ? ", dipilih" : ""));
        navChat.setContentDescription("Chat" + (chatSelected ? ", dipilih" : ""));
        navProfile.setContentDescription("Profile" + (profileSelected ? ", dipilih" : ""));
        ((TextView) findViewById(R.id.textView6)).setTypeface(null,
                orderSelected || requestSelected || chatSelected || profileSelected ? Typeface.NORMAL : Typeface.BOLD);
        ((TextView) findViewById(R.id.textView7)).setTypeface(null,
                orderSelected ? Typeface.BOLD : Typeface.NORMAL);
        ((TextView) findViewById(R.id.textView10)).setTypeface(null,
                requestSelected ? Typeface.BOLD : Typeface.NORMAL);
        ((TextView) findViewById(R.id.textView8)).setTypeface(null,
                chatSelected ? Typeface.BOLD : Typeface.NORMAL);
        ((TextView) findViewById(R.id.textView9)).setTypeface(null,
                profileSelected ? Typeface.BOLD : Typeface.NORMAL);
    }
}
