package com.uas.jastipgo;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import com.uas.jastipgo.buyer.activities.BuyerOfferDetailActivity;
import com.uas.jastipgo.jastiper.activities.JastiperWishlistDetailActivity;
import com.uas.jastipgo.models.NotificationModel;
import com.uas.jastipgo.repositories.NotificationRepository;
import com.uas.jastipgo.utils.SessionManager;
import java.util.ArrayList;

public class NotificationActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state){super.onCreate(state);WindowCompat.enableEdgeToEdge(getWindow());setContentView(R.layout.activity_notifications);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v,insets)->{Insets b=insets.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return insets;});findViewById(R.id.btnBack).setOnClickListener(v->finish());
        SessionManager session=new SessionManager(this);long userId=session.getUserId();boolean buyer=session.isBuyer();boolean jastiper=session.isJastiper();
        NotificationRepository repository=new NotificationRepository(this);LinearLayout container=findViewById(R.id.notificationsContainer);if(container.getChildCount()>1)container.removeViewAt(1);
        ArrayList<NotificationModel> notifications=buyer||jastiper?repository.getWishlistOfferNotifications(userId,buyer):new ArrayList<>();
        int insertAt=1;for(NotificationModel notification:notifications){View card=LayoutInflater.from(this).inflate(R.layout.notification_wishlist_layout,container,false);
            ((TextView)card.findViewById(R.id.notificationWishlistTitle)).setText(notification.getTitle());
            String verb="WISHLIST_OFFER_SUBMITTED".equals(notification.getType())?"mengajukan penawaran untuk":
                    "WISHLIST_OFFER_ACCEPTED".equals(notification.getType())?"menerima penawaran untuk":"menolak penawaran untuk";
            ((TextView)card.findViewById(R.id.notificationWishlistMessage)).setText(notification.getActorName()+" "+verb+" "+notification.getProductName()+".");
            ((TextView)card.findViewById(R.id.notificationWishlistTime)).setText(notification.getCreatedAt());
            card.findViewById(R.id.notificationWishlistUnread).setVisibility(notification.isRead()?View.INVISIBLE:View.VISIBLE);
            card.setOnClickListener(v->{NotificationModel valid=repository.getWishlistOfferNotification(notification.getId(),userId,buyer);if(valid==null)return;repository.markRead(valid.getId(),userId);
                Intent intent;if(buyer)intent=new Intent(this,BuyerOfferDetailActivity.class).putExtra(BuyerOfferDetailActivity.EXTRA_OFFER_ID,valid.getReferenceId());
                else if(jastiper)intent=new Intent(this,JastiperWishlistDetailActivity.class).putExtra(JastiperWishlistDetailActivity.EXTRA_OFFER_ID,valid.getReferenceId());else return;startActivity(intent);});
            container.addView(card,insertAt++);
        }
    }
}
