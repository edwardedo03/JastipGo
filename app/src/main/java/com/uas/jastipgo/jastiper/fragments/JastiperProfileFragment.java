package com.uas.jastipgo.jastiper.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.uas.jastipgo.BottomSheetMenuFragment;
import com.uas.jastipgo.auth.LoginActivity;
import com.uas.jastipgo.R;
import com.uas.jastipgo.utils.SessionManager;

import java.util.ArrayList;
import java.util.Arrays;

public class JastiperProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_jastiper_profile, container, false);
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
        tvRole.setText("JASTIPER".equalsIgnoreCase(role) ? "Jastiper" : role);

        getParentFragmentManager().setFragmentResultListener(
                BottomSheetMenuFragment.RESULT_KEY, getViewLifecycleOwner(), (requestKey, result) -> {
                    String item = result.getString(BottomSheetMenuFragment.RESULT_ITEM);
                    if ("Log out".equals(item)) {
//                        SessionManager sessionManager = new SessionManager(requireContext());
                        sessionManager.clearSession();

                        Toast.makeText(requireContext(), "Berhasil Logout", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(requireContext(), LoginActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        requireActivity().finish();
                    } else if (item != null) {
                        Toast.makeText(requireContext(), item + " belum tersedia", Toast.LENGTH_SHORT).show();
                    }
                });

        ImageView settings = view.findViewById(R.id.jastiperProfileSettings);
        if (settings != null) {
            settings.setOnClickListener(button -> BottomSheetMenuFragment.newInstance(
                    "Akun Jastiper",
                    new ArrayList<>(Arrays.asList("Edit Profil", "Log out")),
                    new int[]{R.drawable.ic_profile_24, R.drawable.ic_chat_24, R.drawable.ic_logout_24})
                    .show(getParentFragmentManager(), "jastiper_profile_settings"));
        }
    }
}
