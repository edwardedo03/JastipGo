package com.uas.jastipgo.repositories;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.uas.jastipgo.database.DatabaseContract;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.AddressModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class AddressRepository {
    private final DatabaseHelper databaseHelper;

    public AddressRepository(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    public long addAddress(AddressModel address) {
        if (!isValid(address) || address.getBuyerId() <= 0) return -1;
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        if (!isBuyer(db, address.getBuyerId())) return -1;
        ContentValues values = values(address);
        values.put(DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID, address.getBuyerId());
        values.put(DatabaseContract.BuyerAddressEntry.COLUMN_CREATED_AT, getCurrentTimestamp());
        values.put(DatabaseContract.BuyerAddressEntry.COLUMN_IS_DEFAULT, address.isDefault() ? 1 : 0);
        if (!address.isDefault()) return db.insert(DatabaseContract.BuyerAddressEntry.TABLE_NAME, null, values);

        db.beginTransaction();
        try {
            long id = db.insert(DatabaseContract.BuyerAddressEntry.TABLE_NAME, null, values);
            if (id == -1) return -1;
            clearOtherDefaults(db, address.getBuyerId(), id);
            db.setTransactionSuccessful();
            return id;
        } catch (RuntimeException exception) {
            return -1;
        } finally {
            db.endTransaction();
        }
    }

    public List<AddressModel> getAddressesByBuyerId(long buyerId) {
        List<AddressModel> addresses = new ArrayList<>();
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        if (buyerId <= 0 || !isBuyer(db, buyerId)) return addresses;
        try (Cursor cursor = db.query(DatabaseContract.BuyerAddressEntry.TABLE_NAME, null,
                DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID + " = ?",
                new String[]{String.valueOf(buyerId)}, null, null,
                DatabaseContract.BuyerAddressEntry.COLUMN_IS_DEFAULT + " DESC, "
                        + DatabaseContract.BuyerAddressEntry.COLUMN_CREATED_AT + " DESC")) {
            while (cursor.moveToNext()) addresses.add(mapAddress(cursor));
        }
        return addresses;
    }

    public AddressModel getAddressById(long addressId, long buyerId) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        if (addressId <= 0 || buyerId <= 0 || !isBuyer(db, buyerId)) return null;
        try (Cursor cursor = db.query(DatabaseContract.BuyerAddressEntry.TABLE_NAME, null,
                DatabaseContract.BuyerAddressEntry.COLUMN_ADDRESS_ID + " = ? AND "
                        + DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID + " = ?",
                new String[]{String.valueOf(addressId), String.valueOf(buyerId)}, null, null, null)) {
            return cursor.moveToFirst() ? mapAddress(cursor) : null;
        }
    }

    public int updateAddress(AddressModel address) {
        if (!isValid(address) || address.getAddressId() <= 0 || address.getBuyerId() <= 0) return 0;
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        if (!isBuyer(db, address.getBuyerId())) return 0;
        ContentValues values = values(address);
        String where = DatabaseContract.BuyerAddressEntry.COLUMN_ADDRESS_ID + " = ? AND "
                + DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID + " = ?";
        String[] args = {String.valueOf(address.getAddressId()), String.valueOf(address.getBuyerId())};
        if (!address.isDefault()) return db.update(DatabaseContract.BuyerAddressEntry.TABLE_NAME, values, where, args);

        db.beginTransaction();
        try {
            if (!ownsAddress(db, address.getAddressId(), address.getBuyerId())) return 0;
            clearOtherDefaults(db, address.getBuyerId(), address.getAddressId());
            values.put(DatabaseContract.BuyerAddressEntry.COLUMN_IS_DEFAULT, 1);
            int updated = db.update(DatabaseContract.BuyerAddressEntry.TABLE_NAME, values, where, args);
            if (updated != 1) return 0;
            db.setTransactionSuccessful();
            return updated;
        } catch (RuntimeException exception) {
            return 0;
        } finally {
            db.endTransaction();
        }
    }

    public boolean deleteAddress(long addressId, long buyerId) {
        if (addressId <= 0 || buyerId <= 0) return false;
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        return isBuyer(db, buyerId) && db.delete(DatabaseContract.BuyerAddressEntry.TABLE_NAME,
                DatabaseContract.BuyerAddressEntry.COLUMN_ADDRESS_ID + " = ? AND "
                        + DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID + " = ?",
                new String[]{String.valueOf(addressId), String.valueOf(buyerId)}) == 1;
    }

    public boolean setDefaultAddress(long addressId, long buyerId) {
        if (addressId <= 0 || buyerId <= 0) return false;
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            if (!isBuyer(db, buyerId) || !ownsAddress(db, addressId, buyerId)) return false;
            clearOtherDefaults(db, buyerId, addressId);
            ContentValues values = new ContentValues();
            values.put(DatabaseContract.BuyerAddressEntry.COLUMN_IS_DEFAULT, 1);
            int updated = db.update(DatabaseContract.BuyerAddressEntry.TABLE_NAME, values,
                    DatabaseContract.BuyerAddressEntry.COLUMN_ADDRESS_ID + " = ? AND "
                            + DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID + " = ?",
                    new String[]{String.valueOf(addressId), String.valueOf(buyerId)});
            if (updated != 1) return false;
            db.setTransactionSuccessful();
            return true;
        } catch (RuntimeException exception) {
            return false;
        } finally {
            db.endTransaction();
        }
    }

    private ContentValues values(AddressModel address) {
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.BuyerAddressEntry.COLUMN_LABEL, address.getLabel().trim());
        values.put(DatabaseContract.BuyerAddressEntry.COLUMN_RECIPIENT_NAME, address.getRecipientName().trim());
        values.put(DatabaseContract.BuyerAddressEntry.COLUMN_ADDRESS, address.getAddress().trim());
        values.put(DatabaseContract.BuyerAddressEntry.COLUMN_IS_DEFAULT, address.isDefault() ? 1 : 0);
        return values;
    }

    private boolean isValid(AddressModel address) {
        return address != null && address.getLabel() != null && !address.getLabel().trim().isEmpty()
                && address.getRecipientName() != null && !address.getRecipientName().trim().isEmpty()
                && address.getAddress() != null && !address.getAddress().trim().isEmpty();
    }

    private boolean isBuyer(SQLiteDatabase db, long buyerId) {
        try (Cursor cursor = db.query(DatabaseContract.UserEntry.TABLE_NAME,
                new String[]{DatabaseContract.UserEntry._ID},
                DatabaseContract.UserEntry._ID + " = ? AND " + DatabaseContract.UserEntry.COLUMN_ROLE + " = ?",
                new String[]{String.valueOf(buyerId), "BUYER"}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    private boolean ownsAddress(SQLiteDatabase db, long addressId, long buyerId) {
        try (Cursor cursor = db.query(DatabaseContract.BuyerAddressEntry.TABLE_NAME,
                new String[]{DatabaseContract.BuyerAddressEntry.COLUMN_ADDRESS_ID},
                DatabaseContract.BuyerAddressEntry.COLUMN_ADDRESS_ID + " = ? AND "
                        + DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID + " = ?",
                new String[]{String.valueOf(addressId), String.valueOf(buyerId)}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    private void clearOtherDefaults(SQLiteDatabase db, long buyerId, long keepAddressId) {
        ContentValues values = new ContentValues();
        values.put(DatabaseContract.BuyerAddressEntry.COLUMN_IS_DEFAULT, 0);
        db.update(DatabaseContract.BuyerAddressEntry.TABLE_NAME, values,
                DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID + " = ? AND "
                        + DatabaseContract.BuyerAddressEntry.COLUMN_ADDRESS_ID + " != ?",
                new String[]{String.valueOf(buyerId), String.valueOf(keepAddressId)});
    }

    private AddressModel mapAddress(Cursor cursor) {
        return new AddressModel(
                cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.BuyerAddressEntry.COLUMN_ADDRESS_ID)),
                cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.BuyerAddressEntry.COLUMN_LABEL)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.BuyerAddressEntry.COLUMN_RECIPIENT_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.BuyerAddressEntry.COLUMN_ADDRESS)),
                cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.BuyerAddressEntry.COLUMN_IS_DEFAULT)) == 1,
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.BuyerAddressEntry.COLUMN_CREATED_AT)));
    }

    private String getCurrentTimestamp() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        return formatter.format(new Date());
    }
}
