
package com.uas.jastipgo.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.uas.jastipgo.models.UserModel;

public class SessionManager {

    // =========================
    // PREFERENCES CONFIGURATION
    // =========================

    private static final String PREF_NAME = "jastipgo_session";

    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_ADDRESS = "address";
    private static final String KEY_ROLE = "role";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {

        preferences = context.getApplicationContext()
                .getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );
    }

    // =========================
    // SAVE SESSION
    // =========================

    public void saveSession(UserModel user) {

        SharedPreferences.Editor editor = preferences.edit();

        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putLong(KEY_USER_ID, user.getId());
        editor.putString(KEY_FULL_NAME, user.getFullName());
        editor.putString(KEY_USERNAME, user.getUsername());
        editor.putString(KEY_EMAIL, user.getEmail());
        editor.putString(KEY_PHONE, user.getPhone());
        editor.putString(KEY_ADDRESS, user.getAddress());
        editor.putString(KEY_ROLE, user.getRole());

        editor.apply();
    }

    // =========================
    // CHECK SESSION
    // =========================

    public boolean isLoggedIn() { // function cek login atau ngga, returnnya true/false

        return preferences.getBoolean(
                KEY_IS_LOGGED_IN,
                false
        );
    }

    // =========================
    // GET CURRENT USER DATA
    // =========================

    public long getUserId() {

        return preferences.getLong(KEY_USER_ID, -1);
    }

    public String getFullName() {

        return preferences.getString(KEY_FULL_NAME, null);
    }

    public String getUsername() {

        return preferences.getString(KEY_USERNAME, null);
    }

    public String getEmail() {

        return preferences.getString(KEY_EMAIL, null);
    }

    public String getPhone() {

        return preferences.getString(KEY_PHONE, null);
    }

    public String getAddress() {

        return preferences.getString(KEY_ADDRESS, null);
    }

    public String getRole() {

        return preferences.getString(KEY_ROLE, null);
    }

    // =========================
    // CHECK USER ROLE
    // =========================

    public boolean isBuyer() { // cek buyer atau bukan rolenya

        return "BUYER".equals(getRole()); // kasih string nama role, di equal ke role yg di data
    }

    public boolean isJastiper() { // cek jastiper atau bukan rolenya

        return "JASTIPER".equals(getRole()); // kasih string nama role, di equal ke role yg di data
    }

    // =========================
    // GET CURRENT USER MODEL
    // =========================

    public UserModel getCurrentUser() {

        if (!isLoggedIn()) { // kalo ga login langsung return (kalo false => return)
            return null;
        }

        return new UserModel( // ambil data user saat ini
                getUserId(),
                getFullName(),
                getUsername(),
                getEmail(),
                getPhone(),
                getAddress(),
                getRole()
        );
    }

    // =========================
    // CLEAR SESSION / LOGOUT
    // =========================

    public void clearSession() { // logout panggil function ini buat clear session

        preferences.edit()
                .clear()
                .apply();
    }
}
