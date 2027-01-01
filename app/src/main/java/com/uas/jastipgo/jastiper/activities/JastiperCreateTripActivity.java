package com.uas.jastipgo.jastiper.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.SessionManager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class JastiperCreateTripActivity extends AppCompatActivity {
    private static final String EXTRA_PRODUCTS = "draft_products";
    private static final String EXTRA_IMAGE_PATH = "trip_image_path";
    private final SimpleDateFormat displayFormat = // format tanggal UI: hari - bulan - tahun
            new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID"));
    private final SimpleDateFormat databaseFormat = // format tanggal database: tahun - bulan - hari
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private EditText destination, description, departure, returning, deadline, quota, serviceFee;
    private Spinner country;
    private TextView currencyLabel;
    private ImageView imagePreview;
    private TextView removeImage;
    private TextView selectImage;
    private String imagePath;
    private String draftProducts = "[]";

    private final ActivityResultLauncher<PickVisualMediaRequest> imagePicker = registerForActivityResult(
            new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri == null) return;
                try {
                    String newPath = LocalImageStorage.copy(this, uri, "trip_images");
                    LocalImageStorage.delete(this, imagePath);
                    imagePath = newPath;
                    updateImage();
                } catch (Exception exception) {
                    Toast.makeText(this, "Gambar trip gagal disalin", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Intent> addProducts = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String products = result.getData().getStringExtra(EXTRA_PRODUCTS);
                    if (products != null) draftProducts = products;
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_create_trip);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // definisiin variabel xml
        destination = findViewById(R.id.etDestination);
        country = findViewById(R.id.etCountry);
        currencyLabel = findViewById(R.id.tvTripCurrency);
        serviceFee = findViewById(R.id.etServiceFeePercent);
        ArrayAdapter<String> countryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, CurrencyUtils.COUNTRIES);
        countryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        country.setAdapter(countryAdapter);
        country.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateCurrencyLabel(CurrencyUtils.getCurrencyCode((String) parent.getItemAtPosition(position)));
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
        description = findViewById(R.id.etTripDescription);
        departure = findViewById(R.id.etDepartureDate);
        returning = findViewById(R.id.etReturnDate);
        deadline = findViewById(R.id.etJastipDeadline);
        quota = findViewById(R.id.etQuota);
        imagePreview = findViewById(R.id.ivTripPreview);
        removeImage = findViewById(R.id.btnRemoveTripImage);
        selectImage = findViewById(R.id.btnSelectTripImage);

        setupDatePicker(departure); // aktifkan date picker untuk field tanggal
        setupDatePicker(returning);
        setupDatePicker(deadline);

        if (savedInstanceState != null) {
            imagePath = savedInstanceState.getString(EXTRA_IMAGE_PATH);
            draftProducts = savedInstanceState.getString(EXTRA_PRODUCTS, "[]");
        } else if (getIntent().getExtras() != null) {
            destination.setText(getIntent().getStringExtra("destination"));
            String savedCountry = CurrencyUtils.getCanonicalCountry(getIntent().getStringExtra("country"));
            if (savedCountry != null) country.setSelection(CurrencyUtils.COUNTRIES.indexOf(savedCountry));
            serviceFee.setText(getIntent().hasExtra("service_fee_bps")
                    ? CurrencyUtils.formatPercentage(getIntent().getIntExtra("service_fee_bps", 1000)) : "10");
            departure.setText(getIntent().getStringExtra("departure"));
            returning.setText(getIntent().getStringExtra("returning"));
            deadline.setText(getIntent().getStringExtra("deadline"));
            quota.setText(getIntent().getStringExtra("quota"));
            imagePath = getIntent().getStringExtra(EXTRA_IMAGE_PATH);
            draftProducts = getIntent().getStringExtra(EXTRA_PRODUCTS) == null ? "[]" : getIntent().getStringExtra(EXTRA_PRODUCTS);
        }

        updateImage();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        selectImage.setOnClickListener(v ->
                imagePicker.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build()));

        imagePreview.setOnClickListener(v -> selectImage.performClick());

        removeImage.setOnClickListener(v -> {
            LocalImageStorage.delete(this, imagePath);
            imagePath = null;
            updateImage();
        });

        findViewById(R.id.btnNext).setOnClickListener(v -> openAddProducts()); // lanjut tanpa menyimpan Trip; simpan saat Selesai
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putString(EXTRA_IMAGE_PATH, imagePath);
        state.putString(EXTRA_PRODUCTS, draftProducts);
        super.onSaveInstanceState(state);
    }

    private void setupDatePicker(EditText field) { // field tanggal menampilkan dialog date picker
        field.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance(); // ambil tanggal sekarang sebagai nilai awal picker
            new DatePickerDialog(this, (picker, year, month, day) -> {
                calendar.set(year, month, day);
                field.setText(displayFormat.format(calendar.getTime()));
                field.setError(null);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void updateCurrencyLabel(String currencyCode) {
        currencyLabel.setText(currencyCode == null ? "Mata uang tidak tersedia"
                : "Mata uang: " + currencyCode + " (" + CurrencyUtils.getCurrencySymbol(currencyCode) + ")");
    }

    private void openAddProducts() {
        // Ambil nilai form untuk divalidasi dan diteruskan ke halaman tambah produk.
        String dest = destination.getText().toString().trim();
        String nation = String.valueOf(country.getSelectedItem());
        String currencyCode = CurrencyUtils.getCurrencyCode(nation);
        String depart = departure.getText().toString().trim();
        String ret = returning.getText().toString().trim();
        String close = deadline.getText().toString().trim();
        String quotaValue = quota.getText().toString().trim();

        // validasi
        if (dest.isEmpty()) { destination.setError("Destinasi wajib diisi"); return; }
        if (currencyCode == null) { Toast.makeText(this, "Negara tidak didukung", Toast.LENGTH_SHORT).show(); return; }
        final int serviceFeeBps;
        try {
            serviceFeeBps = CurrencyUtils.percentageToBasisPoints(serviceFee.getText().toString());
        } catch (IllegalArgumentException exception) {
            serviceFee.setError("Fee harus 0–100% (maksimal 2 angka desimal)"); return;
        }
        if (depart.isEmpty()) { departure.setError("Tanggal berangkat wajib dipilih"); return; }
        if (ret.isEmpty()) { returning.setError("Tanggal pulang wajib dipilih"); return; }
        if (close.isEmpty()) { deadline.setError("Deadline wajib dipilih"); return; }
        if (quotaValue.isEmpty()) { quota.setError("Kuota wajib diisi"); return; }
        int quotaInt;

        // definisiin date yg untuk db
        String departDb, returnDb, closeDb;

        try {
            quotaInt = Integer.parseInt(quotaValue); // parse kuota ke integer

            if (quotaInt <= 0) throw new NumberFormatException();

            // Ubah tanggal tampilan ke format database sebelum dikirim ke halaman berikutnya.
            departDb = convertDate(depart);
            returnDb = convertDate(ret);
            closeDb = convertDate(close);

            Date departDate = databaseFormat.parse(departDb);
            Date returnDate = databaseFormat.parse(returnDb);
            Date closeDate = databaseFormat.parse(closeDb);
            Date today = databaseFormat.parse(databaseFormat.format(new Date())); // ambil date saat ini

            if (departDate == null || returnDate == null || today == null) {
                departure.setFocusableInTouchMode(true);
                departure.requestFocus();
                departure.setError("Tanggal belum diisi lengkap");
                return;
            }

            if (departDate.before(today)) {
                departure.setFocusableInTouchMode(true);
                departure.requestFocus();
                departure.setError("Tanggal berangkat tidak bisa sebelum hari ini");
                return;
            }

            if (closeDate.before(today)) {
                deadline.setFocusableInTouchMode(true);
                deadline.requestFocus();
                deadline.setError("Tanggal tutup jastip tidak bisa sebelum hari ini");
                return;
            }

            if (closeDate.after(returnDate)) {
                deadline.setFocusableInTouchMode(true);
                deadline.requestFocus();
                deadline.setError("Tanggal tutup jastip tidak bisa setelah tanggal pulang");
                return;
            }

            if (!returnDate.after(departDate)) {
                returning.setFocusableInTouchMode(true);
                returning.requestFocus();
                returning.setError("Tanggal pulang harus setelah keberangkatan");
                return;
            }

        } catch (NumberFormatException exception) { // kuota bukan angka atau di luar kapasitas integer
            quota.setError("Kuota tidak valid"); return;
        } catch (ParseException exception) {
            Toast.makeText(this, "Format tanggal tidak valid", Toast.LENGTH_SHORT).show(); return;
        }
        // Pastikan sesi Jastiper valid sebelum lanjut membuat Trip nanti di tombol Selesai.
        SessionManager session = new SessionManager(this);
        if (!session.isLoggedIn() || !session.isJastiper() || session.getUserId() <= 0) {
            Toast.makeText(this, "Sesi Jastiper tidak valid", Toast.LENGTH_SHORT).show(); return;
        }
        Intent intent = new Intent(this, JastiperCreateTripAddProductsActivity.class);
        intent.putExtra("destination", dest);
        intent.putExtra("country", nation);
        intent.putExtra("currency_code", currencyCode);
        intent.putExtra("service_fee_bps", serviceFeeBps);
        intent.putExtra("description", description.getText().toString().trim());
        intent.putExtra("departure", departDb);
        intent.putExtra("returning", returnDb);
        intent.putExtra("deadline", closeDb);
        intent.putExtra("quota", quotaInt);
        intent.putExtra(EXTRA_IMAGE_PATH, imagePath);
        intent.putExtra(EXTRA_PRODUCTS, draftProducts);
        addProducts.launch(intent);
    }

    private String convertDate(String date) throws ParseException { // konversi tanggal UI ke format database
        Date parsed = displayFormat.parse(date);

        // kalo ga ada hasil maka error
        if (parsed == null) throw new ParseException("Tanggal tidak valid", 0);

        return databaseFormat.format(parsed); // return ke database format
    }

    private void updateImage() {
        java.io.File file = LocalImageStorage.file(this, imagePath);
        boolean available = file != null && file.isFile();
        imagePreview.setImageURI(available ? Uri.fromFile(file) : null);
        imagePreview.setVisibility(available ? View.VISIBLE : View.GONE);
        removeImage.setVisibility(imagePath == null ? View.GONE : View.VISIBLE);
        selectImage.setVisibility(imagePath == null ? View.VISIBLE : View.GONE);
    }
}
