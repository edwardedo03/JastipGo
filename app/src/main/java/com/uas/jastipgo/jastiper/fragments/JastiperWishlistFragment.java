package com.uas.jastipgo.jastiper.fragments;

import android.content.Intent;
import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.uas.jastipgo.R;
import com.uas.jastipgo.adapters.WishlistDetailAdapter;
import com.uas.jastipgo.jastiper.activities.JastiperWishlistDetailActivity;
import com.uas.jastipgo.models.WishlistModel;
import com.uas.jastipgo.repositories.WishlistRepository;
import com.uas.jastipgo.utils.SessionManager;
import java.util.ArrayList;

public class JastiperWishlistFragment extends Fragment {
    private int selectedTab; private WishlistDetailAdapter adapter; private WishlistRepository repository; private long jastiperId;
    private LinearLayout[] tabs; private TextView[] labels; private View[] lines;
    private final ActivityResultLauncher<Intent> detailLauncher=registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),result->{if(result.getResultCode()==Activity.RESULT_OK){selectedTab=1;if(tabs!=null)update(tabs,labels,lines);render();}});
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater i,@Nullable ViewGroup c,@Nullable Bundle b){return i.inflate(R.layout.fragment_jastiper_wishlist,c,false);}
    @Override public void onViewCreated(@NonNull View view,@Nullable Bundle state){
        repository=new WishlistRepository(requireContext());jastiperId=new SessionManager(requireContext()).getUserId();
        RecyclerView list=view.findViewById(R.id.recyclerWishlistJastiper);list.setLayoutManager(new LinearLayoutManager(requireContext()));TextView empty=view.findViewById(R.id.emptyWishlistJastiper);
        adapter=new WishlistDetailAdapter(new ArrayList<>(),empty,this::openDetail);list.setAdapter(adapter);
        tabs=new LinearLayout[]{view.findViewById(R.id.tabWishlist),view.findViewById(R.id.tabWishlistSent)};
        labels=new TextView[]{view.findViewById(R.id.labelWishlist),view.findViewById(R.id.labelWishlistSent)};lines=new View[]{view.findViewById(R.id.lineWishlist),view.findViewById(R.id.lineWishlistSent)};
        for(int i=0;i<tabs.length;i++){final int index=i;tabs[i].setOnClickListener(v->{selectedTab=index;update(tabs,labels,lines);render();});}update(tabs,labels,lines);render();
    }
    @Override public void onResume(){super.onResume();render();}
    private void render(){if(adapter!=null)adapter.setItems(selectedTab==0?repository.getActiveWishlistsForJastiper(jastiperId):repository.getSubmittedWishlistsForJastiper(jastiperId));}
    private void openDetail(WishlistModel item){detailLauncher.launch(new Intent(requireContext(),JastiperWishlistDetailActivity.class).putExtra(JastiperWishlistDetailActivity.EXTRA_WISHLIST_ID,item.getId()));}
    private void update(LinearLayout[] tabs,TextView[] labels,View[] lines){for(int i=0;i<tabs.length;i++){boolean active=i==selectedTab;tabs[i].setSelected(active);labels[i].setTypeface(null,active?android.graphics.Typeface.BOLD:android.graphics.Typeface.NORMAL);lines[i].setVisibility(active?View.VISIBLE:View.INVISIBLE);}}
}
