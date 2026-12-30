package com.uas.jastipgo.jastiper.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.ProductModel;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.repositories.TripRepository;
import com.uas.jastipgo.repositories.ProductRepository;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.SessionManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JastiperCreateTripAddProductsActivity extends AppCompatActivity {
    public static final String EXTRA_EXISTING_TRIP_ID = "existing_trip_id";
    private static final String EXTRA_PRODUCTS = "draft_products";
    private static final String STATE_PRODUCTS = "state_products";
    private static final String STATE_SELECTED_IMAGE = "state_selected_image";
    private final List<ProductModel> products = new ArrayList<>();
    private ImageView imagePreview;
    private TextView removeImage, finishButton;
    private TextView selectImage;
    private LinearLayout productContainer;
    private String selectedImagePath;
    private boolean saving;
    private long existingTripId = -1;
    private String currencyCode = "IDR";

    private final ActivityResultLauncher<PickVisualMediaRequest> imagePicker = registerForActivityResult(
            new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri == null) return;
                try {
                    String newPath = LocalImageStorage.copy(this, uri, "product_images");
                    LocalImageStorage.delete(this, selectedImagePath);
                    selectedImagePath = newPath;
                    updateImagePreview();
                } catch (Exception exception) {
                    Toast.makeText(this, "Gambar produk gagal disalin", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_create_trip_add_products);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        imagePreview = findViewById(R.id.ivProductPreview);
        removeImage = findViewById(R.id.btnRemoveProductImage);
        productContainer = findViewById(R.id.containerProducts);
        finishButton = findViewById(R.id.btnFinish);
        selectImage = findViewById(R.id.btnSelectProductImage);
        String intentCurrency = getIntent().getStringExtra("currency_code");
        if (CurrencyUtils.isSupportedCurrency(intentCurrency)) currencyCode = intentCurrency;
        updatePriceLabel();
        if (getIntent().hasExtra(EXTRA_EXISTING_TRIP_ID)) {
            existingTripId = getIntent().getLongExtra(EXTRA_EXISTING_TRIP_ID, -1);
            SessionManager session = new SessionManager(this);
            TripModel trip = existingTripId > 0
                    ? new TripRepository(new DatabaseHelper(this)).getTripByIdForJastiper(existingTripId) : null;
            if (trip == null || !session.isLoggedIn() || !session.isJastiper()
                    || trip.getJastiperId() != session.getUserId()) {
                Toast.makeText(this, "Trip tidak ditemukan", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            currencyCode = trip.getCurrencyCode();
            updatePriceLabel();
        }
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { returnToTripForm(); }
        });
        try {
            products.addAll(readProducts(savedInstanceState == null
                    ? getIntent().getStringExtra(EXTRA_PRODUCTS)
                    : savedInstanceState.getString(STATE_PRODUCTS)));
        } catch (JSONException exception) {
            Toast.makeText(this, "Draft produk tidak dapat dibaca", Toast.LENGTH_SHORT).show();
        }
        selectedImagePath = savedInstanceState == null ? null : savedInstanceState.getString(STATE_SELECTED_IMAGE);
        renderProducts();
        updateImagePreview();

        findViewById(R.id.btnBack).setOnClickListener(view -> returnToTripForm());
        selectImage.setOnClickListener(view -> launchImagePicker());
        imagePreview.setOnClickListener(view -> launchImagePicker());
        removeImage.setOnClickListener(view -> {
            LocalImageStorage.delete(this, selectedImagePath);
            selectedImagePath = null;
            updateImagePreview();
        });
        findViewById(R.id.btnAddProduct).setOnClickListener(view -> addProduct());
        finishButton.setOnClickListener(view -> {
            if (existingTripId > 0) {
                if (products.isEmpty()) {
                    discardDraftImages();
                    finish();
                } else {
                    saveProductsToExistingTrip();
                }
                return;
            }
            if (products.isEmpty()) {
                new AlertDialog.Builder(this)
                        .setTitle("Buat Trip Tanpa Produk?")
                        .setMessage("Kamu belum menambahkan produk ke katalog trip ini. Apakah kamu tetap ingin membuat trip?")
                        .setNegativeButton("Kembali", null)
                        .setPositiveButton("Ya, Buat Trip", (dialog, which) -> createTrip())
                        .show();
            } else createTrip();
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putString(STATE_PRODUCTS, writeProducts());
        state.putString(STATE_SELECTED_IMAGE, selectedImagePath);
        super.onSaveInstanceState(state);
    }

    private void launchImagePicker() {
        imagePicker.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build());
    }

    private void addProduct() {
        EditText name = findViewById(R.id.etProductName);
        EditText price = findViewById(R.id.etProductPrice);
        EditText description = findViewById(R.id.etProductDescription);
        EditText stock = findViewById(R.id.etProductStock);
        String productName = name.getText().toString().trim();
        String priceText = price.getText().toString().trim();
        String stockText = stock.getText().toString().trim();
        if (productName.isEmpty()) { name.setError("Nama produk wajib diisi"); return; }
        if (priceText.isEmpty()) { price.setError("Harga wajib diisi"); return; }
        if (stockText.isEmpty()) { stock.setError("Stok wajib diisi"); return; }
        final int priceValue, stockValue;
        try {
            priceValue = Integer.parseInt(priceText);
            stockValue = Integer.parseInt(stockText);
        } catch (NumberFormatException exception) {
            price.setError("Harga atau stok tidak valid"); return;
        }
        if (priceValue <= 0) { price.setError("Harga harus lebih dari 0"); return; }
        if (stockValue < 0) { stock.setError("Stok minimal 0"); return; }
        if (selectedImagePath != null && !LocalImageStorage.file(this, selectedImagePath).isFile()) {
            Toast.makeText(this, "File gambar tidak tersedia, pilih ulang gambar", Toast.LENGTH_SHORT).show(); return;
        }
        products.add(new ProductModel(0, 0, productName, description.getText().toString().trim(),
                priceValue, stockValue, selectedImagePath, "ACTIVE"));
        selectedImagePath = null;
        name.setText(""); price.setText(""); description.setText(""); stock.setText("");
        updateImagePreview();
        renderProducts();
    }

    private void createTrip() {
        if (saving) return;
        saving = true;
        finishButton.setEnabled(false);
        Intent data = getIntent();
        SessionManager session = new SessionManager(this);
        if (!session.isLoggedIn() || !session.isJastiper() || session.getUserId() <= 0) {
            failSave("Sesi Jastiper tidak valid"); return;
        }
        String imagePath = data.getStringExtra("trip_image_path");
        String destination = data.getStringExtra("destination");
        String country = data.getStringExtra("country");
        String departure = data.getStringExtra("departure");
        String returning = data.getStringExtra("returning");
        String deadline = data.getStringExtra("deadline");
        int quota = data.getIntExtra("quota", 0);
        if (destination == null || destination.trim().isEmpty() || country == null || country.trim().isEmpty()
                || departure == null || returning == null || deadline == null || quota <= 0) {
            failSave("Informasi trip tidak lengkap"); return;
        }
        if (imagePath != null && !LocalImageStorage.file(this, imagePath).isFile()) {
            failSave("File gambar trip tidak tersedia"); return;
        }
        String currencyCode = data.getStringExtra("currency_code");
        int serviceFeeBps = data.getIntExtra("service_fee_bps", 1000);
        if (!CurrencyUtils.isSupportedCurrency(currencyCode) || serviceFeeBps < 0 || serviceFeeBps > 10000) {
            failSave("Mata uang atau fee trip tidak valid"); return;
        }
        TripModel trip = new TripModel(0, session.getUserId(), destination.trim(),
                country.trim(), data.getStringExtra("description"), departure, returning,
                deadline, quota, 0, "OPEN", imagePath, currencyCode, serviceFeeBps);
        long id = new TripRepository(new DatabaseHelper(this)).createTripWithProducts(trip, products);
        if (id < 0) {
            LocalImageStorage.delete(this, imagePath);
            getIntent().removeExtra("trip_image_path");
            failSave("Trip dan produk gagal disimpan; pilih ulang gambar trip jika ingin mencoba lagi");
            return;
        }
        saving = false;
        LocalImageStorage.delete(this, selectedImagePath);
        selectedImagePath = null;
        Intent home = new Intent(this, JastiperMainActivity.class);
        home.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(home);
        finish();
    }

    private void saveProductsToExistingTrip() {
        if (saving) return;
        saving = true;
        finishButton.setEnabled(false);
        SessionManager session = new SessionManager(this);
        TripModel trip = new TripRepository(new DatabaseHelper(this)).getTripByIdForJastiper(existingTripId);
        if (trip == null || !session.isLoggedIn() || !session.isJastiper()
                || trip.getJastiperId() != session.getUserId()) {
            failSave("Trip tidak ditemukan atau bukan milik akun ini");
            return;
        }
        for (ProductModel product : products) {
            if (product.getImagePath() != null && !LocalImageStorage.file(this, product.getImagePath()).isFile()) {
                failSave("File gambar produk tidak tersedia");
                return;
            }
        }
        boolean saved = new ProductRepository(new DatabaseHelper(this))
                .createProductsForTrip(existingTripId, products);
        if (!saved) {
            failSave("Produk gagal disimpan; draft tetap tersedia untuk dicoba lagi");
            return;
        }
        saving = false;
        LocalImageStorage.delete(this, selectedImagePath);
        selectedImagePath = null;
        finish();
    }

    private void failSave(String message) {
        saving = false;
        finishButton.setEnabled(true);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void returnToTripForm() {
        if (existingTripId > 0) {
            discardDraftImages();
            finish();
            return;
        }
        LocalImageStorage.delete(this, selectedImagePath);
        selectedImagePath = null;
        Intent result = new Intent();
        result.putExtra(EXTRA_PRODUCTS, writeProducts());
        setResult(RESULT_OK, result);
        finish();
    }

    private void discardDraftImages() {
        for (ProductModel product : products) LocalImageStorage.delete(this, product.getImagePath());
        LocalImageStorage.delete(this, selectedImagePath);
        selectedImagePath = null;
    }

    private void updateImagePreview() {
        File file = LocalImageStorage.file(this, selectedImagePath);
        boolean available = file != null && file.isFile();
        imagePreview.setImageURI(available ? Uri.fromFile(file) : null);
        imagePreview.setVisibility(available ? View.VISIBLE : View.GONE);
        removeImage.setVisibility(selectedImagePath == null ? View.GONE : View.VISIBLE);
        selectImage.setVisibility(selectedImagePath == null ? View.VISIBLE : View.GONE);
    }

    private void updatePriceLabel() {
        ((TextView) findViewById(R.id.tvProductPriceLabel)).setText("Harga (" + currencyCode + " — "
                + CurrencyUtils.getCurrencySymbol(currencyCode) + ")");
    }

    private void renderProducts() {
        productContainer.removeAllViews();
        for (ProductModel product : products) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackgroundResource(R.drawable.bg_rounded_18_white);
            row.setPadding(12, 10, 12, 10);
            ImageView image = new ImageView(this);
            image.setLayoutParams(new LinearLayout.LayoutParams(56, 56));
            image.setBackgroundResource(R.drawable.bg_rounded_12_soft_green);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            File file = LocalImageStorage.file(this, product.getImagePath());
            if (file != null && file.isFile()) image.setImageURI(Uri.fromFile(file));
            row.addView(image);
            TextView text = new TextView(this);
            String details = product.getProductName() + "\n"
                    + CurrencyUtils.formatPrice(product.getPrice(), currencyCode)
                    + " · Stok " + product.getStock();
            if (product.getDescription() != null && !product.getDescription().isEmpty()) details += "\n" + product.getDescription();
            text.setText(details);
            text.setTextColor(0xFF383D34);
            text.setTextSize(14);
            text.setPadding(12, 4, 4, 4);
            row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = 10;
            productContainer.addView(row, params);
        }
    }

    private String writeProducts() {
        JSONArray array = new JSONArray();
        for (ProductModel product : products) {
            JSONObject item = new JSONObject();
            try {
                item.put("name", product.getProductName());
                item.put("description", product.getDescription());
                item.put("price", product.getPrice());
                item.put("stock", product.getStock());
                item.put("imagePath", product.getImagePath());
            } catch (JSONException exception) {
                return "[]";
            }
            array.put(item);
        }
        return array.toString();
    }

    private List<ProductModel> readProducts(String json) throws JSONException {
        List<ProductModel> result = new ArrayList<>();
        if (json == null || json.isEmpty()) return result;
        JSONArray array = new JSONArray(json);
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.getJSONObject(i);
            result.add(new ProductModel(0, 0, item.getString("name"), item.optString("description", ""),
                    item.getInt("price"), item.getInt("stock"), item.isNull("imagePath") ? null : item.getString("imagePath"), "ACTIVE"));
        }
        return result;
    }
}
