package com.uas.jastipgo.jastiper.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.adapters.ChatAdapter;
import com.uas.jastipgo.models.ChatModel;
import com.uas.jastipgo.R;

import java.util.ArrayList;
import java.util.List;


public class JastiperChatFragment extends Fragment {

    public JastiperChatFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_chat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<ChatModel> chatList = new ArrayList<>();
        chatList.add(new ChatModel("Maya Putri", "Jaketnya sudah dibeli, struk saya kirim nanti.", "09:42", 2));
        chatList.add(new ChatModel("Rizky Pratama", "Bisa titip album edisi terbatas?", "08:15", 0));
        chatList.add(new ChatModel("Nadia Putri", "Link produk sudah saya kirim, Kak.", "Kemarin", 1));
        recyclerView.setAdapter(new ChatAdapter(chatList));
    }
}
