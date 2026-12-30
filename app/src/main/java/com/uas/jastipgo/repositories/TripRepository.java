
package com.uas.jastipgo.repositories;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.uas.jastipgo.database.DatabaseContract;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.models.ProductModel;
import com.uas.jastipgo.utils.CurrencyUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class TripRepository {

    private final DatabaseHelper databaseHelper;

    public TripRepository(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    // bikin trip
    public long createTrip(TripModel trip) {
        if (trip == null || !CurrencyUtils.isSupportedCurrency(trip.getCurrencyCode())
                || trip.getServiceFeeBps() < 0 || trip.getServiceFeeBps() > 10000) return -1;

        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(DatabaseContract.TripEntry.COLUMN_JASTIPER_ID,
                trip.getJastiperId());

        values.put(DatabaseContract.TripEntry.COLUMN_DESTINATION,
                trip.getDestination());

        values.put(DatabaseContract.TripEntry.COLUMN_COUNTRY,
                trip.getCountry());

        values.put(DatabaseContract.TripEntry.COLUMN_DESCRIPTION,
                trip.getDescription());

        values.put(DatabaseContract.TripEntry.COLUMN_IMAGE_PATH, trip.getImagePath());
        values.put(DatabaseContract.TripEntry.COLUMN_CURRENCY_CODE,
                trip.getCurrencyCode() == null ? "IDR" : trip.getCurrencyCode());
        values.put(DatabaseContract.TripEntry.COLUMN_SERVICE_FEE_BPS, trip.getServiceFeeBps());

        values.put(DatabaseContract.TripEntry.COLUMN_DEPARTURE_DATE,
                trip.getDepartureDate());

        values.put(DatabaseContract.TripEntry.COLUMN_RETURN_DATE,
                trip.getReturnDate());

        values.put(DatabaseContract.TripEntry.COLUMN_JASTIP_DEADLINE,
                trip.getJastipDeadline());

        values.put(DatabaseContract.TripEntry.COLUMN_QUOTA_TOTAL,
                trip.getQuotaTotal());

        values.put(DatabaseContract.TripEntry.COLUMN_QUOTA_FILLED,
                0);

        values.put(DatabaseContract.TripEntry.COLUMN_STATUS,
                "OPEN");

        String timestamp = getCurrentTimestamp();

        values.put(DatabaseContract.TripEntry.COLUMN_CREATED_AT, timestamp);
        values.put(DatabaseContract.TripEntry.COLUMN_UPDATED_AT, timestamp);

        return db.insert(
                DatabaseContract.TripEntry.TABLE_NAME,
                null,
                values
        );
    }

    // ini create trip tapi langsung sama product
    public long createTripWithProducts(TripModel trip, List<ProductModel> products) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        long tripId = -1;
        db.beginTransaction();
        try {
            tripId = createTrip(trip);
            if (tripId == -1) return -1;
            ProductRepository productRepository = new ProductRepository(databaseHelper);
            if (products != null) {
                for (ProductModel product : products) {
                    ProductModel linkedProduct = new ProductModel(0, tripId, product.getProductName(),
                            product.getDescription(), product.getPrice(), product.getStock(),
                            product.getImagePath(), "ACTIVE");
                    if (productRepository.insertProduct(db, linkedProduct) == -1) return -1;
                }
            }
            db.setTransactionSuccessful();
            return tripId;
        } catch (RuntimeException exception) {
            return -1;
        } finally {
            db.endTransaction();
        }
    }

    // ambil trip untuk jastiper sendiri, ini untuk sisi jastiper
    public List<TripModel> getTripsByJastiper(long jastiperId) {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        List<TripModel> trips = new ArrayList<>();

        String selection =
                DatabaseContract.TripEntry.COLUMN_JASTIPER_ID + " = ?";

        String[] selectionArgs = {
                String.valueOf(jastiperId)
        };

        try (Cursor cursor = db.query(
                DatabaseContract.TripEntry.TABLE_NAME,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseContract.TripEntry.COLUMN_CREATED_AT + " DESC"
        )) {

            while (cursor.moveToNext()) {
                trips.add(mapCursorToTrip(cursor));
            }
        }

        return trips;
    }

    // ambil trip yg open (dari jastiper semua), ini untuk sisi buyer
    public List<TripModel> getOpenTrips() {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        List<TripModel> trips = new ArrayList<>();

        String selection =
                DatabaseContract.TripEntry.COLUMN_STATUS + " = ?";

        String[] selectionArgs = {"OPEN"};

        try (Cursor cursor = db.query(
                DatabaseContract.TripEntry.TABLE_NAME,
                null,
                selection,
                selectionArgs,
                null,
                null,
                DatabaseContract.TripEntry.COLUMN_CREATED_AT + " DESC"
        )) {

            while (cursor.moveToNext()) {
                trips.add(mapCursorToTrip(cursor));
            }
        }

        return trips;
    }

    public TripModel getTripById(long tripId) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseContract.TripEntry.TABLE_NAME,
                null,
                DatabaseContract.TripEntry._ID + " = ? AND "
                        + DatabaseContract.TripEntry.COLUMN_STATUS + " = ?",
                new String[]{String.valueOf(tripId), "OPEN"},
                null,
                null,
                null
        )) {
            return cursor.moveToFirst() ? mapCursorToTrip(cursor) : null;
        }
    }

    public TripModel getTripByIdForJastiper(long tripId) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseContract.TripEntry.TABLE_NAME, null,
                DatabaseContract.TripEntry._ID + " = ?", new String[]{String.valueOf(tripId)},
                null, null, null)) {
            return cursor.moveToFirst() ? mapCursorToTrip(cursor) : null;
        }
    }

    public int updateTrip(TripModel trip) {
        if (trip == null || !CurrencyUtils.isSupportedCurrency(trip.getCurrencyCode())
                || trip.getServiceFeeBps() < 0 || trip.getServiceFeeBps() > 10000) return 0;
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        boolean hasProducts;
        String currencyCode;
        String country;
        try (Cursor cursor = db.query(DatabaseContract.TripEntry.TABLE_NAME + " t LEFT JOIN "
                        + DatabaseContract.ProductEntry.TABLE_NAME + " p ON p."
                        + DatabaseContract.ProductEntry.COLUMN_TRIP_ID + " = t." + DatabaseContract.TripEntry._ID,
                new String[]{"t." + DatabaseContract.TripEntry.COLUMN_CURRENCY_CODE,
                        "t." + DatabaseContract.TripEntry.COLUMN_COUNTRY,
                        "p." + DatabaseContract.ProductEntry._ID},
                "t." + DatabaseContract.TripEntry._ID + " = ? AND t."
                        + DatabaseContract.TripEntry.COLUMN_JASTIPER_ID + " = ?",
                new String[]{String.valueOf(trip.getId()), String.valueOf(trip.getJastiperId())}, null, null, null)) {
            if (!cursor.moveToFirst()) return 0;
            currencyCode = cursor.getString(0);
            country = cursor.getString(1);
            hasProducts = !cursor.isNull(2);
        }
        if (hasProducts && (!java.util.Objects.equals(currencyCode, trip.getCurrencyCode())
                || !java.util.Objects.equals(country, trip.getCountry()))) return 0;
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.TripEntry.COLUMN_DESTINATION, trip.getDestination());
        values.put(DatabaseContract.TripEntry.COLUMN_COUNTRY, trip.getCountry());
        values.put(DatabaseContract.TripEntry.COLUMN_CURRENCY_CODE, trip.getCurrencyCode());
        values.put(DatabaseContract.TripEntry.COLUMN_SERVICE_FEE_BPS, trip.getServiceFeeBps());
        values.put(DatabaseContract.TripEntry.COLUMN_DESCRIPTION, trip.getDescription());
        values.put(DatabaseContract.TripEntry.COLUMN_IMAGE_PATH, trip.getImagePath());
        values.put(DatabaseContract.TripEntry.COLUMN_DEPARTURE_DATE, trip.getDepartureDate());
        values.put(DatabaseContract.TripEntry.COLUMN_RETURN_DATE, trip.getReturnDate());
        values.put(DatabaseContract.TripEntry.COLUMN_JASTIP_DEADLINE, trip.getJastipDeadline());
        values.put(DatabaseContract.TripEntry.COLUMN_QUOTA_TOTAL, trip.getQuotaTotal());
        values.put(DatabaseContract.TripEntry.COLUMN_UPDATED_AT, getCurrentTimestamp());
        return db.update(DatabaseContract.TripEntry.TABLE_NAME, values,
                DatabaseContract.TripEntry._ID + " = ? AND " + DatabaseContract.TripEntry.COLUMN_JASTIPER_ID + " = ?",
                new String[]{String.valueOf(trip.getId()), String.valueOf(trip.getJastiperId())});
    }

    // MAP CURSOR TO MODEL
    private TripModel mapCursorToTrip(Cursor cursor) {

        return new TripModel(
                cursor.getLong(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry._ID)),

                cursor.getLong(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry.COLUMN_JASTIPER_ID)),

                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry.COLUMN_DESTINATION)),

                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry.COLUMN_COUNTRY)),

                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry.COLUMN_DESCRIPTION)),

                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry.COLUMN_DEPARTURE_DATE)),

                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry.COLUMN_RETURN_DATE)),

                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry.COLUMN_JASTIP_DEADLINE)),

                cursor.getInt(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry.COLUMN_QUOTA_TOTAL)),

                cursor.getInt(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry.COLUMN_QUOTA_FILLED)),

                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry.COLUMN_STATUS)),
                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry.COLUMN_IMAGE_PATH)),
                cursor.getString(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry.COLUMN_CURRENCY_CODE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(
                        DatabaseContract.TripEntry.COLUMN_SERVICE_FEE_BPS))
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
