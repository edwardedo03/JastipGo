package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.ExchangeRateModel;
import com.uas.jastipgo.models.ProductModel;
import com.uas.jastipgo.models.UserModel;
import com.uas.jastipgo.repositories.CartRepository;
import com.uas.jastipgo.repositories.ExchangeRateRepository;
import com.uas.jastipgo.repositories.ProductRepository;
import com.uas.jastipgo.repositories.TripRepository;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.repositories.UserRepository;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.SessionManager;

import java.io.File;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProductDetailActivity extends AppCompatActivity {
    private ProductModel product;
    private SessionManager session;

    UserModel jastiper;
    private int quantity = 1;
    private TextView quantityView;

    private TripModel trip;
    private ExchangeRateModel exchangeRate;

    private final ExchangeRateRepository exchangeRateRepository = new ExchangeRateRepository();

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private boolean isRateLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_product_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        session = new SessionManager(this);
        long productId = getIntent().getLongExtra("product_id", -1);
        product = new ProductRepository(new DatabaseHelper(this)).getProductById(productId);

        if (product == null) {
            Toast.makeText(this, "Produk tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        trip = new TripRepository(new DatabaseHelper(this)).getTripByIdForJastiper(product.getTripId());

        if (trip == null || !CurrencyUtils.isSupportedCurrency(trip.getCurrencyCode())) {
            Toast.makeText(this, "Mata uang produk tidak tersedia", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        long jastiperId = trip.getJastiperId();

        jastiper = new UserRepository(new DatabaseHelper(this)).getUserById(jastiperId);

        ((TextView) findViewById(R.id.textView81)).setText(product.getProductName());
        ((TextView) findViewById(R.id.textView91)).setText(NumberFormat.getIntegerInstance(new Locale("id", "ID")).format(product.getPrice()));
        ((TextView) findViewById(R.id.textView90)).setText(CurrencyUtils.getCurrencySymbol(trip.getCurrencyCode()));
        ((TextView) findViewById(R.id.textView85)).setText(product.getDescription() == null ? "" : product.getDescription());
        ((TextView) findViewById(R.id.tvProductStock)).setText("Stok tersedia: " + product.getStock());
        ((TextView) findViewById(R.id.tvJastiperName)).setText(jastiper.getFullName());
        ((TextView) findViewById(R.id.tvJastiperJoin)).setText(getJastiperJoinedYear(jastiper.getCreatedAt()));
        ((TextView) findViewById(R.id.tvFeePercentage)).setText("Fee Jastip (" + CurrencyUtils.formatPercentage(trip.getServiceFeeBps()) + ")");

        ImageView productImage = findViewById(R.id.imageView22);

        File image = LocalImageStorage.file(this, product.getImagePath());

        if (image != null && image.isFile()) productImage.setImageURI(Uri.fromFile(image));
        else productImage.setImageResource(R.drawable.ic_launcher_background);

        quantityView = findViewById(R.id.textView105);
        quantity = product.getStock() > 0 ? 1 : 0;

        updateQuantityView();

        findViewById(R.id.tvMinus).setOnClickListener(v -> {
            if (quantity > 1) quantity--;
            updateQuantityView();
            updatePriceBreakdown();
        });

        findViewById(R.id.tvPlus).setOnClickListener(v -> {
            if (quantity < product.getStock()) quantity++;
            else
                Toast.makeText(this, "Jumlah sudah mencapai stok tersedia", Toast.LENGTH_SHORT).show();
            updateQuantityView();
            updatePriceBreakdown();
        });

        findViewById(R.id.imageView18).setOnClickListener(v -> finish());
        findViewById(R.id.imageView20).setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
        findViewById(R.id.btnReqBarang).setOnClickListener(v -> addToCart(true));
        findViewById(R.id.textView79).setOnClickListener(v -> addToCart(true));

        loadExchangeRate();
    }

    private String getJastiperJoinedYear(String date) {
        if (date != null && date.length() >= 4) {
            String year = date.substring(0, 4);
            return year;
        }
        return "-";
    }

    private void updateQuantityView() {
        quantityView.setText(String.valueOf(quantity));
    }

    private void loadExchangeRate() {
        String currencyCode = trip.getCurrencyCode();

        // Jika mata uang sudah IDR, tidak perlu request API.
        if ("IDR".equalsIgnoreCase(currencyCode)) {
            exchangeRate = new ExchangeRateModel(LocalDate.now().toString(), "IDR", "IDR", BigDecimal.ONE);

            updateRateInformation();
            updatePriceBreakdown();
            return;
        }

        if (isRateLoading) return;

        isRateLoading = true;

        TextView rateValue = findViewById(R.id.textView99);

        rateValue.setText("Memuat...");
        findViewById(R.id.tvConvertedPrice).setContentDescription("Kurs sedang dimuat");

        findViewById(R.id.tvConvertedPrice).setVisibility(android.view.View.VISIBLE);
        ((TextView) findViewById(R.id.tvConvertedPrice)).setText("-");
        ((TextView) findViewById(R.id.tvFeeJastip)).setText("-");
        ((TextView) findViewById(R.id.tvTotalPrice)).setText("-");

        executor.execute(() -> {
            try {
                ExchangeRateModel result = exchangeRateRepository.getRate(currencyCode, "IDR");

                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) return;

                    exchangeRate = result;
                    isRateLoading = false;

                    updateRateInformation();
                    updatePriceBreakdown();
                });

            } catch (Exception exception) {
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) return;

                    isRateLoading = false;
                    exchangeRate = null;

                    rateValue.setText("Gagal");

                    ((TextView) findViewById(R.id.tvConvertedPrice)).setText("-");
                    ((TextView) findViewById(R.id.tvFeeJastip)).setText("-");
                    ((TextView) findViewById(R.id.tvTotalPrice)).setText("-");
                });
            }
        });
    }

    private void updateRateInformation() {
        if (exchangeRate == null) return;

        TextView rateValue = findViewById(R.id.textView99);

        if ("IDR".equalsIgnoreCase(trip.getCurrencyCode())) {
            rateValue.setText("1 IDR = Rp 1");
            return;
        }

        DecimalFormat formatter = new DecimalFormat("#,##0.####");

        String originalPrice = CurrencyUtils.formatPrice(product.getPrice(), trip.getCurrencyCode());

        rateValue.setText(originalPrice + " × Rp" + formatter.format(exchangeRate.getRate()));
    }

    private String formatRateDate(String date) {
        try {
            return LocalDate.parse(date).format(DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("id", "ID")));
        } catch (DateTimeParseException exception) {
            return date;
        }
    }

    private void updatePriceBreakdown() {
        TextView storePrice = findViewById(R.id.tvOriginalPrice);
        TextView convertedPrice = findViewById(R.id.tvConvertedPrice);
        TextView serviceFee = findViewById(R.id.tvFeeJastip);
        TextView totalPrice = findViewById(R.id.tvTotalPrice);

        if (quantity <= 0) {
            storePrice.setText("-");
            convertedPrice.setText("-");
            serviceFee.setText("-");
            totalPrice.setText("-");
            return;
        }

        long originalSubtotal;

        try {
            originalSubtotal = Math.multiplyExact(product.getPrice(), (long) quantity);
        } catch (ArithmeticException exception) {
            storePrice.setText("-");
            convertedPrice.setText("-");
            serviceFee.setText("-");
            totalPrice.setText("-");
            return;
        }

        storePrice.setText(CurrencyUtils.formatPrice(originalSubtotal, trip.getCurrencyCode()));

        // Jangan menghitung harga IDR sebelum kurs berhasil diperoleh.
        if (exchangeRate == null) {
            convertedPrice.setText("-");
            serviceFee.setText("-");
            totalPrice.setText("-");
            return;
        }

        try {
            long convertedSubtotal = CurrencyUtils.convertToIdr(originalSubtotal, exchangeRate.getRate());

            long fee = CurrencyUtils.calculateServiceFeeIdr(convertedSubtotal, trip.getServiceFeeBps());

            long total = Math.addExact(convertedSubtotal, fee);

            convertedPrice.setText(CurrencyUtils.formatPrice(convertedSubtotal, "IDR"));

            serviceFee.setText(CurrencyUtils.formatPrice(fee, "IDR"));

            totalPrice.setText(CurrencyUtils.formatPrice(total, "IDR"));

        } catch (ArithmeticException | IllegalArgumentException exception) {
            convertedPrice.setText("-");
            serviceFee.setText("-");
            totalPrice.setText("-");
        }
    }

    private void addToCart(boolean openCart) {
        if (!session.isLoggedIn() || !session.isBuyer()) {
            Toast.makeText(this, "Login sebagai buyer untuk menggunakan keranjang", Toast.LENGTH_SHORT).show();
            return;
        }
        if (quantity <= 0) {
            Toast.makeText(this, "Stok produk sedang habis", Toast.LENGTH_SHORT).show();
            return;
        }
        CartRepository.AddResult result = new CartRepository(new DatabaseHelper(this)).addToCart(session.getUserId(), product.getId(), quantity);
        if (result != CartRepository.AddResult.ADDED) {
            String message;
            switch (result) {
                case INVALID_QUANTITY:
                    message = "Jumlah produk tidak valid";
                    break;
                case INSUFFICIENT_STOCK:
                    message = "Stok tidak mencukupi";
                    break;
                case PRODUCT_UNAVAILABLE:
                    message = "Produk tidak tersedia atau trip sudah ditutup";
                    break;
                default:
                    message = "Produk gagal ditambahkan. Coba lagi.";
            }
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
        if (openCart) startActivity(new Intent(this, CartActivity.class));
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
