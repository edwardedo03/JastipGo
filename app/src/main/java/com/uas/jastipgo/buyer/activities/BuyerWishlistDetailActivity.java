package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.uas.jastipgo.R;
import com.uas.jastipgo.adapters.BuyerWishlistOfferAdapter;
import com.uas.jastipgo.models.WishlistModel;
import com.uas.jastipgo.repositories.WishlistOfferRepository;
import com.uas.jastipgo.repositories.WishlistRepository;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.SessionManager;
import java.io.File;
import java.util.ArrayList;

public class BuyerWishlistDetailActivity extends AppCompatActivity {
    public static final String EXTRA_WISHLIST_ID="wishlist_id";
    public static final String EXTRA_REMOVE_ID="wishlist_remove_id";
    private long wishlistId;
    private long buyerId;
    private WishlistRepository wishlists;
    private WishlistOfferRepository offers;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); WindowCompat.enableEdgeToEdge(getWindow()); setContentView(R.layout.activity_buyer_wishlist_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v,insets)->{Insets b=insets.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return insets;});
        SessionManager session=new SessionManager(this);if(!session.isBuyer()){finish();return;}
        wishlistId=getIntent().getLongExtra(EXTRA_WISHLIST_ID,-1); buyerId=session.getUserId();
        wishlists=new WishlistRepository(this); offers=new WishlistOfferRepository(this);
        WishlistModel item=wishlists.getWishlistById(wishlistId,buyerId);
        if(item==null){Toast.makeText(this,"Wishlist tidak tersedia.",Toast.LENGTH_SHORT).show();finish();return;}
        findViewById(R.id.btnBack).setOnClickListener(v->finish());
        ((TextView)findViewById(R.id.detailProduct)).setText(item.getTitle());
        ((TextView)findViewById(R.id.detailDescription)).setText(item.getDescription()==null||item.getDescription().trim().isEmpty()?item.getCountry():item.getCountry()+" · "+item.getDescription());
        View deleteWishlist=findViewById(R.id.tvDeleteWishlist);
        deleteWishlist.setContentDescription("Hapus "+item.getTitle()+" dari Wishlist");
        deleteWishlist.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Hapus Wishlist?").setMessage("Hapus "+item.getTitle()+" dari daftar Wishlist?").setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w)->{
            if(wishlists.deleteWishlist(wishlistId,buyerId)){setResult(RESULT_OK,new Intent().putExtra(EXTRA_REMOVE_ID,wishlistId));finish();}
            else Toast.makeText(this,"Wishlist gagal dihapus.",Toast.LENGTH_SHORT).show();
        }).show());
        ImageView photo=findViewById(R.id.detailPhoto); File file=LocalImageStorage.file(this,item.getImagePath());
        if(file!=null&&file.isFile()) photo.setImageURI(android.net.Uri.fromFile(file));
        ArrayList<com.uas.jastipgo.models.WishlistOfferModel> rows=offers.getOffersByWishlist(wishlistId,buyerId);
        ((TextView)findViewById(R.id.detailOfferCount)).setText(rows.size()+" penawaran diterima");
        RecyclerView list=findViewById(R.id.recyclerWishlistOffers); list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(new BuyerWishlistOfferAdapter(rows,offer->startActivity(new Intent(this,BuyerOfferDetailActivity.class).putExtra(BuyerOfferDetailActivity.EXTRA_OFFER_ID,offer.getId()))));
        findViewById(R.id.detailEmpty).setVisibility(rows.isEmpty()?View.VISIBLE:View.GONE);
    }
}
