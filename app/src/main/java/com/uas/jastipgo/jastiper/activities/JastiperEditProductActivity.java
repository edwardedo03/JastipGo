package com.uas.jastipgo.jastiper.activities;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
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
import com.uas.jastipgo.models.ProductModel;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.repositories.ProductRepository;
import com.uas.jastipgo.repositories.TripRepository;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.SessionManager;

import java.io.File;

public class JastiperEditProductActivity extends AppCompatActivity {
    private EditText name, price, description, stock;
    private ImageView imagePreview;
    private TextView removeImage, selectImage;
    private ProductRepository productRepository;
    private ProductModel original;
    private String imagePath;
    private String replacementPath;

    private final ActivityResultLauncher<PickVisualMediaRequest> imagePicker = registerForActivityResult(
            new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri == null) return;
                try {
                    String newPath = LocalImageStorage.copy(this, uri, "product_images");
                    LocalImageStorage.delete(this, replacementPath);
                    replacementPath = newPath;
                    imagePath = newPath;
                    updateImage();
                } catch (Exception exception) {
                    Toast.makeText(this, "Gambar produk gagal disalin", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_edit_product);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        long productId = getIntent().getLongExtra(JastiperTripDetailActivity.EXTRA_PRODUCT_ID, -1);
        long tripId = getIntent().getLongExtra(JastiperTripDetailActivity.EXTRA_TRIP_ID, -1);
        DatabaseHelper helper = new DatabaseHelper(this);
        productRepository = new ProductRepository(helper);
        original = productRepository.getProductById(productId);
        TripModel trip = new TripRepository(helper).getTripByIdForJastiper(tripId);
        SessionManager session = new SessionManager(this);
        if (original == null || trip == null || original.getTripId() != tripId
                || !session.isLoggedIn() || !session.isJastiper()
                || trip.getJastiperId() != session.getUserId()) {
            Toast.makeText(this, "Produk tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        name = findViewById(R.id.etProductName);
        String currencyCode = trip.getCurrencyCode();
        ((TextView) findViewById(R.id.tvProductPriceLabel)).setText("Harga (" + currencyCode + " — "
                + CurrencyUtils.getCurrencySymbol(currencyCode) + ")");
        price = findViewById(R.id.etProductPrice);
        description = findViewById(R.id.etProductDescription);
        stock = findViewById(R.id.etProductStock);
        imagePreview = findViewById(R.id.ivProductPreview);
        removeImage = findViewById(R.id.btnRemoveProductImage);
        selectImage = findViewById(R.id.btnSelectProductImage);
        name.setText(original.getProductName());
        price.setText(String.valueOf(original.getPrice()));
        description.setText(original.getDescription());
        stock.setText(String.valueOf(original.getStock()));
        imagePath = original.getImagePath();
        updateImage();
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        selectImage.setOnClickListener(view -> imagePicker.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build()));
        imagePreview.setOnClickListener(view -> selectImage.performClick());
        removeImage.setOnClickListener(view -> {
            LocalImageStorage.delete(this, replacementPath);
            replacementPath = null;
            imagePath = null;
            updateImage();
        });
        findViewById(R.id.btnSaveProduct).setOnClickListener(view -> saveChanges());
    }

    private void saveChanges() {
        String productName = name.getText().toString().trim();
        String priceText = price.getText().toString().trim();
        String stockText = stock.getText().toString().trim();
        if (productName.isEmpty()) { name.setError("Nama produk wajib diisi"); return; }
        if (priceText.isEmpty()) { price.setError("Harga wajib diisi"); return; }
        if (stockText.isEmpty()) { stock.setError("Stok wajib diisi"); return; }
        int priceValue, stockValue;
        try {
            priceValue = Integer.parseInt(priceText);
            stockValue = Integer.parseInt(stockText);
        } catch (NumberFormatException exception) {
            price.setError("Harga atau stok tidak valid"); return;
        }
        if (priceValue <= 0) { price.setError("Harga harus lebih dari 0"); return; }
        if (stockValue < 0) { stock.setError("Stok tidak boleh negatif"); return; }
        if (replacementPath != null && !LocalImageStorage.file(this, replacementPath).isFile()) {
            Toast.makeText(this, "Gambar produk tidak tersedia", Toast.LENGTH_SHORT).show(); return;
        }
        ProductModel updated = new ProductModel(original.getId(), original.getTripId(), productName,
                description.getText().toString().trim(), priceValue, stockValue, imagePath, original.getStatus());
        if (productRepository.updateProduct(updated) <= 0) {
            LocalImageStorage.delete(this, replacementPath);
            replacementPath = null;
            imagePath = original.getImagePath();
            updateImage();
            Toast.makeText(this, "Produk gagal diperbarui", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!java.util.Objects.equals(original.getImagePath(), imagePath)) {
            LocalImageStorage.delete(this, original.getImagePath());
        }
        replacementPath = null;
        setResult(RESULT_OK);
        finish();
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
