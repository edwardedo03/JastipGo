package com.uas.jastipgo.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.uas.jastipgo.database.DatabaseContract;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.WishlistModel;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.LocalImageStorage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class WishlistRepository {
    private final DatabaseHelper helper;
    private final Context context;

    public WishlistRepository(Context context) {
        this.context = context.getApplicationContext();
        this.helper = new DatabaseHelper(this.context);
    }

    public WishlistRepository(DatabaseHelper helper, Context context) {
        this.helper = helper;
        this.context = context.getApplicationContext();
    }

    public long createWishlist(long buyerId, String productName, String country,
                               String description, String imagePath) {
        String currencyCode = CurrencyUtils.getCurrencyCode(country);
        String canonicalCountry = CurrencyUtils.getCanonicalCountry(country);
        if (buyerId <= 0 || productName == null || productName.trim().isEmpty()
                || currencyCode == null || canonicalCountry == null) {
            throw new IllegalArgumentException("Lengkapi nama produk dan pilih negara yang didukung.");
        }
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.WishlistEntry.COLUMN_BUYER_ID, buyerId);
        values.put(DatabaseContract.WishlistEntry.COLUMN_PRODUCT_NAME, productName.trim());
        values.put(DatabaseContract.WishlistEntry.COLUMN_COUNTRY, canonicalCountry);
        values.put(DatabaseContract.WishlistEntry.COLUMN_CURRENCY_CODE, currencyCode);
        values.put(DatabaseContract.WishlistEntry.COLUMN_DESCRIPTION, description);
        values.put(DatabaseContract.WishlistEntry.COLUMN_IMAGE_PATH, imagePath);
        values.put(DatabaseContract.WishlistEntry.COLUMN_STATUS, "ACTIVE");
        values.put(DatabaseContract.WishlistEntry.COLUMN_CREATED_AT, now());
        return helper.getWritableDatabase().insertOrThrow(DatabaseContract.WishlistEntry.TABLE_NAME, null, values);
    }

    public ArrayList<WishlistModel> getWishlistsByBuyer(long buyerId) {
        return queryWishlists("w.buyer_id = ?", new String[]{String.valueOf(buyerId)});
    }

    public ArrayList<WishlistModel> getActiveWishlistsForJastiper(long jastiperId) {
        return queryWishlists("w.status = 'ACTIVE' AND NOT EXISTS (SELECT 1 FROM wishlist_offers o "
                + "WHERE o.wishlist_id = w._id AND o.jastiper_id = ?)", new String[]{String.valueOf(jastiperId)});
    }

    public ArrayList<WishlistModel> getSubmittedWishlistsForJastiper(long jastiperId) {
        return queryWishlists("EXISTS (SELECT 1 FROM wishlist_offers o WHERE o.wishlist_id = w._id "
                + "AND o.jastiper_id = ?)", new String[]{String.valueOf(jastiperId)});
    }

    public WishlistModel getWishlistById(long wishlistId) {
        ArrayList<WishlistModel> rows = queryWishlists("w._id = ?", new String[]{String.valueOf(wishlistId)});
        return rows.isEmpty() ? null : rows.get(0);
    }

    public WishlistModel getWishlistById(long wishlistId, long buyerId) {
        ArrayList<WishlistModel> rows = queryWishlists("w._id = ? AND w.buyer_id = ?",
                new String[]{String.valueOf(wishlistId), String.valueOf(buyerId)});
        return rows.isEmpty() ? null : rows.get(0);
    }

    public boolean deleteWishlist(long wishlistId, long buyerId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ArrayList<String> imagePaths = new ArrayList<>();
        boolean deleted = false;
        db.beginTransaction();
        try {
            try (Cursor wishlist = db.query("wishlists", new String[]{"image_path"}, "_id = ? AND buyer_id = ?",
                    new String[]{String.valueOf(wishlistId), String.valueOf(buyerId)}, null, null, null)) {
                if (!wishlist.moveToFirst()) return false;
                addPath(imagePaths, wishlist.getString(0));
            }
            try (Cursor offers = db.query("wishlist_offers", new String[]{"image_path"}, "wishlist_id = ?",
                    new String[]{String.valueOf(wishlistId)}, null, null, null)) {
                while (offers.moveToNext()) addPath(imagePaths, offers.getString(0));
            }
            db.delete("wishlist_offers", "wishlist_id = ?", new String[]{String.valueOf(wishlistId)});
            deleted = db.delete("wishlists", "_id = ? AND buyer_id = ?",
                    new String[]{String.valueOf(wishlistId), String.valueOf(buyerId)}) == 1;
            if (deleted) db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        if (deleted) for (String path : imagePaths) if (!isImageReferenced(db, path)) LocalImageStorage.delete(context, path);
        return deleted;
    }

    private ArrayList<WishlistModel> queryWishlists(String where, String[] args) {
        ArrayList<WishlistModel> result = new ArrayList<>();
        String sql = "SELECT w._id, w.buyer_id, w.product_name, w.country, w.currency_code, w.description, "
                + "w.image_path, w.status, w.created_at, (SELECT COUNT(*) FROM wishlist_offers o "
                + "WHERE o.wishlist_id = w._id), u.full_name FROM wishlists w JOIN users u ON u._id = w.buyer_id "
                + "WHERE " + where + " ORDER BY w.created_at DESC, w._id DESC";
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(sql, args)) {
            while (cursor.moveToNext()) result.add(new WishlistModel(cursor.getLong(0), cursor.getLong(1),
                    cursor.getString(2), cursor.getString(3), cursor.getString(4), cursor.getString(5),
                    cursor.getString(6), cursor.getString(7), cursor.getString(8), cursor.getInt(9), cursor.getString(10)));
        }
        return result;
    }

    private boolean isImageReferenced(SQLiteDatabase db, String path) {
        try (Cursor cursor = db.rawQuery("SELECT EXISTS(SELECT 1 FROM wishlists WHERE image_path = ?) "
                + "+ EXISTS(SELECT 1 FROM wishlist_offers WHERE image_path = ?)", new String[]{path, path})) {
            return cursor.moveToFirst() && cursor.getInt(0) != 0;
        }
    }

    private void addPath(ArrayList<String> paths, String path) {
        if (path != null && !path.isEmpty() && !paths.contains(path)) paths.add(path);
    }

    private String now() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date());
    }
}
