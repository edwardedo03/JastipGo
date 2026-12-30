package com.uas.jastipgo.repositories;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.uas.jastipgo.database.DatabaseContract;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.ProductModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class ProductRepository {

    private final DatabaseHelper databaseHelper;

    public ProductRepository(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    // nambahin product
    public long createProduct(ProductModel product) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        return insertProduct(db, product);
    }

    public boolean createProductsForTrip(long tripId, List<ProductModel> products) {
        if (tripId <= 0 || products == null) return false;
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (ProductModel product : products) {
                ProductModel linkedProduct = new ProductModel(0, tripId, product.getProductName(),
                        product.getDescription(), product.getPrice(), product.getStock(),
                        product.getImagePath(), "ACTIVE");
                if (insertProduct(db, linkedProduct) == -1) return false;
            }
            db.setTransactionSuccessful();
            return true;
        } catch (RuntimeException exception) {
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public long insertProduct(SQLiteDatabase db, ProductModel product) {

        ContentValues values = new ContentValues();

        values.put(
                DatabaseContract.ProductEntry.COLUMN_TRIP_ID,
                product.getTripId()
        );

        values.put(
                DatabaseContract.ProductEntry.COLUMN_PRODUCT_NAME,
                product.getProductName()
        );

        values.put(
                DatabaseContract.ProductEntry.COLUMN_DESCRIPTION,
                product.getDescription()
        );

        values.put(
                DatabaseContract.ProductEntry.COLUMN_PRICE,
                product.getPrice()
        );

        values.put(
                DatabaseContract.ProductEntry.COLUMN_STOCK,
                product.getStock()
        );

        values.put(
                DatabaseContract.ProductEntry.COLUMN_IMAGE_PATH,
                product.getImagePath()
        );

        values.put(
                DatabaseContract.ProductEntry.COLUMN_STATUS,
                product.getStatus() == null ? "ACTIVE" : product.getStatus()
        );

        String timestamp = getCurrentTimestamp();

        values.put(
                DatabaseContract.ProductEntry.COLUMN_CREATED_AT,
                timestamp
        );

        values.put(
                DatabaseContract.ProductEntry.COLUMN_UPDATED_AT,
                timestamp
        );

        return db.insert(
                DatabaseContract.ProductEntry.TABLE_NAME,
                null,
                values
        );
    }

    // Mengambil semua produk berdasarkan trip
    public List<ProductModel> getProductsByTrip(long tripId) {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        List<ProductModel> products = new ArrayList<>(); // isi list product dengan tipe data objek ProductModel

        String selection = DatabaseContract.ProductEntry.COLUMN_TRIP_ID + " = ? AND "
                + DatabaseContract.ProductEntry.COLUMN_STATUS + " = ?";

        String[] selectionArgs = {
                String.valueOf(tripId),
                "ACTIVE"
        };

        try (Cursor cursor = db.query(
                DatabaseContract.ProductEntry.TABLE_NAME,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseContract.ProductEntry.COLUMN_CREATED_AT + " DESC"
        )) {

            while (cursor.moveToNext()) {
                products.add(mapCursorToProduct(cursor));
            }
        }

        return products;
    }

    public ProductModel getProductById(long productId) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseContract.ProductEntry.TABLE_NAME, null,
                DatabaseContract.ProductEntry._ID + " = ?", new String[]{String.valueOf(productId)},
                null, null, null)) {
            return cursor.moveToFirst() ? mapCursorToProduct(cursor) : null;
        }
    }

    public List<ProductModel> getProductsByTripForJastiper(long tripId) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        List<ProductModel> products = new ArrayList<>();
        try (Cursor cursor = db.query(DatabaseContract.ProductEntry.TABLE_NAME, null,
                DatabaseContract.ProductEntry.COLUMN_TRIP_ID + " = ?",
                new String[]{String.valueOf(tripId)}, null, null,
                DatabaseContract.ProductEntry.COLUMN_CREATED_AT + " DESC")) {
            while (cursor.moveToNext()) products.add(mapCursorToProduct(cursor));
        }
        return products;
    }

    public int updateProduct(ProductModel product) {
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.ProductEntry.COLUMN_PRODUCT_NAME, product.getProductName());
        values.put(DatabaseContract.ProductEntry.COLUMN_DESCRIPTION, product.getDescription());
        values.put(DatabaseContract.ProductEntry.COLUMN_PRICE, product.getPrice());
        values.put(DatabaseContract.ProductEntry.COLUMN_STOCK, product.getStock());
        values.put(DatabaseContract.ProductEntry.COLUMN_IMAGE_PATH, product.getImagePath());
        values.put(DatabaseContract.ProductEntry.COLUMN_STATUS, product.getStatus());
        values.put(DatabaseContract.ProductEntry.COLUMN_UPDATED_AT, getCurrentTimestamp());
        return databaseHelper.getWritableDatabase().update(DatabaseContract.ProductEntry.TABLE_NAME, values,
                DatabaseContract.ProductEntry._ID + " = ? AND " + DatabaseContract.ProductEntry.COLUMN_TRIP_ID + " = ?",
                new String[]{String.valueOf(product.getId()), String.valueOf(product.getTripId())});
    }

    // Mengubah Cursor menjadi ProductModel (ambil kolom mana aja yg di mau)
    private ProductModel mapCursorToProduct(Cursor cursor) {

        return new ProductModel(
                cursor.getLong(cursor.getColumnIndexOrThrow(
                        DatabaseContract.ProductEntry._ID)),

                cursor.getLong(cursor.getColumnIndexOrThrow(
                        DatabaseContract.ProductEntry.COLUMN_TRIP_ID)),

                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.ProductEntry.COLUMN_PRODUCT_NAME)),

                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.ProductEntry.COLUMN_DESCRIPTION)),

                cursor.getInt(cursor.getColumnIndexOrThrow(
                        DatabaseContract.ProductEntry.COLUMN_PRICE)),

                cursor.getInt(cursor.getColumnIndexOrThrow(
                        DatabaseContract.ProductEntry.COLUMN_STOCK)),

                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.ProductEntry.COLUMN_IMAGE_PATH)),

                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.ProductEntry.COLUMN_STATUS))
        );
    }

    private String getCurrentTimestamp() {

        SimpleDateFormat formatter = new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                Locale.US
        );

        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));

        return formatter.format(new Date());
    }
}
