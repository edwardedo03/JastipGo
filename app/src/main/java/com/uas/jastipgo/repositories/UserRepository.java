package com.uas.jastipgo.repositories;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.uas.jastipgo.database.DatabaseContract;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.UserModel;

public class UserRepository {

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

    // Mengubah Cursor menjadi UserModel
    private UserModel mapCursorToUser(Cursor cursor) {
        return new UserModel(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry._ID)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_FULL_NAME)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_USERNAME)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_EMAIL)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_PHONE)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_ADDRESS)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_ROLE)), cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.UserEntry.COLUMN_CREATED_AT)));
    }
}
