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
import com.uas.jastipgo.models.NotificationModel;
import com.uas.jastipgo.repositories.NotificationRepository;
import com.uas.jastipgo.utils.SessionManager;

public class NotificationActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state){super.onCreate(state);WindowCompat.enableEdgeToEdge(getWindow());setContentView(R.layout.activity_notifications);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v,insets)->{Insets b=insets.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return insets;});findViewById(R.id.btnBack).setOnClickListener(v->finish());
        long userId=new SessionManager(this).getUserId();LinearLayout container=findViewById(R.id.notificationsContainer);if(container.getChildCount()>1)container.removeViewAt(1);
        int insertAt=1;for(NotificationModel notification:new NotificationRepository(this).getWishlistOfferNotifications(userId)){View card=LayoutInflater.from(this).inflate(R.layout.notification_wishlist_layout,container,false);
            ((TextView)card.findViewById(R.id.notificationWishlistTitle)).setText(notification.getTitle());
            ((TextView)card.findViewById(R.id.notificationWishlistMessage)).setText(notification.getJastiperName()+" mengajukan penawaran untuk "+notification.getProductName()+".");
            ((TextView)card.findViewById(R.id.notificationWishlistTime)).setText(notification.getCreatedAt());
            card.findViewById(R.id.notificationWishlistUnread).setVisibility(notification.isRead()?View.INVISIBLE:View.VISIBLE);
            card.setOnClickListener(v->{new NotificationRepository(this).markRead(notification.getId(),userId);startActivity(new Intent(this,BuyerOfferDetailActivity.class).putExtra(BuyerOfferDetailActivity.EXTRA_OFFER_ID,notification.getReferenceId()));});
            container.addView(card,insertAt++);
        }
    }
}
