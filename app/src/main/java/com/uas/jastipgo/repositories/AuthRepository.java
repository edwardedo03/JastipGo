
package com.uas.jastipgo.repositories;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import android.util.Patterns;

import com.uas.jastipgo.database.DatabaseContract;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.UserModel;
import com.uas.jastipgo.utils.PasswordHasher;

import java.security.GeneralSecurityException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class AuthRepository {

    // =========================
    // REGISTER RESULT
    // =========================

    public enum RegisterResult {
        SUCCESS,
        EMPTY_FIELD,
        INVALID_EMAIL,
        INVALID_USERNAME,
        SHORT_PASSWORD,
        PASSWORD_MISMATCH,
        INVALID_ROLE,
        EMAIL_ALREADY_EXISTS,
        USERNAME_ALREADY_EXISTS,
        FAILED
    }

    private final DatabaseHelper databaseHelper;

    public AuthRepository(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    // =========================
    // REGISTER
    // =========================

    public RegisterResult register(
            String fullName,
            String username,
            String email,
            String password,
            String confirmPassword,
            String role
    ) {

        // Normalize input
        fullName = fullName == null ? "" : fullName.trim();
        username = username == null ? "" : username.trim();
        email = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        role = role == null ? "" : role.trim().toUpperCase(Locale.ROOT);

        // Validate required fields
        if (fullName.isEmpty()
                || username.isEmpty()
                || email.isEmpty()
                || password == null
                || password.isEmpty()
                || confirmPassword == null
                || confirmPassword.isEmpty()) {

            return RegisterResult.EMPTY_FIELD; // kalo ada yg kosong salah satunya, akan return empty field = true
        }

        // Validate email
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { // patterns.EMAIL_ADDRESS itu regex untuk email
            return RegisterResult.INVALID_EMAIL; // jika format email yg di kasih ga valid, akan return invalid email = true
        }

        // Validate username
        if (!username.matches("^[a-zA-Z0-9_]{3,20}$")) { // username harus 3-20 karakter dan hanya boleh huruf kecil, besar, angka dan anderscore
            return RegisterResult.INVALID_USERNAME;
        }

        // Validate password
        if (password.length() < 8) {
            return RegisterResult.SHORT_PASSWORD; // password ga boleh di bawah 8
        }

        // Confirm password
        if (!password.equals(confirmPassword)) {
            return RegisterResult.PASSWORD_MISMATCH; // password ga sesuai sama confirm password
        }

        // Validate role
        if (!"BUYER".equals(role) && !"JASTIPER".equals(role)) {
            return RegisterResult.INVALID_ROLE;
        }

        SQLiteDatabase db = null;

        try { // kalo valid semua, disini user disimpan

            // Check duplicate email and username
            db = databaseHelper.getReadableDatabase(); // panggil db

            if (exists(
                    db,
                    DatabaseContract.UserEntry.COLUMN_EMAIL,
                    email
            )) {
                return RegisterResult.EMAIL_ALREADY_EXISTS; // cek email udh terdaftar belom
            }

            if (exists(
                    db,
                    DatabaseContract.UserEntry.COLUMN_USERNAME,
                    username
            )) {
                return RegisterResult.USERNAME_ALREADY_EXISTS; // cek username udah ada atau belom
            }

            // Generate password hash
            String passwordHash = // pasword di hash dulu sebelum masuk database
                    PasswordHasher.hashPassword(password);

            // Prepare user data
            ContentValues values = new ContentValues();

            values.put( // ini masukin value ke kolom yg di mau
                    DatabaseContract.UserEntry.COLUMN_FULL_NAME, // nama kolom
                    fullName // value
            );

            values.put(
                    DatabaseContract.UserEntry.COLUMN_USERNAME,
                    username
            );

            values.put(
                    DatabaseContract.UserEntry.COLUMN_EMAIL,
                    email
            );

            values.put(
                    DatabaseContract.UserEntry.COLUMN_PASSWORD_HASH,
                    passwordHash
            );

            values.put(
                    DatabaseContract.UserEntry.COLUMN_ROLE,
                    role
            );

            values.put(
                    DatabaseContract.UserEntry.COLUMN_CREATED_AT,
                    getCurrentTimestamp()
            );

            values.put(
                    DatabaseContract.UserEntry.COLUMN_UPDATED_AT,
                    getCurrentTimestamp()
            );

            // Insert into SQLite
            long insertedId = db.insert(
                    DatabaseContract.UserEntry.TABLE_NAME, // insert ke tabel ini (users)
                    null, // kolom di null karena seluruh kolom di isi
                    values // dengan values ini
            );

            return insertedId != -1 // kalo hasil insert ga kosong (-1) maka success kalo ga, maka failed
                    ? RegisterResult.SUCCESS
                    : RegisterResult.FAILED;

        } catch (GeneralSecurityException exception) {

            exception.printStackTrace();
            return RegisterResult.FAILED;

        }
    }

    // =========================
    // LOGIN
    // =========================

    public UserModel login( // cuma butuh email dan password aja
            String email,
            String password
    ) throws GeneralSecurityException {

        if (email == null || password == null
                || email.trim().isEmpty()
                || password.isEmpty()) {
            return null; // kalo email/password ga diisi akan return null
        }

        email = email.trim().toLowerCase(Locale.ROOT); // normalize email ke lowercase dan hapus spasi

        SQLiteDatabase db = databaseHelper.getReadableDatabase(); // panggil db

        String[] projection = { // kita petain dulu kolom mana aja yang mau kita ambil
                DatabaseContract.UserEntry._ID,
                DatabaseContract.UserEntry.COLUMN_FULL_NAME,
                DatabaseContract.UserEntry.COLUMN_USERNAME,
                DatabaseContract.UserEntry.COLUMN_EMAIL,
                DatabaseContract.UserEntry.COLUMN_PASSWORD_HASH,
                DatabaseContract.UserEntry.COLUMN_PHONE,
                DatabaseContract.UserEntry.COLUMN_ADDRESS,
                DatabaseContract.UserEntry.COLUMN_ROLE
        };

        String selection =
                DatabaseContract.UserEntry.COLUMN_EMAIL + " = ?";

        String[] selectionArgs = {email}; // supaya aman dari sql injection

        try (Cursor cursor = db.query( // db.query = minta data dari sqlite, simpan hasilnya ke variabel cursor
                DatabaseContract.UserEntry.TABLE_NAME, // tabel mana yg mau di ambil (harusnya = users)
                projection, // kolom mana aja yg mau diambil
                selection, // kondisi pencarian (contoh: WHERE email = ...)
                selectionArgs, // ini value yg mau di cek, di taro terpisah agar terhindar dari sql injection
                null, // ga pake groupby
                null, // ga pake having
                null // ga pake orderby
        )) { // dalam blok try akan pake isi cursor

            if (!cursor.moveToFirst()) { // cursor.moveToFirst => artinya pindahin posisi cursor ke baris pertama hasil query (kalo ketemu yg sesuai = true)
                return null; // kalo ga ketemu = return null
            }

            String storedHash = cursor.getString( // ubah jadi string dan simpen dalam variabel storedHash
                    cursor.getColumnIndexOrThrow( // ambil hasil dari kolom yg dipilih, kalo ga ketemu akan throw exception
                            DatabaseContract.UserEntry.COLUMN_PASSWORD_HASH // select kolom password_hash
                    )
            );

            // Verify password
            boolean passwordValid =
                    PasswordHasher.verifyPassword( // cek password
                            password, // yg di masukin
                            storedHash // sesuai sama yg udah di daftarin ga?
                    );

            if (!passwordValid) { // kalo ga valid maka return null
                return null;
            }

            // Return authenticated user
            return new UserModel( // kalo valid akan return data user dengan objek UserModel
                    cursor.getLong( // ubah jadi long
                            cursor.getColumnIndexOrThrow( // ambil kolom id
                                    DatabaseContract.UserEntry._ID
                            )
                    ),
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.UserEntry.COLUMN_FULL_NAME
                            )
                    ),
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.UserEntry.COLUMN_USERNAME
                            )
                    ),
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.UserEntry.COLUMN_EMAIL
                            )
                    ),
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.UserEntry.COLUMN_PHONE
                            )
                    ),
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.UserEntry.COLUMN_ADDRESS
                            )
                    ),
                    cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseContract.UserEntry.COLUMN_ROLE
                            )
                    )
            );

            // setelah try selesai, otomatis cursor.close() => ditutup agar tidak tertahan karena Cursor pake resource dari database
        }
    }

    // =========================
    // CHECK DUPLICATE DATA
    // =========================

    private boolean exists(
            SQLiteDatabase db, // di pemanggilan functionnya nanti, ini harus ambil DatabaseHelper dulu
            String column, // kolom apa yg mau dicek
            String value // apa valuenya
    ) {

        String query =
                "SELECT 1 FROM " + // select 1 artinya apakah ada data yg cocok?
                        DatabaseContract.UserEntry.TABLE_NAME + // select dari tabel users
                        " WHERE " + column + " = ? LIMIT 1"; // where kolom = ...., LIMIT 1 = return 1 baris yg cocok

        try (Cursor cursor = db.rawQuery( // rawquery disini kita tulis query manual, beda sama yg diatas yg pake query doang (isi parameternya beda)
                query, // format query nya
                new String[]{value} // ini value yg mau di cek, di taro terpisah agar terhindar dari sql injection
        )) {
            return cursor.moveToFirst();
        }
    }

    // =========================
    // TIMESTAMP
    // =========================

    private String getCurrentTimestamp() {

        SimpleDateFormat format = new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                Locale.US
        );

        format.setTimeZone(TimeZone.getTimeZone("UTC"));

        return format.format(new Date());
    }
}
