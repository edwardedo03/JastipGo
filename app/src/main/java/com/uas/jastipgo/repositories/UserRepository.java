package com.uas.jastipgo.repositories;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.ContentValues;
import android.util.Patterns;

import com.uas.jastipgo.database.DatabaseContract;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.UserModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class UserRepository {

    public enum ProfileUpdateResult { UPDATED, INVALID, NOT_FOUND, USERNAME_TAKEN, EMAIL_TAKEN, FAILED }

    private final DatabaseHelper databaseHelper;

    public UserRepository(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    // Mengambil user berdasarkan ID
    public UserModel getUserById(long userId) {
        if (userId <= 0) return null;

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        String selection = DatabaseContract.UserEntry._ID + " = ?";

        String[] selectionArgs = {String.valueOf(userId)};

        try (Cursor cursor = db.query(DatabaseContract.UserEntry.TABLE_NAME, new String[]{DatabaseContract.UserEntry._ID, DatabaseContract.UserEntry.COLUMN_FULL_NAME, DatabaseContract.UserEntry.COLUMN_USERNAME, DatabaseContract.UserEntry.COLUMN_EMAIL, DatabaseContract.UserEntry.COLUMN_PHONE, DatabaseContract.UserEntry.COLUMN_ADDRESS, DatabaseContract.UserEntry.COLUMN_ROLE, DatabaseContract.UserEntry.COLUMN_CREATED_AT}, selection, selectionArgs, null, null, null)) {
            if (cursor.moveToFirst()) {
                return mapCursorToUser(cursor);
            }
        }

        return null;
    }

    // Mengambil data user berdasarkan username
    public UserModel getUserByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        try (Cursor cursor = db.query(DatabaseContract.UserEntry.TABLE_NAME, null, DatabaseContract.UserEntry.COLUMN_USERNAME + " = ?", new String[]{username.trim()}, null, null, null)) {
            if (cursor.moveToFirst()) {
                return mapCursorToUser(cursor);
            }
        }

        return null;
    }

    public ProfileUpdateResult updateProfile(long userId, String fullName, String username,
                                             String email, String phone, String address) {
        fullName = fullName == null ? "" : fullName.trim();
        username = username == null ? "" : username.trim();
        email = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        phone = phone == null ? "" : phone.trim();
        address = address == null ? "" : address.trim();
        if (userId <= 0 || fullName.isEmpty() || !username.matches("^[a-zA-Z0-9_]{3,20}$")
                || !Patterns.EMAIL_ADDRESS.matcher(email).matches() || !isValidPhone(phone)) {
            return ProfileUpdateResult.INVALID;
        }

        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            if (!userExists(db, userId)) return ProfileUpdateResult.NOT_FOUND;
            if (existsForAnotherUser(db, DatabaseContract.UserEntry.COLUMN_USERNAME, username, userId)) {
                return ProfileUpdateResult.USERNAME_TAKEN;
            }
            if (existsForAnotherUser(db, DatabaseContract.UserEntry.COLUMN_EMAIL, email, userId)) {
                return ProfileUpdateResult.EMAIL_TAKEN;
            }
            ContentValues values = new ContentValues();
            values.put(DatabaseContract.UserEntry.COLUMN_FULL_NAME, fullName);
            values.put(DatabaseContract.UserEntry.COLUMN_USERNAME, username);
            values.put(DatabaseContract.UserEntry.COLUMN_EMAIL, email);
            values.put(DatabaseContract.UserEntry.COLUMN_PHONE, phone);
            values.put(DatabaseContract.UserEntry.COLUMN_ADDRESS, address);
            values.put(DatabaseContract.UserEntry.COLUMN_UPDATED_AT, getCurrentTimestamp());
            int updated = db.update(DatabaseContract.UserEntry.TABLE_NAME, values,
                    DatabaseContract.UserEntry._ID + " = ?", new String[]{String.valueOf(userId)});
            if (updated != 1) return ProfileUpdateResult.FAILED;
            db.setTransactionSuccessful();
            return ProfileUpdateResult.UPDATED;
        } catch (RuntimeException exception) {
            return ProfileUpdateResult.FAILED;
        } finally {
            db.endTransaction();
        }
    }

    private boolean userExists(SQLiteDatabase db, long userId) {
        try (Cursor cursor = db.query(DatabaseContract.UserEntry.TABLE_NAME,
                new String[]{DatabaseContract.UserEntry._ID}, DatabaseContract.UserEntry._ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    private boolean existsForAnotherUser(SQLiteDatabase db, String column, String value, long userId) {
        try (Cursor cursor = db.query(DatabaseContract.UserEntry.TABLE_NAME,
                new String[]{DatabaseContract.UserEntry._ID}, column + " = ? AND "
                        + DatabaseContract.UserEntry._ID + " != ?",
                new String[]{value, String.valueOf(userId)}, null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    private boolean isValidPhone(String phone) {
        if (!phone.matches("\\+?[0-9()\\- ]{6,19}")) return false;
        int digits = 0;
        for (int i = 0; i < phone.length(); i++) if (Character.isDigit(phone.charAt(i))) digits++;
        return digits >= 7 && digits <= 15;
    }

    private String getCurrentTimestamp() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        return formatter.format(new Date());
    }

    // Mengubah Cursor menjadi UserModel
    private UserModel mapCursorToUser(Cursor cursor) {
        return new UserModel(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry._ID)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_FULL_NAME)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_USERNAME)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_EMAIL)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_PHONE)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_ADDRESS)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_ROLE)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_CREATED_AT)));
    }
}
