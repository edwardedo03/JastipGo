package com.uas.jastipgo.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.NotificationModel;
import java.util.ArrayList;

public final class NotificationRepository {
    private final DatabaseHelper helper;
    public NotificationRepository(Context context){helper=new DatabaseHelper(context.getApplicationContext());}

    public ArrayList<NotificationModel> getWishlistOfferNotifications(long userId,boolean buyer){
        ArrayList<NotificationModel> rows=new ArrayList<>();
        String types=buyer?"n.type='WISHLIST_OFFER_SUBMITTED'":"n.type IN ('WISHLIST_OFFER_ACCEPTED','WISHLIST_OFFER_REJECTED')";
        String ownership=buyer?"w.buyer_id=n.user_id":"o.jastiper_id=n.user_id";
        String actor=buyer?"o.jastiper_id":"w.buyer_id";
        String sql="SELECT n._id,n.reference_id,n.title,n.message,n.type,n.created_at,n.is_read,u.full_name,w.product_name FROM notifications n "+
                "JOIN wishlist_offers o ON o._id=n.reference_id JOIN wishlists w ON w._id=o.wishlist_id JOIN users u ON u._id="+actor+" "+
                "WHERE n.user_id=? AND "+types+" AND "+ownership+" ORDER BY n.created_at DESC,n._id DESC";
        try(Cursor c=helper.getReadableDatabase().rawQuery(sql,new String[]{String.valueOf(userId)})){
            while(c.moveToNext())rows.add(new NotificationModel(c.getLong(0),c.getLong(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getInt(6)!=0,c.getString(7),c.getString(8)));
        }
        return rows;
    }

    public NotificationModel getWishlistOfferNotification(long notificationId,long userId,boolean buyer){
        for(NotificationModel item:getWishlistOfferNotifications(userId,buyer))if(item.getId()==notificationId)return item;
        return null;
    }

    public boolean markRead(long id,long userId){
        ContentValues v=new ContentValues();v.put("is_read",1);
        return helper.getWritableDatabase().update("notifications",v,"_id=? AND user_id=?",new String[]{String.valueOf(id),String.valueOf(userId)})==1;
    }
}
