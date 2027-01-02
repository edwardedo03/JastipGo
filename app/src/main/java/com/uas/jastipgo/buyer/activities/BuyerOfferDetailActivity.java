package com.uas.jastipgo.buyer.activities;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.WishlistModel;
import com.uas.jastipgo.models.WishlistOfferModel;
import com.uas.jastipgo.repositories.WishlistOfferRepository;
import com.uas.jastipgo.repositories.WishlistRepository;
import com.uas.jastipgo.repositories.OrderRepository;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.SessionManager;
import java.io.File;

public class BuyerOfferDetailActivity extends AppCompatActivity {
    public static final String EXTRA_OFFER_ID="offer_id";
    private long buyerId,offerId; private WishlistOfferRepository repository;
    @Override protected void onCreate(Bundle state){super.onCreate(state);WindowCompat.enableEdgeToEdge(getWindow());setContentView(R.layout.activity_buyer_offer_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v,insets)->{Insets b=insets.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return insets;});
        SessionManager session=new SessionManager(this);if(!session.isBuyer()){finish();return;}buyerId=session.getUserId();offerId=getIntent().getLongExtra(EXTRA_OFFER_ID,-1);repository=new WishlistOfferRepository(this);
        WishlistOfferModel offer=repository.getOfferById(offerId,buyerId,true);
        if(offer==null){Toast.makeText(this,"Penawaran tidak tersedia.",Toast.LENGTH_SHORT).show();finish();return;}
        WishlistModel wishlist=new WishlistRepository(this).getWishlistById(offer.getWishlistId(),buyerId);if(wishlist==null){finish();return;}
        findViewById(R.id.btnBack).setOnClickListener(v->finish());
        ((TextView)findViewById(R.id.detailProduct)).setText(wishlist.getTitle());
        String description=wishlist.getDescription()==null||wishlist.getDescription().trim().isEmpty()?"":wishlist.getDescription().trim()+"\n";
        ((TextView)findViewById(R.id.detailDescription)).setText(description+wishlist.getCountry()+" · Kurs "+offer.getCurrencyCode()+"→IDR "+offer.getExchangeRate()+" · Status "+offer.getStatus());
        ((TextView)findViewById(R.id.detailBuyer)).setText("Jastiper · "+offer.getStatus());((TextView)findViewById(R.id.offerJastiper)).setText(offer.getJastiperName());
        ((TextView)findViewById(R.id.offerProductPrice)).setText(CurrencyUtils.formatPrice(offer.getProductPriceOriginal(),offer.getCurrencyCode())+" ("+CurrencyUtils.formatPrice(offer.getProductPriceIdr(),"IDR")+")");
        ((TextView)findViewById(R.id.offerFee)).setText(CurrencyUtils.formatPrice(offer.getServiceFee(),"IDR"));
        ((TextView)findViewById(R.id.offerTotal)).setText(CurrencyUtils.formatPrice(offer.getOfferedPrice(),"IDR"));
        ImageView image=findViewById(R.id.detailPhoto);File file=LocalImageStorage.file(this,offer.getImagePath());if(file!=null&&file.isFile())image.setImageURI(Uri.fromFile(file));else{File wish=LocalImageStorage.file(this,wishlist.getImagePath());if(wish!=null&&wish.isFile())image.setImageURI(Uri.fromFile(wish));}
        TextView reject=findViewById(R.id.detailSecondaryButton),accept=findViewById(R.id.detailPrimaryButton);boolean pending="PENDING".equals(offer.getStatus());
        boolean accepted="ACCEPTED".equals(offer.getStatus());long parentOrderId=new OrderRepository(new DatabaseHelper(this)).getParentOrderForWishlistOffer(offerId,buyerId);
        reject.setVisibility(pending?View.VISIBLE:View.GONE);accept.setVisibility(pending||accepted?View.VISIBLE:View.GONE);
        if(accepted)accept.setText(parentOrderId>0?"Lihat Pesanan":"Lanjut ke Checkout");
        reject.setOnClickListener(v->decide(false));accept.setOnClickListener(v->{if(pending){decide(true);return;}
            Intent next=parentOrderId>0?new Intent(this,OrderDetailActivity.class).putExtra(OrderDetailActivity.EXTRA_PARENT_ORDER_ID,parentOrderId)
                    :new Intent(this,CheckoutActivity.class).putExtra(CheckoutActivity.EXTRA_WISHLIST_OFFER_ID,offerId);startActivity(next);});
    }
    private void decide(boolean accept){boolean changed=accept?repository.acceptOffer(offerId,buyerId):repository.rejectOffer(offerId,buyerId);Toast.makeText(this,changed?(accept?"Penawaran diterima":"Penawaran ditolak"):"Status penawaran sudah berubah.",Toast.LENGTH_SHORT).show();if(changed)finish();}
}
