package com.uas.jastipgo.jastiper.activities;

import android.app.DatePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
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
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.repositories.TripRepository;
import com.uas.jastipgo.repositories.ProductRepository;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.SessionManager;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class JastiperEditTripActivity extends AppCompatActivity {
    private final SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID"));
    private final SimpleDateFormat databaseFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private EditText destination, description, departure, returning, deadline, quota, serviceFee;
    private Spinner country;
    private TextView currencyLabel;
    private ImageView imagePreview;
    private TextView removeImage, selectImage;
    private TripRepository repository;
    private TripModel original;
    private String imagePath;
    private String replacementPath;
    private boolean hasProducts;

    private final ActivityResultLauncher<PickVisualMediaRequest> imagePicker = registerForActivityResult(
            new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri == null) return;
                try {
                    String newPath = LocalImageStorage.copy(this, uri, "trip_images");
                    LocalImageStorage.delete(this, replacementPath);
                    replacementPath = newPath;
                    imagePath = newPath;
                    updateImage();
                } catch (Exception exception) {
                    Toast.makeText(this, "Gambar trip gagal disalin", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_edit_trip);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        long tripId = getIntent().getLongExtra(JastiperTripDetailActivity.EXTRA_TRIP_ID, -1);
        repository = new TripRepository(new DatabaseHelper(this));
        SessionManager session = new SessionManager(this);
        original = repository.getTripByIdForJastiper(tripId);
        if (original == null || !session.isLoggedIn() || !session.isJastiper()
                || original.getJastiperId() != session.getUserId()) {
            Toast.makeText(this, "Trip tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        destination = findViewById(R.id.etDestination);
        country = findViewById(R.id.etCountry);
        currencyLabel = findViewById(R.id.tvTripCurrency);
        serviceFee = findViewById(R.id.etServiceFeePercent);
        description = findViewById(R.id.etTripDescription);
        departure = findViewById(R.id.etDepartureDate);
        returning = findViewById(R.id.etReturnDate);
        deadline = findViewById(R.id.etJastipDeadline);
        quota = findViewById(R.id.etQuota);
        imagePreview = findViewById(R.id.ivTripPreview);
        removeImage = findViewById(R.id.btnRemoveTripImage);
        selectImage = findViewById(R.id.btnSelectTripImage);
        hasProducts = !new ProductRepository(new DatabaseHelper(this))
                .getProductsByTripForJastiper(tripId).isEmpty();
        java.util.List<String> countries = new java.util.ArrayList<>(CurrencyUtils.COUNTRIES);
        String canonicalCountry = CurrencyUtils.getCanonicalCountry(original.getCountry());
        if (canonicalCountry == null && !countries.contains(original.getCountry())) countries.add(original.getCountry());
        ArrayAdapter<String> countryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, countries);
        countryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        country.setAdapter(countryAdapter);
        country.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateCurrencyLabel();
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) { }
        });
        country.setEnabled(!hasProducts);
        fillForm();
        setupDatePicker(departure);
        setupDatePicker(returning);
        setupDatePicker(deadline);
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        selectImage.setOnClickListener(view -> imagePicker.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build()));
        imagePreview.setOnClickListener(view -> selectImage.performClick());
        removeImage.setOnClickListener(view -> {
            if (replacementPath != null) LocalImageStorage.delete(this, replacementPath);
            replacementPath = null;
            imagePath = null;
            updateImage();
        });
        findViewById(R.id.btnNext).setOnClickListener(view -> saveChanges());
    }

    private void fillForm() {
        destination.setText(original.getDestination());
        String canonical = CurrencyUtils.getCanonicalCountry(original.getCountry());
        int countryPosition = canonical == null ? -1 : CurrencyUtils.COUNTRIES.indexOf(canonical);
        if (countryPosition < 0) {
            for (int i = 0; i < country.getCount(); i++) {
                if (original.getCountry().equals(country.getItemAtPosition(i))) { countryPosition = i; break; }
            }
        }
        if (countryPosition >= 0) country.setSelection(countryPosition);
        serviceFee.setText(CurrencyUtils.formatPercentage(original.getServiceFeeBps()).replace("%", ""));
        description.setText(original.getDescription());
        departure.setText(toDisplayDate(original.getDepartureDate()));
        returning.setText(toDisplayDate(original.getReturnDate()));
        deadline.setText(toDisplayDate(original.getJastipDeadline()));
        quota.setText(String.valueOf(original.getQuotaTotal()));
        imagePath = original.getImagePath();
        updateCurrencyLabel();
        updateImage();
    }

    private void updateCurrencyLabel() {
        String currencyCode = hasProducts ? original.getCurrencyCode()
                : CurrencyUtils.getCurrencyCode(String.valueOf(country.getSelectedItem()));
        currencyLabel.setText(CurrencyUtils.isSupportedCurrency(currencyCode)
                ? "Mata uang: " + currencyCode + " (" + CurrencyUtils.getCurrencySymbol(currencyCode) + ")"
                : "Pilih negara untuk menentukan mata uang");
    }

    private void setupDatePicker(EditText field) {
        field.setOnClickListener(view -> {
            Calendar calendar = Calendar.getInstance();
            try {
                Date current = displayFormat.parse(field.getText().toString());
                if (current != null) calendar.setTime(current);
            } catch (ParseException ignored) { }
            new DatePickerDialog(this, (picker, year, month, day) -> {
                calendar.set(year, month, day);
                field.setText(displayFormat.format(calendar.getTime()));
                field.setError(null);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void saveChanges() {
        String destinationValue = destination.getText().toString().trim();
        String countryValue = hasProducts ? original.getCountry() : String.valueOf(country.getSelectedItem());
        String currencyCode = hasProducts ? original.getCurrencyCode() : CurrencyUtils.getCurrencyCode(countryValue);
        String departureValue = departure.getText().toString().trim();
        String returnValue = returning.getText().toString().trim();
        String deadlineValue = deadline.getText().toString().trim();
        String quotaValue = quota.getText().toString().trim();
        if (destinationValue.isEmpty()) { destination.setError("Destinasi wajib diisi"); return; }
        if (!CurrencyUtils.isSupportedCurrency(currencyCode)) {
            Toast.makeText(this, "Pilih negara yang didukung", Toast.LENGTH_SHORT).show(); return;
        }
        final int serviceFeeBps;
        try {
            serviceFeeBps = CurrencyUtils.percentageToBasisPoints(serviceFee.getText().toString());
        } catch (IllegalArgumentException exception) {
            serviceFee.setError("Fee harus 0–100% (maksimal 2 angka desimal)"); return;
        }
        if (departureValue.isEmpty()) { departure.setError("Tanggal berangkat wajib dipilih"); return; }
        if (returnValue.isEmpty()) { returning.setError("Tanggal pulang wajib dipilih"); return; }
        if (deadlineValue.isEmpty()) { deadline.setError("Deadline wajib dipilih"); return; }
        if (quotaValue.isEmpty()) { quota.setError("Kuota wajib diisi"); return; }
        int quotaTotal;
        try {
            quotaTotal = Integer.parseInt(quotaValue);
            if (quotaTotal <= 0) throw new NumberFormatException();
        } catch (NumberFormatException exception) {
            quota.setError("Kuota harus berupa angka lebih dari 0"); return;
        }
        try {
            Date departDate = displayFormat.parse(departureValue);
            Date returnDate = displayFormat.parse(returnValue);
            Date deadlineDate = displayFormat.parse(deadlineValue);
            Date today = databaseFormat.parse(databaseFormat.format(new Date()));
            if (departDate == null || today == null || departDate.before(today)) {
                departure.setError("Tanggal berangkat tidak boleh di masa lalu"); return;
            }
            if (returnDate == null || !returnDate.after(departDate)) {
                returning.setError("Tanggal pulang harus setelah keberangkatan"); return;
            }
            if (deadlineDate == null || deadlineDate.before(today)) {
                deadline.setError("Deadline jastip tidak boleh sebelum hari ini"); return;
            }
            if (replacementPath != null && !LocalImageStorage.file(this, replacementPath).isFile()) {
                Toast.makeText(this, "Gambar trip tidak tersedia", Toast.LENGTH_SHORT).show(); return;
            }
            TripModel updated = new TripModel(original.getId(), original.getJastiperId(), destinationValue,
                    countryValue, description.getText().toString().trim(), toDatabaseDate(departDate),
                    toDatabaseDate(returnDate), toDatabaseDate(deadlineDate), quotaTotal,
                    original.getQuotaFilled(), original.getStatus(), imagePath, currencyCode, serviceFeeBps);
            if (repository.updateTrip(updated) <= 0) {
                cleanupReplacement();
                Toast.makeText(this, "Trip gagal diperbarui", Toast.LENGTH_SHORT).show(); return;
            }
            if (!java.util.Objects.equals(original.getImagePath(), imagePath)) {
                LocalImageStorage.delete(this, original.getImagePath());
            }
            replacementPath = null;
            setResult(RESULT_OK);
            finish();
        } catch (ParseException exception) {
            Toast.makeText(this, "Format tanggal tidak valid", Toast.LENGTH_SHORT).show();
        }
    }

    private String toDisplayDate(String date) {
        try {
            Date parsed = databaseFormat.parse(date);
            return parsed == null ? "" : displayFormat.format(parsed);
        } catch (ParseException exception) {
            return "";
        }
    }

    private String toDatabaseDate(Date date) {
        return databaseFormat.format(date);
    }

    private void cleanupReplacement() {
        LocalImageStorage.delete(this, replacementPath);
        replacementPath = null;
        imagePath = original.getImagePath();
        updateImage();
    }

    private void updateImage() {
        File file = LocalImageStorage.file(this, imagePath);
        boolean available = file != null && file.isFile();
        imagePreview.setImageURI(available ? Uri.fromFile(file) : null);
        imagePreview.setVisibility(available ? View.VISIBLE : View.GONE);
        removeImage.setVisibility(imagePath == null ? View.GONE : View.VISIBLE);
        selectImage.setVisibility(imagePath == null ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        LocalImageStorage.delete(this, replacementPath);
        super.onDestroy();
    }
}
