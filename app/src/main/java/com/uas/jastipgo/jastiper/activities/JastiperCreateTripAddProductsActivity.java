package com.uas.jastipgo.jastiper.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.ProductModel;
import com.uas.jastipgo.repositories.ProductRepository;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.UUID;

public class JastiperCreateTripAddProductsActivity extends AppCompatActivity {
    private Uri selectedImage;
    private ImageView imagePreview;
    private TextView imagePrompt;
    private LinearLayout products;
    private ProductRepository productRepository;
    private long tripId;
    private int savedProductCount;

    private final ActivityResultLauncher<String> imagePicker = registerForActivityResult(
            new ActivityResultContracts.GetContent(), uri -> {
                selectedImage = uri;
                updateImagePreview();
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

        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        EditText name = findViewById(R.id.etProductName);
        EditText price = findViewById(R.id.etProductPrice);
        EditText description = findViewById(R.id.etProductDescription);
        EditText stock = findViewById(R.id.etProductStock);
        imagePreview = findViewById(R.id.ivProductPreview);
        imagePrompt = findViewById(R.id.tvProductImagePrompt);
        products = findViewById(R.id.containerProducts);
        tripId = getIntent().getLongExtra("EXTRA_TRIP_ID", -1);
        productRepository = new ProductRepository(new DatabaseHelper(this));
        if (tripId >= 0) {
            for (ProductModel product : productRepository.getProductsByTrip(tripId)) addProductRow(product);
        }

        findViewById(R.id.btnSelectProductImage).setOnClickListener(view -> imagePicker.launch("image/*"));
        findViewById(R.id.btnRemoveProductImage).setOnClickListener(view -> {
            selectedImage = null;
            updateImagePreview();
        });
        findViewById(R.id.btnAddProduct).setOnClickListener(view -> {
            String productName = name.getText().toString().trim();
            String priceText = price.getText().toString().trim();
            String stockText = stock.getText().toString().trim();
            if (productName.isEmpty()) { name.setError("Nama barang wajib diisi"); return; }
            if (priceText.isEmpty()) { price.setError("Harga wajib diisi"); return; }
            if (stockText.isEmpty()) { stock.setError("Stok wajib diisi"); return; }
            final int priceValue;
            final int stockValue;
            try {
                priceValue = Integer.parseInt(priceText);
                stockValue = Integer.parseInt(stockText);
            } catch (NumberFormatException exception) {
                price.setError("Harga atau stok tidak valid"); return;
            }
            if (priceValue < 0) { price.setError("Harga tidak boleh negatif"); return; }
            if (stockValue < 0) { stock.setError("Stok minimal 0"); return; }
            if (tripId < 0) { Toast.makeText(this, "Trip tidak valid", Toast.LENGTH_SHORT).show(); return; }

            String imagePath = null;
            File copiedImage = null;
            try {
                if (selectedImage != null) {
                    copiedImage = copyImage(selectedImage);
                    imagePath = "product_images/" + copiedImage.getName();
                }
                ProductModel product = new ProductModel(0, tripId, productName,
                        description.getText().toString().trim(), priceValue, stockValue, imagePath, "ACTIVE");
                long id = productRepository.createProduct(product);
                if (id == -1) {
                    if (copiedImage != null) copiedImage.delete();
                    Toast.makeText(this, "Gagal menyimpan produk", Toast.LENGTH_SHORT).show();
                    return;
                }
                product.setId(id);
                addProductRow(product);
                savedProductCount++;
                name.setText(""); price.setText(""); description.setText(""); stock.setText("");
                selectedImage = null;
                updateImagePreview();
            } catch (Exception exception) {
                if (copiedImage != null) copiedImage.delete();
                Toast.makeText(this, "Gagal menyimpan gambar produk", Toast.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.btnFinish).setOnClickListener(view -> {
            if (savedProductCount == 0 && products.getChildCount() == 0) {
                Toast.makeText(this, "Trip dapat dilanjutkan tanpa produk", Toast.LENGTH_SHORT).show();
            }
            Intent intent = new Intent(this, JastiperMainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private File copyImage(Uri uri) throws Exception {
        File directory = new File(getFilesDir(), "product_images");
        if (!directory.exists() && !directory.mkdirs()) throw new Exception("Tidak dapat membuat folder gambar");
        File destination = new File(directory, UUID.randomUUID() + ".img");
        try (InputStream input = getContentResolver().openInputStream(uri);
             FileOutputStream output = new FileOutputStream(destination)) {
            if (input == null) throw new Exception("Gambar tidak dapat dibuka");
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            output.flush();
            return destination;
        } catch (Exception exception) {
            destination.delete();
            throw exception;
        }
    }

    private void updateImagePreview() {
        imagePreview.setImageURI(selectedImage);
        imagePreview.setVisibility(selectedImage == null ? View.GONE : View.VISIBLE);
        imagePrompt.setText(selectedImage == null ? "Pilih gambar produk" : "Gambar dipilih · ketuk untuk mengganti");
        findViewById(R.id.btnRemoveProductImage).setVisibility(selectedImage == null ? View.GONE : View.VISIBLE);
    }

    private void addProductRow(ProductModel product) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setBackgroundResource(R.drawable.bg_rounded_18_white);
        row.setPadding(12, 10, 12, 10);
        if (product.getImagePath() != null) {
            ImageView image = new ImageView(this);
            image.setLayoutParams(new LinearLayout.LayoutParams(56, 56));
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setImageURI(Uri.fromFile(new File(getFilesDir(), product.getImagePath())));
            row.addView(image);
        }
        TextView text = new TextView(this);
        text.setText(product.getProductName() + "\nRp " + NumberFormat.getIntegerInstance(new Locale("id", "ID")).format(product.getPrice())
                + " · Stok " + product.getStock());
        text.setTextColor(0xFF383D34);
        text.setTextSize(14);
        text.setPadding(12, 4, 4, 4);
        row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = 10;
        products.addView(row, params);
    }
}
