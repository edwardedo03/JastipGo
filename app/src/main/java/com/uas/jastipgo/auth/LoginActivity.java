package com.uas.jastipgo.auth;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;

import com.uas.jastipgo.R;
import com.uas.jastipgo.buyer.activities.MainActivity;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.jastiper.activities.JastiperMainActivity;
import com.uas.jastipgo.models.UserModel;
import com.uas.jastipgo.repositories.AuthRepository;
import com.uas.jastipgo.utils.SessionManager;

import java.security.GeneralSecurityException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private Button btnLogin;

    private AuthRepository authRepository;
    private SessionManager sessionManager;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        NestedScrollView signupScroll =
                findViewById(R.id.signupScroll);

        ViewCompat.setOnApplyWindowInsetsListener(
                signupScroll,
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    Insets ime = insets.getInsets(
                            WindowInsetsCompat.Type.ime()
                    );

                    int bottomPadding = Math.max(
                            systemBars.bottom,
                            ime.bottom
                    );

                    v.setPadding(
                            v.getPaddingLeft(),
                            v.getPaddingTop(),
                            v.getPaddingRight(),
                            bottomPadding
                    );

                    return insets;
                }
        );
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        authRepository = new AuthRepository(new DatabaseHelper(this));

        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) { // kalo masih login session nya akan langsung di arahin ke main activity
            navigateByRole(sessionManager.getRole());
            return;
        }

        etEmail = findViewById(R.id.editTextEmail);
        etPassword = findViewById(R.id.editTextPassword);
        btnLogin = findViewById(R.id.buttonLogin);

        btnLogin.setOnClickListener(v -> loginUser());

        TextView btnSignup = findViewById(R.id.btnSignup);
        btnSignup.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
            startActivity(intent);
        });
    }

    private void loginUser() {

        // ambil isi field yg di isi
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty()) {
            etEmail.setError("Email wajib diisi.");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { // patterns.EMAIL_ADDRESS itu regex untuk email
            etEmail.setError("Format penulisan email salah");
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password wajib diisi.");
            etPassword.requestFocus();
            return;
        }

        // nunjukin proses setelah teken button login
        btnLogin.setEnabled(false); // jadi ga bisa di pencet
        btnLogin.setText("Memproses..."); // ganti tulisan dari login ke memproses

        executor.execute(() -> {

            UserModel user = null;
            boolean authenticationError = false; // buat cek authentication berhasil atau ngga

            try {
                user = authRepository.login(email, password); // hasil return login berupa data user, disimpen di variabel user
            } catch (GeneralSecurityException e) {
                authenticationError = true;
                e.printStackTrace();
            }

            UserModel finalUser = user; // kirim ke final user
            boolean finalAuthenticationError = authenticationError; // kalo error jadi true

            mainHandler.post(() -> {

                // dikembalikan ke default
                btnLogin.setEnabled(true);
                btnLogin.setText("Masuk");

                if (finalAuthenticationError) { // kalo authentication gagal
                    Toast.makeText( // dikasih pesan lewat toast kalo ada kesalahan
                            LoginActivity.this,
                            "Terjadi kesalahan saat memverifikasi password.",
                            Toast.LENGTH_LONG
                    ).show();
                    return;
                }

                if (finalUser == null) { // kalo finaluser (hasil login ga return data user) = artinya gagal
                    Toast.makeText( // kasih pesan toast email atau password yg salah di masukin
                            LoginActivity.this,
                            "Email atau password salah.",
                            Toast.LENGTH_LONG
                    ).show();
                    return;
                }

                // Save session
                sessionManager.saveSession(finalUser);

                Toast.makeText( // setelah berhasil juga di kasih pesan toast berhasil
                        LoginActivity.this,
                        "Login berhasil. Selamat datang, "
                                + finalUser.getFullName() + "!",
                        Toast.LENGTH_SHORT
                ).show();

                // Navigate based on user role
                navigateByRole(finalUser.getRole());
            });
        });
    }

    private void navigateByRole(String role) {

        Intent intent;

        if ("BUYER".equalsIgnoreCase(role)) {

            intent = new Intent(
                    LoginActivity.this,
                    MainActivity.class
            );

        } else if ("JASTIPER".equalsIgnoreCase(role)) {

            intent = new Intent(
                    LoginActivity.this,
                    JastiperMainActivity.class
            );

        } else {

            sessionManager.clearSession();

            Toast.makeText(
                    this,
                    "Role akun tidak dikenali.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
