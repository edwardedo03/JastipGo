package com.uas.jastipgo.jastiper.activities;

import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import com.uas.jastipgo.R;
import com.uas.jastipgo.models.WishlistModel;
import com.uas.jastipgo.models.WishlistOfferModel;
import com.uas.jastipgo.repositories.WishlistOfferRepository;
import com.uas.jastipgo.repositories.WishlistRepository;
import com.uas.jastipgo.services.ExchangeRateService;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.SessionManager;
import java.io.File;
import java.math.BigDecimal;

public class JastiperWishlistDetailActivity extends AppCompatActivity {
    public static final String EXTRA_WISHLIST_ID="wishlist_id";
    public static final String EXTRA_OFFER_ID="offer_id";
    private EditText productPrice,serviceFee; private TextView totalPreview,send; private ImageView photoPreview; private TextView removePhoto;
    private WishlistModel wishlist; private BigDecimal rate; private String rateDate; private Uri selectedPhoto;
    private ExchangeRateService rateService;
    private final ActivityResultLauncher<String> photoPicker=registerForActivityResult(new ActivityResultContracts.GetContent(),uri->{if(uri!=null){selectedPhoto=uri;photoPreview.setImageURI(uri);photoPreview.setVisibility(View.VISIBLE);removePhoto.setVisibility(View.VISIBLE);}});
    @Override protected void onCreate(Bundle state){super.onCreate(state);WindowCompat.enableEdgeToEdge(getWindow());setContentView(R.layout.activity_jastiper_wishlist_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v,insets)->{Insets b=insets.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return insets;});
        SessionManager session=new SessionManager(this);if(!session.isJastiper()){finish();return;}
        long offerId=getIntent().getLongExtra(EXTRA_OFFER_ID,-1);
        WishlistOfferModel openedOffer=offerId>0?new WishlistOfferRepository(this).getOfferById(offerId,session.getUserId(),false):null;
        if(offerId>0&&openedOffer==null){Toast.makeText(this,"Notifikasi penawaran tidak tersedia.",Toast.LENGTH_SHORT).show();finish();return;}
        long id=openedOffer==null?getIntent().getLongExtra(EXTRA_WISHLIST_ID,-1):openedOffer.getWishlistId();
        wishlist=new WishlistRepository(this).getWishlistById(id);
        if(wishlist==null){Toast.makeText(this,"Wishlist sudah tidak tersedia.",Toast.LENGTH_SHORT).show();finish();return;}
        findViewById(R.id.btnBack).setOnClickListener(v->finish());
        ((TextView)findViewById(R.id.detailProduct)).setText(wishlist.getTitle());((TextView)findViewById(R.id.detailBuyer)).setText(wishlist.getBuyerName());
        String description=wishlist.getDescription()==null||wishlist.getDescription().trim().isEmpty()?"Deskripsi belum tersedia.":wishlist.getDescription();
        ((TextView)findViewById(R.id.detailDescription)).setText(description+" · "+wishlist.getOfferCount()+" penawaran masuk");
        ((TextView)findViewById(R.id.detailCountry)).setText(wishlist.getCountry()+" · "+wishlist.getCurrencyCode());
        ImageView wishlistPhoto=findViewById(R.id.detailPhoto);File wf=LocalImageStorage.file(this,wishlist.getImagePath());if(wf!=null&&wf.isFile())wishlistPhoto.setImageURI(Uri.fromFile(wf));
        productPrice=findViewById(R.id.inputProductPrice);serviceFee=findViewById(R.id.inputServiceFee);totalPreview=findViewById(R.id.offerTotalPreview);send=findViewById(R.id.detailPrimaryButton);
        productPrice.setHint("Harga dalam "+wishlist.getCurrencyCode());serviceFee.setHint("Fee dalam IDR");send.setEnabled(false);
        TextWatcher watcher=new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){updateTotal();}public void afterTextChanged(Editable e){}};productPrice.addTextChangedListener(watcher);serviceFee.addTextChangedListener(watcher);
        photoPreview=findViewById(R.id.offerPhotoPreview);removePhoto=findViewById(R.id.removePhoto);findViewById(R.id.choosePhoto).setOnClickListener(v->photoPicker.launch("image/*"));
        removePhoto.setOnClickListener(v->{selectedPhoto=null;photoPreview.setImageDrawable(null);photoPreview.setVisibility(View.GONE);removePhoto.setVisibility(View.GONE);});
        send.setOnClickListener(v->submit());
        if(openedOffer!=null){showOffer(openedOffer);}
        else if(!"ACTIVE".equals(wishlist.getStatus())){send.setEnabled(false);send.setText("Wishlist selesai");}
        else if(new WishlistOfferRepository(this).hasJastiperSubmittedOffer(id,new SessionManager(this).getUserId())){send.setEnabled(false);send.setText("Penawaran sudah dikirim");}
        else loadRate();
    }
    private void showOffer(WishlistOfferModel offer){
        productPrice.setText(String.valueOf(offer.getProductPriceOriginal()));serviceFee.setText(String.valueOf(offer.getServiceFee()));
        productPrice.setEnabled(false);serviceFee.setEnabled(false);findViewById(R.id.choosePhoto).setEnabled(false);removePhoto.setEnabled(false);
        send.setEnabled(false);send.setText(offer.getStatus());
        totalPreview.setText("Kurs snapshot "+offer.getCurrencyCode()+"→IDR: "+offer.getExchangeRate()+" · Produk "+CurrencyUtils.formatPrice(offer.getProductPriceIdr(),"IDR")+
                " · Fee "+CurrencyUtils.formatPrice(offer.getServiceFee(),"IDR")+" · Total "+CurrencyUtils.formatPrice(offer.getOfferedPrice(),"IDR"));
        File file=LocalImageStorage.file(this,offer.getImagePath());if(file!=null&&file.isFile()){photoPreview.setImageURI(Uri.fromFile(file));photoPreview.setVisibility(View.VISIBLE);}
    }
    private void loadRate(){rateService=new ExchangeRateService();if("IDR".equals(wishlist.getCurrencyCode())){rate=BigDecimal.ONE;rateDate="same currency";send.setEnabled(true);updateTotal();return;}
        rateService.fetchRate(wishlist.getCurrencyCode(),"IDR",new ExchangeRateService.Callback(){
            @Override public void onSuccess(BigDecimal value,String date){rate=value;rateDate=date;send.setEnabled(true);updateTotal();}
            @Override public void onError(String message){Toast.makeText(JastiperWishlistDetailActivity.this,message,Toast.LENGTH_LONG).show();}
        });
    }
    private long amount(EditText input){String s=input.getText().toString().trim();return s.isEmpty()?0:Long.parseLong(s);}
    private void updateTotal(){try{long original=amount(productPrice),fee=amount(serviceFee);long converted=rate==null?0:CurrencyUtils.convertToIdr(original,rate);long total=Math.addExact(converted,fee);totalPreview.setText("Produk: "+CurrencyUtils.formatPrice(converted,"IDR")+" · Fee: "+CurrencyUtils.formatPrice(fee,"IDR")+" · Total: "+CurrencyUtils.formatPrice(total,"IDR"));}catch(Exception e){totalPreview.setText("Total penawaran: masukkan nominal valid");}}
    private void submit(){if(rate==null){Toast.makeText(this,"Kurs belum tersedia, coba lagi nanti.",Toast.LENGTH_LONG).show();return;}long original,fee,converted;try{original=amount(productPrice);fee=amount(serviceFee);if(original<=0||fee<0)throw new IllegalArgumentException();converted=CurrencyUtils.convertToIdr(original,rate);}catch(Exception e){Toast.makeText(this,"Isi harga produk dan fee dengan nominal valid.",Toast.LENGTH_SHORT).show();return;}
        String path=null;try{if(selectedPhoto!=null)path=LocalImageStorage.copy(this,selectedPhoto,"wishlist_offer_images");new WishlistOfferRepository(this).createOffer(wishlist.getId(),new SessionManager(this).getUserId(),original,wishlist.getCurrencyCode(),rate.toPlainString(),converted,fee,path,null);Toast.makeText(this,"Penawaran berhasil dikirim",Toast.LENGTH_SHORT).show();setResult(RESULT_OK);finish();}
        catch(Exception e){if(path!=null)LocalImageStorage.delete(this,path);boolean duplicate=new WishlistOfferRepository(this).hasJastiperSubmittedOffer(wishlist.getId(),new SessionManager(this).getUserId());Toast.makeText(this,duplicate?"Anda sudah mengajukan penawaran untuk Wishlist ini.":"Penawaran gagal: "+(e.getMessage()==null?"coba lagi":e.getMessage()),Toast.LENGTH_LONG).show();}
    }
    @Override protected void onDestroy(){if(rateService!=null)rateService.close();super.onDestroy();}
}
