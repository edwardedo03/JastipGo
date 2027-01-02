package com.uas.jastipgo.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.uas.jastipgo.database.DatabaseContract;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.WishlistOfferModel;
import com.uas.jastipgo.utils.CurrencyUtils;

import java.text.SimpleDateFormat;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class WishlistOfferRepository {
    private final DatabaseHelper helper;

    public WishlistOfferRepository(Context context) { helper = new DatabaseHelper(context.getApplicationContext()); }

    public long createOffer(long wishlistId, long jastiperId, long originalPrice, String currency,
                            String rate, long productPriceIdr, long serviceFee, String imagePath, String message) {
        if (wishlistId <= 0 || jastiperId <= 0 || originalPrice <= 0 || serviceFee < 0 || productPriceIdr < 0
                || currency == null || !CurrencyUtils.isSupportedCurrency(currency) || rate == null || rate.trim().isEmpty())
            throw new IllegalArgumentException("Harga dan kurs penawaran tidak valid.");
        try {
            if (CurrencyUtils.convertToIdr(originalPrice, new BigDecimal(rate)) != productPriceIdr)
                throw new IllegalArgumentException("Hasil konversi harga tidak sesuai dengan kurs.");
        } catch (NumberFormatException e) { throw new IllegalArgumentException("Format kurs tidak valid.", e); }
        long total = Math.addExact(productPriceIdr, serviceFee);
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            long buyerId;
            String product;
            try (Cursor c = db.rawQuery("SELECT buyer_id, product_name, currency_code FROM wishlists WHERE _id=? AND status='ACTIVE'",
                    new String[]{String.valueOf(wishlistId)})) {
                if (!c.moveToFirst()) throw new IllegalStateException("Wishlist tidak tersedia.");
                buyerId = c.getLong(0); product = c.getString(1);
                if (!currency.equalsIgnoreCase(c.getString(2))) throw new IllegalArgumentException("Mata uang tidak sesuai negara Wishlist.");
            }
            ContentValues v = new ContentValues();
            v.put("wishlist_id", wishlistId); v.put("jastiper_id", jastiperId); v.put("product_price_original", originalPrice);
            v.put("currency_code", currency); v.put("exchange_rate", rate); v.put("product_price_idr", productPriceIdr);
            v.put("service_fee", serviceFee); v.put("image_path", imagePath); v.put("offered_price", total);
            v.put("message", message); v.put("status", "PENDING"); v.put("created_at", now()); v.put("updated_at", now());
            long id = db.insertOrThrow("wishlist_offers", null, v);
            notification(db, buyerId, "Penawaran Wishlist baru", "Jastiper mengajukan penawaran untuk " + product,
                    "WISHLIST_OFFER_SUBMITTED", id);
            db.setTransactionSuccessful();
            return id;
        } finally { db.endTransaction(); }
    }

    public ArrayList<WishlistOfferModel> getOffersByWishlist(long wishlistId, long buyerId) {
        return query("o.wishlist_id=? AND w.buyer_id=?", new String[]{String.valueOf(wishlistId), String.valueOf(buyerId)});
    }

    public ArrayList<WishlistOfferModel> getOffersByJastiper(long jastiperId) {
        return query("o.jastiper_id=?", new String[]{String.valueOf(jastiperId)});
    }

    public WishlistOfferModel getOfferById(long offerId, long userId, boolean buyer) {
        ArrayList<WishlistOfferModel> rows = query("o._id=? AND " + (buyer ? "w.buyer_id" : "o.jastiper_id") + "=?",
                new String[]{String.valueOf(offerId), String.valueOf(userId)});
        return rows.isEmpty() ? null : rows.get(0);
    }

    public boolean hasJastiperSubmittedOffer(long wishlistId, long jastiperId) {
        try (Cursor c = helper.getReadableDatabase().rawQuery("SELECT 1 FROM wishlist_offers WHERE wishlist_id=? AND jastiper_id=?",
                new String[]{String.valueOf(wishlistId), String.valueOf(jastiperId)})) { return c.moveToFirst(); }
    }

    public boolean acceptOffer(long offerId, long buyerId) { return updateOffer(offerId, buyerId, true); }
    public boolean rejectOffer(long offerId, long buyerId) { return updateOffer(offerId, buyerId, false); }

    private boolean updateOffer(long offerId, long buyerId, boolean accept) {
        SQLiteDatabase db = helper.getWritableDatabase(); db.beginTransaction();
        try {
            long wishlistId; long jastiperId; String product; String status;
            try (Cursor c = db.rawQuery("SELECT o.wishlist_id,o.jastiper_id,w.product_name,o.status,w.status FROM wishlist_offers o " +
                    "JOIN wishlists w ON w._id=o.wishlist_id WHERE o._id=? AND w.buyer_id=?",
                    new String[]{String.valueOf(offerId), String.valueOf(buyerId)})) {
                if (!c.moveToFirst()) return false;
                wishlistId=c.getLong(0); jastiperId=c.getLong(1); product=c.getString(2); status=c.getString(3);
                if (!"PENDING".equals(status) || (accept && !"ACTIVE".equals(c.getString(4)))) return false;
            }
            ContentValues values = new ContentValues(); values.put("status", accept ? "ACCEPTED" : "REJECTED"); values.put("updated_at", now());
            if (db.update("wishlist_offers", values, "_id=? AND status='PENDING'", new String[]{String.valueOf(offerId)}) != 1) return false;
            if (accept) {
                ArrayList<long[]> pendingRows = new ArrayList<>();
                try (Cursor pending = db.rawQuery("SELECT _id,jastiper_id FROM wishlist_offers WHERE wishlist_id=? AND _id<>? AND status='PENDING'",
                        new String[]{String.valueOf(wishlistId), String.valueOf(offerId)})) {
                    while (pending.moveToNext()) pendingRows.add(new long[]{pending.getLong(0), pending.getLong(1)});
                }
                for (long[] row : pendingRows) notification(db, row[1], "Penawaran ditutup",
                        "Buyer menerima penawaran lain untuk " + product + ".", "WISHLIST_OFFER_REJECTED", row[0]);
                ContentValues rejected = new ContentValues(); rejected.put("status", "REJECTED"); rejected.put("updated_at", now());
                db.update("wishlist_offers", rejected, "wishlist_id=? AND _id<>? AND status='PENDING'",
                        new String[]{String.valueOf(wishlistId), String.valueOf(offerId)});
                ContentValues completed = new ContentValues(); completed.put("status", "COMPLETED");
                if(db.update("wishlists", completed, "_id=? AND buyer_id=? AND status='ACTIVE'",
                        new String[]{String.valueOf(wishlistId), String.valueOf(buyerId)})!=1)
                    throw new IllegalStateException("Wishlist sudah diselesaikan oleh penawaran lain.");
            }
            notification(db, jastiperId, accept ? "Penawaran diterima" : "Penawaran ditolak",
                    "Penawaran untuk " + product + (accept ? " diterima Buyer." : " ditolak Buyer."),
                    accept ? "WISHLIST_OFFER_ACCEPTED" : "WISHLIST_OFFER_REJECTED", offerId);
            db.setTransactionSuccessful(); return true;
        } finally { db.endTransaction(); }
    }

    private ArrayList<WishlistOfferModel> query(String where, String[] args) {
        ArrayList<WishlistOfferModel> rows = new ArrayList<>();
        String sql = "SELECT o._id,o.wishlist_id,o.jastiper_id,u.full_name,o.product_price_original,o.currency_code,o.exchange_rate," +
                "o.product_price_idr,o.service_fee,o.offered_price,o.image_path,o.message,o.status,o.created_at " +
                "FROM wishlist_offers o JOIN wishlists w ON w._id=o.wishlist_id JOIN users u ON u._id=o.jastiper_id WHERE " + where + " ORDER BY o.created_at DESC";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql,args)) {
            while(c.moveToNext()) rows.add(new WishlistOfferModel(c.getLong(0),c.getLong(1),c.getLong(2),c.getString(3),c.getLong(4),c.getString(5),c.getString(6),c.getLong(7),c.getLong(8),c.getLong(9),c.getString(10),c.getString(11),c.getString(12),c.getString(13)));
        }
        return rows;
    }

    private void notification(SQLiteDatabase db, long userId, String title, String message, String type, long offerId) {
        ContentValues n = new ContentValues(); n.put("user_id",userId); n.put("title",title); n.put("message",message);
        n.put("type",type); n.put("reference_id",offerId); n.put("is_read",0); n.put("created_at",now());
        db.insertOrThrow("notifications",null,n);
    }

    private String now() { SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US); f.setTimeZone(TimeZone.getTimeZone("UTC")); return f.format(new Date()); }
}
