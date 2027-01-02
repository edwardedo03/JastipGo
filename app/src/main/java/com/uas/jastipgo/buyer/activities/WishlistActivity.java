package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.uas.jastipgo.R;
import com.uas.jastipgo.adapters.WishlistDetailAdapter;
import com.uas.jastipgo.models.WishlistModel;
import com.uas.jastipgo.repositories.WishlistRepository;
import com.uas.jastipgo.utils.SessionManager;
import java.util.ArrayList;

public class WishlistActivity extends AppCompatActivity {
    private WishlistDetailAdapter adapter; private WishlistRepository repository; private long buyerId;
    private final ActivityResultLauncher<Intent> detailLauncher=registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),r->refresh());
    @Override protected void onCreate(Bundle state){super.onCreate(state);WindowCompat.enableEdgeToEdge(getWindow());setContentView(R.layout.activity_wishlist);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v,insets)->{Insets b=insets.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return insets;});
        buyerId=new SessionManager(this).getUserId();repository=new WishlistRepository(this);findViewById(R.id.btnBack).setOnClickListener(v->finish());
        TextView empty=findViewById(R.id.tvEmptyWishlist); RecyclerView list=findViewById(R.id.rvWishlistDetail);list.setLayoutManager(new LinearLayoutManager(this));
        adapter=new WishlistDetailAdapter(new ArrayList<>(),empty,item->detailLauncher.launch(new Intent(this,BuyerWishlistDetailActivity.class).putExtra(BuyerWishlistDetailActivity.EXTRA_WISHLIST_ID,item.getId())));
        list.setAdapter(adapter);refresh();
    }
    @Override protected void onResume(){super.onResume();refresh();}
    private void refresh(){if(repository!=null&&adapter!=null)adapter.setItems(repository.getWishlistsByBuyer(buyerId));}
}
