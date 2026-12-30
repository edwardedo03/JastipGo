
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

import com.google.android.material.snackbar.Snackbar;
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

    private final SimpleDateFormat displayFormat = // set formatnya hari - bulan - tahun (ini untuk yg di ui)
            new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID"));

    private final SimpleDateFormat databaseFormat = // set formatnya tahun - bulan - hari (ini untuk yg di database)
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

        initializeViews(); // definisiin variabel
        setupDatePickers(); // aktifin datepicker

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnNext).setOnClickListener(v -> saveTrip()); // proses yg udah di isi di field kemudian next ke add product
    }

    private void initializeViews() {
        etDestination = findViewById(R.id.etDestination);
        etCountry = findViewById(R.id.etCountry);
        etDepartureDate = findViewById(R.id.etDepartureDate);
        etReturnDate = findViewById(R.id.etReturnDate);
        etJastipDeadline = findViewById(R.id.etJastipDeadline);
        etQuota = findViewById(R.id.etQuota);
    }

    private void setupDatePickers() { // jadiin et yg untuk tanggal bisa nampilin dialog date picker
        setupDatePicker(etDepartureDate);
        setupDatePicker(etReturnDate);
        setupDatePicker(etJastipDeadline);
    }

    private void setupDatePicker(EditText field) { // untuk field yg date picker

        field.setOnClickListener(v -> { // kasih on click listener

            Calendar calendar = Calendar.getInstance(); // ambil library calendar

            new DatePickerDialog( // buat dialog untuk date picker
                    this,
                    (picker, year, month, day) -> {

                        calendar.set(year, month, day);

                        field.setText(displayFormat.format(calendar.getTime()));
                        field.setError(null);
                    },
                    // ngambil tanggal default saat ini untuk tampil saat pertama buka dialog
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            ).show();
        });
    }

    private String convertToDatabaseDate(String displayDate) // tanggal diconvert ke format untuk masuk database
            throws ParseException {

        Date date = displayFormat.parse(displayDate);

        if (date == null) {
            throw new ParseException("Tanggal tidak valid", 0);
        }

        return databaseFormat.format(date);
    }

    private void saveTrip() {

        // ambil isi value field yg sudah di isi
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
            etDepartureDate.setFocusableInTouchMode(true);
            etDepartureDate.requestFocus();
            etDepartureDate.setError("Tanggal berangkat wajib dipilih");
            return;
        }

        if (returning.isEmpty()) {
            etReturnDate.setFocusableInTouchMode(true);
            etReturnDate.requestFocus();
            etReturnDate.setError("Tanggal pulang wajib dipilih");
            return;
        }

        if (deadline.isEmpty()) {
            etJastipDeadline.setFocusableInTouchMode(true);
            etJastipDeadline.requestFocus();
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
            quota = Integer.parseInt(quotaText); // parse ke int

            if (quota <= 0) {
                etQuota.setError("Kuota harus lebih dari 0");
                return;
            }

        } catch (NumberFormatException exception) { // kalo kuota ga angka jadi error
            etQuota.setError("Kuota tidak valid");
            return;
        }

        try {

            // ini variabel untuk masuk database
            String departureDb = convertToDatabaseDate(departure);
            String returnDb = convertToDatabaseDate(returning);
            String deadlineDb = convertToDatabaseDate(deadline);

            // ini untuk tampil di ui
            Date departureDate = databaseFormat.parse(departureDb);
            Date returnDate = databaseFormat.parse(returnDb);
            Date deadlineDate = databaseFormat.parse(deadlineDb);

            // ambil tanggal saat ini
            Date today = databaseFormat.parse(
                    databaseFormat.format(new Date())
            );

            if (departureDate == null || returnDate == null
                    || deadlineDate == null || today == null) {
                Toast.makeText(this, "Tanggal tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }

            // kalo berangkat  sebelum tanggal saat ini = ga bisa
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

            // Ambil identitas jastiper dari session
            SessionManager sessionManager = new SessionManager(this);

            if (!sessionManager.isLoggedIn() // kalo jastiper ga ada session, maka ga bisa bikin trip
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

            TripModel trip = new TripModel( // masukin data yg udah di masukin ke variabel trip sebagai 1 kesatuan objek TripModel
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

            TripRepository repository = new TripRepository(databaseHelper); // ambil repository

            long tripId = repository.createTrip(trip); // buat trip dari value field yg sudah diisi

            if (tripId == -1) { // kalo ga kebuat trip id nya => gagal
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

            intent.putExtra("EXTRA_TRIP_ID", tripId); // kirim trip id ke activity add product biar ada keterhubungan (foreign key)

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
