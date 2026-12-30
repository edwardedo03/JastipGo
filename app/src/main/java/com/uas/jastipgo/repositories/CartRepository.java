package com.uas.jastipgo.repositories;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.uas.jastipgo.database.DatabaseContract;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.CartItemModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class CartRepository {
    public enum AddResult { ADDED, INVALID_QUANTITY, PRODUCT_UNAVAILABLE, INSUFFICIENT_STOCK, FAILED }

    private final DatabaseHelper databaseHelper;

    public CartRepository(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    public AddResult addToCart(long buyerId, long productId, int quantity) {
        if (buyerId <= 0 || productId <= 0) return AddResult.PRODUCT_UNAVAILABLE;
        if (quantity <= 0) return AddResult.INVALID_QUANTITY;
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            ProductAvailability product = getProductAvailability(db, productId);
            if (product == null || !"ACTIVE".equals(product.status) || !"OPEN".equals(product.tripStatus)) {
                return AddResult.PRODUCT_UNAVAILABLE;
            }
            long cartId = getOrCreateCartId(db, buyerId);
            if (cartId < 0) return AddResult.FAILED;
            int currentQuantity = 0;
            long cartItemId = -1;
            try (Cursor cursor = db.query(DatabaseContract.CartItemEntry.TABLE_NAME, new String[]{
                            DatabaseContract.CartItemEntry._ID, DatabaseContract.CartItemEntry.COLUMN_QUANTITY},
                    DatabaseContract.CartItemEntry.COLUMN_CART_ID + " = ? AND "
                            + DatabaseContract.CartItemEntry.COLUMN_PRODUCT_ID + " = ?",
                    new String[]{String.valueOf(cartId), String.valueOf(productId)}, null, null, null)) {
                if (cursor.moveToFirst()) {
                    cartItemId = cursor.getLong(0);
                    currentQuantity = cursor.getInt(1);
                }
            }
            long newQuantity = (long) currentQuantity + quantity;
            if (newQuantity > product.stock) return AddResult.INSUFFICIENT_STOCK;
            int changed;
            if (cartItemId >= 0) {
                ContentValues values = new ContentValues();
                values.put(DatabaseContract.CartItemEntry.COLUMN_QUANTITY, (int) newQuantity);
                changed = db.update(DatabaseContract.CartItemEntry.TABLE_NAME, values,
                        DatabaseContract.CartItemEntry._ID + " = ? AND "
                                + DatabaseContract.CartItemEntry.COLUMN_CART_ID + " = ?",
                        new String[]{String.valueOf(cartItemId), String.valueOf(cartId)});
            } else {
                ContentValues values = new ContentValues();
                values.put(DatabaseContract.CartItemEntry.COLUMN_CART_ID, cartId);
                values.put(DatabaseContract.CartItemEntry.COLUMN_PRODUCT_ID, productId);
                values.put(DatabaseContract.CartItemEntry.COLUMN_QUANTITY, quantity);
                values.put(DatabaseContract.CartItemEntry.COLUMN_CREATED_AT, getCurrentTimestamp());
                changed = db.insert(DatabaseContract.CartItemEntry.TABLE_NAME, null, values) > 0 ? 1 : 0;
            }
            if (changed <= 0) return AddResult.FAILED;
            db.setTransactionSuccessful();
            return AddResult.ADDED;
        } catch (RuntimeException exception) {
            return AddResult.FAILED;
        } finally {
            db.endTransaction();
        }
    }

    public List<CartItemModel> getCartItems(long buyerId) {
        List<CartItemModel> items = new ArrayList<>();
        if (buyerId <= 0) return items;
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        String item = DatabaseContract.CartItemEntry.TABLE_NAME + " ci";
        String cart = DatabaseContract.CartEntry.TABLE_NAME + " c";
        String product = DatabaseContract.ProductEntry.TABLE_NAME + " p";
        String trip = DatabaseContract.TripEntry.TABLE_NAME + " t";
        String user = DatabaseContract.UserEntry.TABLE_NAME + " u";
        String tables = item + " JOIN " + cart + " ON ci." + DatabaseContract.CartItemEntry.COLUMN_CART_ID
                + " = c." + DatabaseContract.CartEntry._ID
                + " JOIN " + product + " ON ci." + DatabaseContract.CartItemEntry.COLUMN_PRODUCT_ID
                + " = p." + DatabaseContract.ProductEntry._ID
                + " JOIN " + trip + " ON p." + DatabaseContract.ProductEntry.COLUMN_TRIP_ID
                + " = t." + DatabaseContract.TripEntry._ID
                + " JOIN " + user + " ON t." + DatabaseContract.TripEntry.COLUMN_JASTIPER_ID
                + " = u." + DatabaseContract.UserEntry._ID;
        String[] columns = {
                "ci." + DatabaseContract.CartItemEntry._ID + " AS cart_item_id",
                "ci." + DatabaseContract.CartItemEntry.COLUMN_CART_ID + " AS cart_id",
                "p." + DatabaseContract.ProductEntry._ID + " AS product_id",
                "p." + DatabaseContract.ProductEntry.COLUMN_PRODUCT_NAME + " AS product_name",
                "p." + DatabaseContract.ProductEntry.COLUMN_DESCRIPTION + " AS product_description",
                "p." + DatabaseContract.ProductEntry.COLUMN_PRICE + " AS product_price",
                "p." + DatabaseContract.ProductEntry.COLUMN_IMAGE_PATH + " AS product_image_path",
                "ci." + DatabaseContract.CartItemEntry.COLUMN_QUANTITY + " AS quantity",
                "p." + DatabaseContract.ProductEntry.COLUMN_STOCK + " AS product_stock",
                "t." + DatabaseContract.TripEntry._ID + " AS trip_id",
                "t." + DatabaseContract.TripEntry.COLUMN_DESTINATION + " AS trip_destination",
                "t." + DatabaseContract.TripEntry.COLUMN_COUNTRY + " AS trip_country",
                "t." + DatabaseContract.TripEntry.COLUMN_JASTIP_DEADLINE + " AS trip_deadline",
                "u." + DatabaseContract.UserEntry._ID + " AS jastiper_id",
                "u." + DatabaseContract.UserEntry.COLUMN_FULL_NAME + " AS jastiper_name",
                "t." + DatabaseContract.TripEntry.COLUMN_CURRENCY_CODE + " AS currency_code",
                "t." + DatabaseContract.TripEntry.COLUMN_SERVICE_FEE_BPS + " AS service_fee_bps"
        };
        try (Cursor cursor = db.query(tables, columns,
                "c." + DatabaseContract.CartEntry.COLUMN_BUYER_ID + " = ?",
                new String[]{String.valueOf(buyerId)}, null, null,
                "t." + DatabaseContract.TripEntry._ID + ", p." + DatabaseContract.ProductEntry.COLUMN_PRODUCT_NAME)) {
            while (cursor.moveToNext()) {
                items.add(new CartItemModel(cursor.getLong(0), cursor.getLong(1), cursor.getLong(2),
                        cursor.getString(3), cursor.getString(4), cursor.getInt(5), cursor.getString(6),
                        cursor.getInt(7), cursor.getInt(8), cursor.getLong(9), cursor.getString(10),
                        cursor.getString(11), cursor.getString(12), cursor.getLong(13), cursor.getString(14),
                        cursor.getString(15), cursor.getInt(16)));
            }
        }
        return items;
    }

    public boolean updateQuantity(long cartItemId, long buyerId, int quantity) {
        if (cartItemId <= 0 || buyerId <= 0 || quantity <= 0) return false;
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            String tables = DatabaseContract.CartItemEntry.TABLE_NAME + " ci JOIN "
                    + DatabaseContract.CartEntry.TABLE_NAME + " c ON ci." + DatabaseContract.CartItemEntry.COLUMN_CART_ID
                    + " = c." + DatabaseContract.CartEntry._ID + " JOIN "
                    + DatabaseContract.ProductEntry.TABLE_NAME + " p ON ci." + DatabaseContract.CartItemEntry.COLUMN_PRODUCT_ID
                    + " = p." + DatabaseContract.ProductEntry._ID + " JOIN "
                    + DatabaseContract.TripEntry.TABLE_NAME + " t ON p." + DatabaseContract.ProductEntry.COLUMN_TRIP_ID
                    + " = t." + DatabaseContract.TripEntry._ID;
            String selection = "ci." + DatabaseContract.CartItemEntry._ID + " = ? AND c."
                    + DatabaseContract.CartEntry.COLUMN_BUYER_ID + " = ?";
            int currentQuantity;
            int stock;
            String productStatus;
            String tripStatus;
            try (Cursor cursor = db.query(tables, new String[]{
                    "ci." + DatabaseContract.CartItemEntry.COLUMN_QUANTITY,
                    "p." + DatabaseContract.ProductEntry.COLUMN_STOCK,
                    "p." + DatabaseContract.ProductEntry.COLUMN_STATUS,
                    "t." + DatabaseContract.TripEntry.COLUMN_STATUS}, selection,
                    new String[]{String.valueOf(cartItemId), String.valueOf(buyerId)}, null, null, null)) {
                if (!cursor.moveToFirst()) return false;
                currentQuantity = cursor.getInt(0);
                stock = cursor.getInt(1);
                productStatus = cursor.getString(2);
                tripStatus = cursor.getString(3);
            }
            if (quantity > stock || (quantity > currentQuantity
                    && (!"ACTIVE".equals(productStatus) || !"OPEN".equals(tripStatus)))) return false;
            ContentValues values = new ContentValues();
            values.put(DatabaseContract.CartItemEntry.COLUMN_QUANTITY, quantity);
            int updated = db.update(DatabaseContract.CartItemEntry.TABLE_NAME, values,
                    DatabaseContract.CartItemEntry._ID + " = ? AND "
                            + DatabaseContract.CartItemEntry.COLUMN_CART_ID + " IN (SELECT "
                            + DatabaseContract.CartEntry._ID + " FROM " + DatabaseContract.CartEntry.TABLE_NAME
                            + " WHERE " + DatabaseContract.CartEntry.COLUMN_BUYER_ID + " = ?)",
                    new String[]{String.valueOf(cartItemId), String.valueOf(buyerId)});
            if (updated != 1) return false;
            db.setTransactionSuccessful();
            return true;
        } catch (RuntimeException exception) {
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public boolean removeCartItem(long cartItemId, long buyerId) {
        if (cartItemId <= 0 || buyerId <= 0) return false;
        String where = DatabaseContract.CartItemEntry._ID + " = ? AND "
                + DatabaseContract.CartItemEntry.COLUMN_CART_ID + " IN (SELECT "
                + DatabaseContract.CartEntry._ID + " FROM " + DatabaseContract.CartEntry.TABLE_NAME
                + " WHERE " + DatabaseContract.CartEntry.COLUMN_BUYER_ID + " = ?)";
        return databaseHelper.getWritableDatabase().delete(DatabaseContract.CartItemEntry.TABLE_NAME, where,
                new String[]{String.valueOf(cartItemId), String.valueOf(buyerId)}) == 1;
    }

    public boolean clearCart(long buyerId) {
        if (buyerId <= 0) return false;
        String where = DatabaseContract.CartItemEntry.COLUMN_CART_ID + " IN (SELECT "
                + DatabaseContract.CartEntry._ID + " FROM " + DatabaseContract.CartEntry.TABLE_NAME
                + " WHERE " + DatabaseContract.CartEntry.COLUMN_BUYER_ID + " = ?)";
        return databaseHelper.getWritableDatabase().delete(DatabaseContract.CartItemEntry.TABLE_NAME, where,
                new String[]{String.valueOf(buyerId)}) >= 0;
    }

    public long getCartItemCount(long buyerId) {
        if (buyerId <= 0) return 0;
        String sql = "SELECT COALESCE(SUM(ci." + DatabaseContract.CartItemEntry.COLUMN_QUANTITY + "), 0) FROM "
                + DatabaseContract.CartItemEntry.TABLE_NAME + " ci JOIN " + DatabaseContract.CartEntry.TABLE_NAME
                + " c ON ci." + DatabaseContract.CartItemEntry.COLUMN_CART_ID + " = c." + DatabaseContract.CartEntry._ID
                + " WHERE c." + DatabaseContract.CartEntry.COLUMN_BUYER_ID + " = ?";
        try (Cursor cursor = databaseHelper.getReadableDatabase().rawQuery(sql,
                new String[]{String.valueOf(buyerId)})) {
            return cursor.moveToFirst() ? cursor.getLong(0) : 0;
        }
    }

    private long getOrCreateCartId(SQLiteDatabase db, long buyerId) {
        try (Cursor cursor = db.query(DatabaseContract.CartEntry.TABLE_NAME,
                new String[]{DatabaseContract.CartEntry._ID},
                DatabaseContract.CartEntry.COLUMN_BUYER_ID + " = ?", new String[]{String.valueOf(buyerId)},
                null, null, null)) {
            if (cursor.moveToFirst()) return cursor.getLong(0);
        }
        ContentValues values = new ContentValues();
        String timestamp = getCurrentTimestamp();
        values.put(DatabaseContract.CartEntry.COLUMN_BUYER_ID, buyerId);
        values.put(DatabaseContract.CartEntry.COLUMN_CREATED_AT, timestamp);
        values.put(DatabaseContract.CartEntry.COLUMN_UPDATED_AT, timestamp);
        return db.insert(DatabaseContract.CartEntry.TABLE_NAME, null, values);
    }

    private ProductAvailability getProductAvailability(SQLiteDatabase db, long productId) {
        String tables = DatabaseContract.ProductEntry.TABLE_NAME + " p JOIN "
                + DatabaseContract.TripEntry.TABLE_NAME + " t ON p."
                + DatabaseContract.ProductEntry.COLUMN_TRIP_ID + " = t." + DatabaseContract.TripEntry._ID;
        try (Cursor cursor = db.query(tables, new String[]{
                        "p." + DatabaseContract.ProductEntry.COLUMN_STOCK,
                        "p." + DatabaseContract.ProductEntry.COLUMN_STATUS,
                        "t." + DatabaseContract.TripEntry.COLUMN_STATUS},
                "p." + DatabaseContract.ProductEntry._ID + " = ?",
                new String[]{String.valueOf(productId)}, null, null, null)) {
            return cursor.moveToFirst()
                    ? new ProductAvailability(cursor.getInt(0), cursor.getString(1), cursor.getString(2)) : null;
        }
    }

    private String getCurrentTimestamp() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        return formatter.format(new Date());
    }

    private static class ProductAvailability {
        final int stock;
        final String status;
        final String tripStatus;

        ProductAvailability(int stock, String status, String tripStatus) {
            this.stock = stock;
            this.status = status;
            this.tripStatus = tripStatus;
        }
    }
}
