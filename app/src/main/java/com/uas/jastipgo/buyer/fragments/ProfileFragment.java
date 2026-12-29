package com.uas.jastipgo.buyer.fragments;

import android.os.Bundle;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.uas.jastipgo.BottomSheetMenuFragment;
import com.uas.jastipgo.auth.LoginActivity;
import com.uas.jastipgo.NotificationActivity;
import com.uas.jastipgo.R;
import com.uas.jastipgo.adapters.WishlistAdapter;
import com.uas.jastipgo.repositories.WishlistRepository;
import com.uas.jastipgo.buyer.activities.WishlistActivity;
import com.uas.jastipgo.utils.SessionManager;

import java.util.ArrayList;
import java.util.Arrays;

public class ProfileFragment extends Fragment {

    private WishlistAdapter wishlistAdapter;

    public ProfileFragment() {
        // Required empty public constructor
    }

    public static ProfileFragment newInstance(String param1, String param2) {
        ProfileFragment fragment = new ProfileFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SessionManager sessionManager = new SessionManager(requireContext());

        String fullname = sessionManager.getFullName();
        String email = sessionManager.getEmail();
        String role = sessionManager.getRole();
        String phone = sessionManager.getPhone();
        String address = sessionManager.getAddress();

        TextView tvFullName = view.findViewById(R.id.tvFullName);
        TextView tvEmail = view.findViewById(R.id.tvEmail);
        TextView tvRole = view.findViewById(R.id.tvRole);

        tvFullName.setText(fullname != null ? fullname : "Nama belum tersedia");
        tvEmail.setText(email != null ? email : "Email belum tersedia");
        tvRole.setText("BUYER".equalsIgnoreCase(role) ? "Pembeli" : role);

        getParentFragmentManager().setFragmentResultListener(
                BottomSheetMenuFragment.RESULT_KEY, getViewLifecycleOwner(), (requestKey, result) -> {
                    String selectedItem = result.getString(BottomSheetMenuFragment.RESULT_ITEM);
                    if ("Notifikasi".equals(selectedItem)) {
                        startActivity(new Intent(requireContext(), NotificationActivity.class));
                    } else if ("Log out".equals(selectedItem)) {
//                        SessionManager sessionManager = new SessionManager(requireContext());
                        sessionManager.clearSession();

                        Toast.makeText(requireContext(), "Berhasil Logout", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(requireContext(), LoginActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        requireActivity().finish();
                    } else if (selectedItem != null) {
                        Toast.makeText(requireContext(), selectedItem + " belum tersedia", Toast.LENGTH_SHORT).show();
                    }
                });

        ImageView settingsButton = view.findViewById(R.id.imageView12);
        if (settingsButton != null) {
            settingsButton.setOnClickListener(button -> BottomSheetMenuFragment.newInstance(
                    "Pengaturan",
                    new ArrayList<>(Arrays.asList("Edit Profil", "Log out")),
                    new int[]{R.drawable.ic_profile_24, R.drawable.ic_logout_24})
                    .show(getParentFragmentManager(), "profile_settings"));
        }

        view.findViewById(R.id.textView37).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), WishlistActivity.class)));
        view.findViewById(R.id.textView38).setOnClickListener(v ->
                new AddWishlistBottomSheetFragment().show(getParentFragmentManager(), "add_wishlist"));

        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewWishlist);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
            wishlistAdapter = new WishlistAdapter(WishlistRepository.getPreviewItems());
            recyclerView.setAdapter(wishlistAdapter);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (wishlistAdapter != null) wishlistAdapter.setWishlistList(WishlistRepository.getPreviewItems());
    }
}
