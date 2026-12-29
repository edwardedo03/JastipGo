package com.uas.jastipgo.auth;

import android.os.Bundle;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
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

public class SignupActivity extends AppCompatActivity {

    private AuthRepository authRepository;
    private SessionManager sessionManager;
    private EditText etFullName;
    private EditText etEmail;
    private EditText etUsername;
    private EditText etPassword;
    private EditText etConfirmPassword;

    private CheckBox cbTerms;
    private Button btnSignup;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());
    private boolean buyerSelected = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_signup);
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

        etFullName = findViewById(R.id.editTextFullName);
        etEmail = findViewById(R.id.editTextEmailAddress);
        etUsername = findViewById(R.id.editTextUsername);
        etPassword = findViewById(R.id.editTextPassword);
        etConfirmPassword = findViewById(R.id.editTextConfirmPassword);

        btnSignup = findViewById(R.id.buttonSignup);
        cbTerms = findViewById(R.id.checkBoxTerm);

        ImageView btnBack = findViewById(R.id.imageView29);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        LinearLayout buyerCard = findViewById(R.id.cardRoleBuyer);
        LinearLayout jastiperCard = findViewById(R.id.cardRoleJastiper);

        buyerCard.setOnClickListener(v -> {
            buyerSelected = true;
            updateRoleSelection(buyerCard, jastiperCard);
        });

        jastiperCard.setOnClickListener(v -> {
            buyerSelected = false;
            updateRoleSelection(buyerCard, jastiperCard);
        });

        updateRoleSelection(buyerCard, jastiperCard);

        findViewById(R.id.buttonSignup).setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        // ambil nilai dari field text
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        // Check Terms and Conditions
        if (!cbTerms.isChecked()) {
            Toast.makeText(
                    this,
                    "Setujui syarat dan ketentuan.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // kalo true maka dia buyer, kalo false maka jastiper
        String role = buyerSelected ? "BUYER" : "JASTIPER";

        // ubah jadi status daftarin dan ga bisa dipencet button signup nya
        btnSignup.setEnabled(false);
        btnSignup.setText("Mendaftarkan...");

        // Run database and password hashing operations in background
        executor.execute(() -> { // ExecutorService menjalankan pekerjaan tersebut di background thread.

            // function signup (register)
            AuthRepository.RegisterResult result =
                    authRepository.register(
                            fullName, // isi parameter dari field yg diisi user
                            username,
                            email,
                            password,
                            confirmPassword,
                            role
                    );

            UserModel user = null; // definisiin variabel untuk nampung data user dari login

            if (result == AuthRepository.RegisterResult.SUCCESS) { // jika success insert ke database
                try {
                    user = authRepository.login(email, password); // coba login
                } catch (GeneralSecurityException e) {
                    e.printStackTrace();
                }
            }

            UserModel finalUser = user; // ambil data user hasil return login

            mainHandler.post(() -> { // update ui

                btnSignup.setEnabled(true);
                btnSignup.setText("Daftar");

                if (result == AuthRepository.RegisterResult.SUCCESS // jika berhasil register
                        && finalUser != null) { // dan sudah login (data user sudah di tarik)

                    sessionManager.saveSession(finalUser); // save session login saat ini

                    Toast.makeText( // kasih pesan toast berhasil regis
                            SignupActivity.this,
                            "Registrasi berhasil!",
                            Toast.LENGTH_SHORT
                    ).show();

                    navigateByRole(finalUser.getRole()); // pindah ke halaman sesuai role

                } else if (result == AuthRepository.RegisterResult.SUCCESS) { // kalo berhasil ke register doang, tapi ga ke login

                    Toast.makeText( // kasih pesan toast berhasil login dan diarahin untuk login
                            SignupActivity.this,
                            "Akun berhasil dibuat. Silakan login.",
                            Toast.LENGTH_LONG
                    ).show();

                    finish(); // back ke halaman login sebelumnya

                } else {

                    Toast.makeText( // selain itu kasih pesan error sesuai hasil return error dari register
                            SignupActivity.this,
                            getRegisterErrorMessage(result),
                            Toast.LENGTH_LONG
                    ).show();
                }
            });
        });
    }

    private String getRegisterErrorMessage( // nyediain template error dari gagal register (signup)
                                            AuthRepository.RegisterResult result
    ) {

        switch (result) {

            case EMPTY_FIELD:
                return "Semua field wajib diisi.";

            case INVALID_EMAIL:
                return "Format email tidak valid.";

            case INVALID_USERNAME:
                return "Username harus 3-20 karakter dan hanya huruf, angka, atau underscore.";

            case SHORT_PASSWORD:
                return "Password minimal 8 karakter.";

            case PASSWORD_MISMATCH:
                return "Konfirmasi password tidak cocok.";

            case INVALID_ROLE:
                return "Role yang dipilih tidak valid.";

            case EMAIL_ALREADY_EXISTS:
                return "Email sudah terdaftar.";

            case USERNAME_ALREADY_EXISTS:
                return "Username sudah digunakan.";

            case FAILED:
            default:
                return "Registrasi gagal. Silakan coba lagi.";
        }
    }

    private void navigateByRole(String role) {

        Intent intent;

        if ("BUYER".equalsIgnoreCase(role)) { // kalo role buyer di intent ke main buyer
            intent = new Intent(
                    SignupActivity.this,
                    MainActivity.class
            );

        } else if ("JASTIPER".equalsIgnoreCase(role)) { // kalo role jastiper di intent ke main jastiper
            intent = new Intent(
                    SignupActivity.this,
                    JastiperMainActivity.class
            );

        } else { // buat jaga jaga aja kalo ada error role ga masuk ke database
            Toast.makeText(
                    this,
                    "Role user tidak dikenali.",
                    Toast.LENGTH_SHORT
            ).show();

            sessionManager.clearSession(); // di clear session kalo ga berhasil pindah halaman (role ga ke detect)
            return;
        }

        // Prevent returning to signup screen using Back button
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void updateRoleSelection(LinearLayout buyerCard, LinearLayout jastiperCard) { // efek select role saat signup
        buyerCard.setBackgroundResource(buyerSelected
                ? R.drawable.bg_rounded_12_main_green_solid_stroke
                : R.drawable.bg_rounded_12_mono_stroke);
        jastiperCard.setBackgroundResource(buyerSelected
                ? R.drawable.bg_rounded_12_mono_stroke
                : R.drawable.bg_rounded_12_main_green_solid_stroke);

        ImageView buyerIcon = findViewById(R.id.imageView30);
        ImageView buyerCheck = findViewById(R.id.imageView31);
        ImageView jastiperIcon = findViewById(R.id.imageView32);
        ImageView jastiperCheck = findViewById(R.id.imageView33);
        buyerIcon.setBackgroundResource(buyerSelected ? R.drawable.bg_circle_dark_green : R.drawable.bg_circle_mono);
        buyerCheck.setBackgroundResource(buyerSelected ? R.drawable.bg_circle_dark_green : R.drawable.bg_circle_mono);
        jastiperIcon.setBackgroundResource(buyerSelected ? R.drawable.bg_circle_mono : R.drawable.bg_circle_dark_green);
        jastiperCheck.setBackgroundResource(buyerSelected ? R.drawable.bg_circle_mono : R.drawable.bg_circle_dark_green);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy(); // Memanggil implementasi onDestroy() dari parent class, yaitu AppCompatActivity.
        executor.shutdown(); // Memberitahu ExecutorService bahwa tidak boleh menerima pekerjaan baru dan akan menyelesaikan pekerjaan yang sudah terlanjur masuk antrean.
    }
}
