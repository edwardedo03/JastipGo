package com.uas.jastipgo.buyer.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.UserModel;
import com.uas.jastipgo.repositories.UserRepository;
import com.uas.jastipgo.utils.SessionManager;

public class EditProfileActivity extends AppCompatActivity {
    private EditText fullName;
    private EditText username;
    private EditText email;
    private EditText phone;
    private EditText address;
    private UserRepository userRepository;
    private SessionManager session;
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_edit_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        session = new SessionManager(this);
        userRepository = new UserRepository(new DatabaseHelper(this));
        if (!session.isLoggedIn() || !session.isBuyer()) {
            Toast.makeText(this, "Silakan masuk sebagai buyer", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        userId = session.getUserId();
        UserModel user = userRepository.getUserById(userId);
        if (user == null || !"BUYER".equals(user.getRole())) {
            Toast.makeText(this, "Data profil tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fullName = findViewById(R.id.etProfileFullName);
        username = findViewById(R.id.etProfileUsername);
        email = findViewById(R.id.etProfileEmail);
        phone = findViewById(R.id.etProfilePhone);
        address = findViewById(R.id.etProfileAddress);
        fullName.setText(user.getFullName());
        username.setText(user.getUsername());
        email.setText(user.getEmail());
        phone.setText(user.getPhone());
        address.setText(user.getAddress());
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnSaveProfile).setOnClickListener(this::saveProfile);
    }

    private void saveProfile(View view) {
        String phoneValue = phone.getText().toString().trim();
        if (phoneValue.isEmpty() || !phoneValue.matches("\\+?[0-9()\\- ]{6,19}")
                || phoneValue.replaceAll("\\D", "").length() < 7
                || phoneValue.replaceAll("\\D", "").length() > 15) {
            phone.setError("Masukkan nomor telepon yang valid (7–15 digit)");
            phone.requestFocus();
            return;
        }
        if (fullName.getText().toString().trim().isEmpty()) {
            fullName.setError("Nama lengkap wajib diisi");
            fullName.requestFocus();
            return;
        }
        if (!username.getText().toString().trim().matches("^[a-zA-Z0-9_]{3,20}$")) {
            username.setError("Username harus 3–20 karakter (huruf, angka, underscore)");
            username.requestFocus();
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.getText().toString().trim()).matches()) {
            email.setError("Masukkan email yang valid");
            email.requestFocus();
            return;
        }
        UserRepository.ProfileUpdateResult result = userRepository.updateProfile(userId,
                fullName.getText().toString(), username.getText().toString(), email.getText().toString(),
                phoneValue, address.getText().toString());
        switch (result) {
            case UPDATED:
                UserModel updated = userRepository.getUserById(userId);
                if (updated != null) session.saveSession(updated);
                Toast.makeText(this, "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
                break;
            case INVALID:
                Toast.makeText(this, "Periksa nama, username, email, dan nomor telepon", Toast.LENGTH_LONG).show();
                break;
            case USERNAME_TAKEN:
                username.setError("Username sudah digunakan");
                username.requestFocus();
                break;
            case EMAIL_TAKEN:
                email.setError("Email sudah digunakan");
                email.requestFocus();
                break;
            case NOT_FOUND:
                Toast.makeText(this, "Data profil tidak ditemukan", Toast.LENGTH_LONG).show();
                break;
            default:
                Toast.makeText(this, "Profil gagal disimpan. Coba lagi.", Toast.LENGTH_LONG).show();
        }
    }
}
