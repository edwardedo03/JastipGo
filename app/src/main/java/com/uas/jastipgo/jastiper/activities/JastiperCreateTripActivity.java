
package com.uas.jastipgo.jastiper.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.repositories.TripRepository;
import com.uas.jastipgo.utils.SessionManager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class JastiperCreateTripActivity extends AppCompatActivity {

    private EditText etDestination;
    private EditText etCountry;
    private EditText etDepartureDate;
    private EditText etReturnDate;
    private EditText etJastipDeadline;
    private EditText etQuota;

    private final SimpleDateFormat displayFormat =
            new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID"));

    private final SimpleDateFormat databaseFormat =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_create_trip);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (view, insets) -> {
                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );
                    view.setPadding(
                            bars.left, bars.top, bars.right, bars.bottom
                    );
                    return insets;
                }
        );

        initializeViews();
        setupDatePickers();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnNext).setOnClickListener(v -> saveTrip());
    }

    private void initializeViews() {
        etDestination = findViewById(R.id.etDestination);
        etCountry = findViewById(R.id.etCountry);
        etDepartureDate = findViewById(R.id.etDepartureDate);
        etReturnDate = findViewById(R.id.etReturnDate);
        etJastipDeadline = findViewById(R.id.etJastipDeadline);
        etQuota = findViewById(R.id.etQuota);
    }

    private void setupDatePickers() {
        setupDatePicker(etDepartureDate);
        setupDatePicker(etReturnDate);
        setupDatePicker(etJastipDeadline);
    }

    private void setupDatePicker(EditText field) {

        field.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            new DatePickerDialog(
                    this,
                    (picker, year, month, day) -> {

                        calendar.set(year, month, day);

                        field.setText(
                                displayFormat.format(calendar.getTime())
                        );
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });
    }

    private String convertToDatabaseDate(String displayDate)
            throws ParseException {

        Date date = displayFormat.parse(displayDate);

        if (date == null) {
            throw new ParseException("Tanggal tidak valid", 0);
        }

        return databaseFormat.format(date);
    }

    private void saveTrip() {

        String destination = etDestination.getText().toString().trim();
        String country = etCountry.getText().toString().trim();

        String departure = etDepartureDate.getText().toString().trim();
        String returning = etReturnDate.getText().toString().trim();
        String deadline = etJastipDeadline.getText().toString().trim();

        String quotaText = etQuota.getText().toString().trim();

        // Validasi input
        if (destination.isEmpty()) {
            etDestination.setError("Destinasi wajib diisi");
            etDestination.requestFocus();
            return;
        }

        if (country.isEmpty()) {
            etCountry.setError("Negara wajib diisi");
            etCountry.requestFocus();
            return;
        }

        if (departure.isEmpty()) {
            etDepartureDate.setError("Tanggal berangkat wajib dipilih");
            return;
        }

        if (returning.isEmpty()) {
            etReturnDate.setError("Tanggal pulang wajib dipilih");
            return;
        }

        if (deadline.isEmpty()) {
            etJastipDeadline.setError("Deadline wajib dipilih");
            return;
        }

        if (quotaText.isEmpty()) {
            etQuota.setError("Kuota wajib diisi");
            etQuota.requestFocus();
            return;
        }

        int quota;

        try {
            quota = Integer.parseInt(quotaText);

            if (quota <= 0) {
                etQuota.setError("Kuota harus lebih dari 0");
                return;
            }

        } catch (NumberFormatException exception) {
            etQuota.setError("Kuota tidak valid");
            return;
        }

        try {

            String departureDb = convertToDatabaseDate(departure);
            String returnDb = convertToDatabaseDate(returning);
            String deadlineDb = convertToDatabaseDate(deadline);

            Date departureDate = databaseFormat.parse(departureDb);
            Date returnDate = databaseFormat.parse(returnDb);
            Date deadlineDate = databaseFormat.parse(deadlineDb);

            Date today = databaseFormat.parse(
                    databaseFormat.format(new Date())
            );

            if (departureDate == null || returnDate == null
                    || deadlineDate == null || today == null) {
                Toast.makeText(this, "Tanggal tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }

            if (departureDate.before(today)) {
                etDepartureDate.setError("Tanggal berangkat tidak boleh di masa lalu");
                Toast.makeText(this, "Tanggal berangkat tidak boleh di masa lalu", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!returnDate.after(departureDate)) {
                etReturnDate.setError("Tanggal pulang harus setelah keberangkatan");
                Toast.makeText(this, "Tanggal pulang harus setelah keberangkatan", Toast.LENGTH_SHORT).show();
                return;
            }

            if (deadlineDate.after(departureDate)) {
                etJastipDeadline.setError("Deadline harus sebelum atau saat keberangkatan");
                Toast.makeText(this, "Deadline jastip harus sebelum atau saat keberangkatan", Toast.LENGTH_SHORT).show();
                return;
            }

            // Ambil identitas jastiper dari session
            SessionManager sessionManager = new SessionManager(this);

            if (!sessionManager.isLoggedIn()
                    || !sessionManager.isJastiper()) {
                Toast.makeText(
                        this,
                        "Sesi Jastiper tidak valid",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            long jastiperId = sessionManager.getUserId();
            if (jastiperId <= 0) {
                Toast.makeText(this, "ID akun Jastiper tidak valid. Silakan login ulang", Toast.LENGTH_SHORT).show();
                return;
            }

            TripModel trip = new TripModel(
                    0,
                    jastiperId,
                    destination,
                    country,
                    null,
                    departureDb,
                    returnDb,
                    deadlineDb,
                    quota,
                    0,
                    "OPEN"
            );

            DatabaseHelper databaseHelper = new DatabaseHelper(this);

            TripRepository repository =
                    new TripRepository(databaseHelper);

            long tripId = repository.createTrip(trip);

            if (tripId == -1) {
                Toast.makeText(
                        this,
                        "Gagal menyimpan trip",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            // Kirim ID trip ke halaman berikutnya
            Intent intent = new Intent(
                    this,
                    JastiperCreateTripAddProductsActivity.class
            );

            intent.putExtra("EXTRA_TRIP_ID", tripId);

            startActivity(intent);

            finish();

        } catch (ParseException exception) {

            Toast.makeText(
                    this,
                    "Format tanggal tidak valid",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception exception) {

            exception.printStackTrace();

            Toast.makeText(
                    this,
                    "Terjadi kesalahan saat membuat trip",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
