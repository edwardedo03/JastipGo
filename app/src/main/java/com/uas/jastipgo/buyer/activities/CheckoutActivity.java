package com.uas.jastipgo.buyer.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.AddressModel;
import com.uas.jastipgo.models.CartItemModel;
import com.uas.jastipgo.models.CartProductModel;
import com.uas.jastipgo.models.CartStoreModel;
import com.uas.jastipgo.models.CourierModel;
import com.uas.jastipgo.models.ExchangeRateModel;
import com.uas.jastipgo.models.UserModel;
import com.uas.jastipgo.models.WishlistModel;
import com.uas.jastipgo.models.WishlistOfferModel;
import com.uas.jastipgo.repositories.AddressRepository;
import com.uas.jastipgo.repositories.CartRepository;
import com.uas.jastipgo.repositories.ExchangeRateRepository;
import com.uas.jastipgo.repositories.UserRepository;
import com.uas.jastipgo.repositories.OrderRepository;
import com.uas.jastipgo.repositories.WishlistOfferRepository;
import com.uas.jastipgo.repositories.WishlistRepository;
import com.uas.jastipgo.utils.CurrencyUtils;
import com.uas.jastipgo.utils.CheckoutCostCalculator;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.utils.SessionManager;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CheckoutActivity extends AppCompatActivity {
    public static final String EXTRA_WISHLIST_OFFER_ID = "checkout_wishlist_offer_id";
    private final ExchangeRateRepository exchangeRateRepository = new ExchangeRateRepository();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<CourierModel> courierList = new ArrayList<>();
    private final List<CheckoutTrip> checkoutTrips = new ArrayList<>();
    private List<AddressModel> addresses = new ArrayList<>();
    private CheckBox checkBox;
    private CartRepository cartRepository;
    private AddressRepository addressRepository;
    private UserRepository userRepository;
    private OrderRepository orderRepository;
    private SessionManager session;
    private UserModel user;
    private LinearLayout containerCouriers;
    private LinearLayout containerOrderItems;
    private int selectedCourierPosition = -1;
    private long selectedAddressId = -1;
    private boolean selectedProfileAddress;
    private boolean calculationValid;
    private int checkoutLoadVersion;
    private long wishlistOfferId = -1;
    private long existingWishlistOrderId = -1;
    private WishlistOfferModel acceptedWishlistOffer;
    private WishlistModel acceptedWishlist;
    private boolean submittingWishlistOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_checkout);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        DatabaseHelper helper = new DatabaseHelper(this);
        wishlistOfferId = getIntent().getLongExtra(EXTRA_WISHLIST_OFFER_ID, -1);
        cartRepository = new CartRepository(helper);
        addressRepository = new AddressRepository(helper);
        userRepository = new UserRepository(helper);
        orderRepository = new OrderRepository(helper);
        session = new SessionManager(this);
        if (savedInstanceState != null) {
            selectedAddressId = savedInstanceState.getLong("selected_address_id", -1);
            selectedProfileAddress = savedInstanceState.getBoolean("selected_profile_address", false);
            selectedCourierPosition = savedInstanceState.getInt("selected_courier", -1);
        }

        checkBox = findViewById(R.id.checkBox);
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        findViewById(R.id.textView112).setOnClickListener(view -> showAddressPicker());
        findViewById(R.id.btnEditProfileFromCheckout).setOnClickListener(view ->
                startActivity(new Intent(this, EditProfileActivity.class)));
        findViewById(R.id.textView145).setOnClickListener(view -> continueToPayment());
        containerCouriers = findViewById(R.id.containerCouriers);
        containerOrderItems = findViewById(R.id.containerOrderItems);
        courierList.add(new CourierModel("JNE REG", "2 - 3", "18.000"));
        courierList.add(new CourierModel("J&T Express", "1 - 2", "20.000"));
        courierList.add(new CourierModel("SiCepat HALU", "3 - 4", "15.000"));
        if (selectedCourierPosition < 0 || selectedCourierPosition >= courierList.size()) selectedCourierPosition = 0;
        renderCouriers();
        if (wishlistOfferId > 0) {
            findViewById(R.id.cardCourierOptions).setVisibility(View.GONE);
            ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Checkout Wishlist");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCheckout();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putLong("selected_address_id", selectedAddressId);
        outState.putBoolean("selected_profile_address", selectedProfileAddress);
        outState.putInt("selected_courier", selectedCourierPosition);
        super.onSaveInstanceState(outState);
    }

    private void loadCheckout() {
        if (orderRepository != null) orderRepository.expirePendingOrders();
        int loadVersion = ++checkoutLoadVersion;
        user = session.isLoggedIn() && session.isBuyer() ? userRepository.getUserById(session.getUserId()) : null;
        addresses = user == null ? new ArrayList<>() : addressRepository.getAddressesByBuyerId(user.getId());
        chooseInitialAddressIfNeeded();
        renderSelectedAddress();

        if (wishlistOfferId > 0) {
            loadWishlistOfferCheckout();
            return;
        }

        List<CartItemModel> items = user == null ? new ArrayList<>() : cartRepository.getCartItems(user.getId());
        checkoutTrips.clear();
        Map<Long, List<CartItemModel>> grouped = new LinkedHashMap<>();
        for (CartItemModel item : items) grouped.computeIfAbsent(item.getTripId(), key -> new ArrayList<>()).add(item);
        for (Map.Entry<Long, List<CartItemModel>> entry : grouped.entrySet()) {
            List<CartItemModel> tripItems = entry.getValue();
            CartItemModel first = tripItems.get(0);
            List<CartProductModel> products = new ArrayList<>();
            for (CartItemModel item : tripItems) {
                products.add(new CartProductModel(item.getCartItemId(), item.getProductId(), item.getProductName(),
                        item.getProductDescription(), item.getProductImagePath(), item.getProductPrice(),
                        item.getQuantity(), item.getProductStock(), item.getCurrencyCode()));
            }
            String info = first.getTripDestination() + ", " + first.getTripCountry();
            CartStoreModel store = new CartStoreModel(info, "", products, first.getCurrencyCode(), first.getServiceFeeBps());
            if ("IDR".equalsIgnoreCase(first.getCurrencyCode())) {
                store.setExchangeRate(BigDecimal.ONE);
            }
            checkoutTrips.add(new CheckoutTrip(entry.getKey(), first.getJastiperName(), first.getTripDestination(),
                    first.getTripCountry(), first.getJastiperId(), first.getTripDeadline(), tripItems, store));
        }
        renderOrderItems();
        updateCosts();
        loadExchangeRates(loadVersion);
    }

    private void loadWishlistOfferCheckout() {
        checkoutTrips.clear();
        existingWishlistOrderId = -1;
        acceptedWishlistOffer = null;
        acceptedWishlist = null;
        if (user == null) { renderUnavailableWishlistOffer("Sesi Buyer tidak valid."); return; }
        acceptedWishlistOffer = new WishlistOfferRepository(this).getOfferById(wishlistOfferId, user.getId(), true);
        if (acceptedWishlistOffer == null || !"ACCEPTED".equals(acceptedWishlistOffer.getStatus())) {
            renderUnavailableWishlistOffer("Checkout hanya tersedia untuk penawaran yang diterima."); return;
        }
        acceptedWishlist = new WishlistRepository(this).getWishlistById(acceptedWishlistOffer.getWishlistId(), user.getId());
        if (acceptedWishlist == null || !"COMPLETED".equals(acceptedWishlist.getStatus())) {
            renderUnavailableWishlistOffer("Wishlist tidak lagi memenuhi syarat untuk checkout."); return;
        }
        existingWishlistOrderId = orderRepository.getParentOrderForWishlistOffer(wishlistOfferId, user.getId());
        renderWishlistOfferCheckout();
    }

    private void renderUnavailableWishlistOffer(String message) {
        calculationValid = false;
        containerOrderItems.removeAllViews();
        TextView unavailable = new TextView(this); unavailable.setText(message); unavailable.setTextColor(0xFF786F72);
        unavailable.setPadding(0, 12, 0, 12); containerOrderItems.addView(unavailable);
        ((TextView) findViewById(R.id.textView115)).setText("0");
        setSummary(R.id.textView133, null); setSummary(R.id.textViewServiceFee, null); setSummary(R.id.textView131, null);
        setSummary(R.id.textView135, null); setSummary(R.id.textView136, null); setSummary(R.id.textView138, null);
        TextView button=findViewById(R.id.textView145);button.setText("Checkout tidak tersedia");button.setAlpha(0.55f);
        button.setEnabled(false);
    }

    private void renderWishlistOfferCheckout() {
        WishlistOfferModel offer=acceptedWishlistOffer;
        containerOrderItems.removeAllViews();
        View card=LayoutInflater.from(this).inflate(R.layout.checkout_trip_group_layout,containerOrderItems,false);
        ((TextView)card.findViewById(R.id.checkoutTripTitle)).setText(acceptedWishlist.getTitle());
        ((TextView)card.findViewById(R.id.checkoutTripJastiper)).setText("Jastiper: "+offer.getJastiperName());
        ((TextView)card.findViewById(R.id.checkoutTripCourier)).setText("Kurs snapshot "+offer.getCurrencyCode()+" → IDR: "+offer.getExchangeRate());
        View item=LayoutInflater.from(this).inflate(R.layout.checkout_item_layout,(LinearLayout)card.findViewById(R.id.checkoutTripProducts),false);
        ImageView image=item.findViewById(R.id.imageOrderItem);
        java.io.File imageFile=LocalImageStorage.file(this,offer.getImagePath());
        if(imageFile==null||!imageFile.isFile())imageFile=LocalImageStorage.file(this,acceptedWishlist.getImagePath());
        if(imageFile!=null&&imageFile.isFile())image.setImageURI(Uri.fromFile(imageFile));
        image.setContentDescription("Foto "+acceptedWishlist.getTitle());
        ((TextView)item.findViewById(R.id.textOrderItemName)).setText(acceptedWishlist.getTitle());
        ((TextView)item.findViewById(R.id.textOrderItemPrice)).setText("Harga disepakati: "+CurrencyUtils.formatPrice(offer.getProductPriceOriginal(),offer.getCurrencyCode()));
        TextView description=item.findViewById(R.id.textOrderItemDescription);
        if(acceptedWishlist.getDescription()!=null&&!acceptedWishlist.getDescription().trim().isEmpty()){
            description.setText(acceptedWishlist.getDescription());description.setVisibility(View.VISIBLE);
        }
        ((TextView)item.findViewById(R.id.textOrderItemQuantity)).setText("Jumlah: 1");
        ((TextView)item.findViewById(R.id.textOrderItemTotal)).setText("Produk IDR: "+CurrencyUtils.formatPrice(offer.getProductPriceIdr(),"IDR"));
        ((LinearLayout)card.findViewById(R.id.checkoutTripProducts)).addView(item);containerOrderItems.addView(card);
        ((TextView)findViewById(R.id.textView115)).setText("1");
        long downPayment=CheckoutCostCalculator.calculate(offer.getOfferedPrice(),0,0).getDownPayment();
        setAmount(card,R.id.checkoutTripSubtotal,offer.getProductPriceIdr());
        setAmount(card,R.id.checkoutTripServiceFee,offer.getServiceFee());
        setAmount(card,R.id.checkoutTripShipping,0L);
        setAmount(card,R.id.checkoutTripTotal,offer.getOfferedPrice());
        setAmount(card,R.id.checkoutTripDp,downPayment);
        setSummary(R.id.textView133,offer.getProductPriceIdr());setSummary(R.id.textViewServiceFee,offer.getServiceFee());
        setSummary(R.id.textView131,0L);setSummary(R.id.textView135,offer.getOfferedPrice());
        setSummary(R.id.textView136,downPayment);setSummary(R.id.textView138,offer.getOfferedPrice()-downPayment);
        calculationValid=offer.getOfferedPrice()>0;
        TextView button=findViewById(R.id.textView145);
        button.setText(existingWishlistOrderId>0?"Lihat Pesanan":calculationValid?"Checkout | "+CurrencyUtils.formatPrice(downPayment,"IDR"):"Checkout tidak tersedia");
        button.setAlpha(calculationValid?1f:0.55f);
        button.setEnabled(calculationValid||existingWishlistOrderId>0);
    }

    private void chooseInitialAddressIfNeeded() {
        if (user == null) return;
        if (selectedProfileAddress && hasProfileAddress()) return;
        for (AddressModel address : addresses) {
            if (address.getAddressId() == selectedAddressId) return;
        }
        selectedAddressId = -1;
        selectedProfileAddress = false;
        for (AddressModel address : addresses) {
            if (address.isDefault()) {
                selectedAddressId = address.getAddressId();
                return;
            }
        }
        selectedProfileAddress = hasProfileAddress();
    }

    private boolean hasProfileAddress() {
        return user != null && user.getAddress() != null && !user.getAddress().trim().isEmpty();
    }

    private AddressModel selectedExtraAddress() {
        if (user == null || selectedProfileAddress) return null;
        for (AddressModel address : addresses) {
            if (address.getAddressId() == selectedAddressId && address.getBuyerId() == user.getId()) return address;
        }
        return null;
    }

    private void renderSelectedAddress() {
        TextView name = findViewById(R.id.tvNamaPenerima);
        TextView phone = findViewById(R.id.textView113);
        TextView addressText = findViewById(R.id.tvAlamatLengkap);
        TextView label = findViewById(R.id.tvAddressLabel);
        AddressModel extra = selectedExtraAddress();
        if (selectedProfileAddress && hasProfileAddress()) {
            name.setText(valueOrDash(user.getFullName()));
            addressText.setText(user.getAddress().trim());
            label.setText("Alamat Profil");
        } else if (extra != null) {
            name.setText(valueOrDash(extra.getRecipientName()));
            addressText.setText(extra.getAddress());
            label.setText(extra.getLabel() + (extra.isDefault() ? " · Default" : ""));
        } else {
            name.setText("Pilih alamat pengiriman");
            addressText.setText("Belum ada alamat. Tambahkan alamat untuk melanjutkan.");
            label.setText("Alamat belum dipilih");
        }
        phone.setText(user == null ? "Nomor telepon tidak tersedia" : valueOrDash(user.getPhone()));
        TextView note = findViewById(R.id.tvCheckoutNotice);
        if (user == null) note.setText("Sesi buyer tidak valid. Silakan masuk kembali.");
        else if (user.getPhone() == null || user.getPhone().trim().isEmpty()) note.setText("Lengkapi nomor telepon melalui profil sebelum melanjutkan.");
        else note.setText("");
        boolean missingPhone = user != null && (user.getPhone() == null || user.getPhone().trim().isEmpty());
        findViewById(R.id.btnEditProfileFromCheckout).setVisibility(missingPhone ? View.VISIBLE : View.GONE);
    }

    private void showAddressPicker() {
        if (user == null) {
            Toast.makeText(this, "Sesi buyer tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }
        List<String> labels = new ArrayList<>();
        List<Long> ids = new ArrayList<>();
        if (hasProfileAddress()) {
            labels.add("Alamat Profil\n" + user.getAddress());
            ids.add(-1L);
        }
        for (AddressModel address : addresses) {
            labels.add(address.getLabel() + (address.isDefault() ? " (Default)" : "") + "\n"
                    + address.getRecipientName() + " · " + address.getAddress());
            ids.add(address.getAddressId());
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Pilih alamat pengiriman")
                .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                    if (ids.get(which) == -1) {
                        selectedProfileAddress = true;
                        selectedAddressId = -1;
                    } else {
                        selectedProfileAddress = false;
                        selectedAddressId = ids.get(which);
                    }
                    renderSelectedAddress();
                })
                .setPositiveButton("Tambah alamat", (dialog, which) -> showAddressForm(null));
        if (!addresses.isEmpty()) builder.setNeutralButton("Kelola alamat", (dialog, which) -> showAddressManager());
        builder.setNegativeButton("Tutup", null).show();
    }

    private void showAddressForm(AddressModel existing) {
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        fields.setPadding(padding, padding / 2, padding, 0);
        EditText label = addressInput("Label alamat (Rumah, Kos, Kantor)", existing == null ? "" : existing.getLabel(), false);
        EditText recipient = addressInput("Nama penerima", existing == null ? "" : existing.getRecipientName(), false);
        EditText address = addressInput("Detail alamat lengkap", existing == null ? "" : existing.getAddress(), true);
        fields.addView(label);
        fields.addView(recipient);
        fields.addView(address);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Tambah alamat" : "Ubah alamat")
                .setView(fields)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String labelValue = label.getText().toString().trim();
            String recipientValue = recipient.getText().toString().trim();
            String addressValue = address.getText().toString().trim();
            if (labelValue.isEmpty() || recipientValue.isEmpty() || addressValue.isEmpty()) {
                Toast.makeText(this, "Label, nama penerima, dan alamat wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }
            AddressModel model = new AddressModel(existing == null ? 0 : existing.getAddressId(), user.getId(),
                    labelValue, recipientValue, addressValue, existing != null && existing.isDefault(),
                    existing == null ? null : existing.getCreatedAt());
            long newAddressId = existing == null ? addressRepository.addAddress(model) : -1;
            boolean saved = existing == null ? newAddressId > 0 : addressRepository.updateAddress(model) == 1;
            if (!saved) {
                Toast.makeText(this, "Alamat gagal disimpan", Toast.LENGTH_SHORT).show();
                return;
            }
            if (existing == null) selectedAddressId = newAddressId;
            selectedProfileAddress = false;
            if (existing != null) selectedAddressId = existing.getAddressId();
            dialog.dismiss();
            loadCheckout();
            Toast.makeText(this, existing == null ? "Alamat berhasil disimpan" : "Alamat berhasil diperbarui", Toast.LENGTH_SHORT).show();
        }));
        dialog.show();
    }

    private EditText addressInput(String hint, String value, boolean multiline) {
        EditText input = new EditText(this);
        input.setSingleLine(!multiline);
        input.setHint(hint);
        input.setText(value);
        input.setInputType(multiline
                ? android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                : android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        if (multiline) {
            input.setMinLines(3);
            input.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        }
        return input;
    }

    private void showAddressManager() {
        String[] labels = new String[addresses.size()];
        for (int i = 0; i < addresses.size(); i++) labels[i] = addresses.get(i).getLabel() + " · " + addresses.get(i).getRecipientName();
        new AlertDialog.Builder(this).setTitle("Kelola alamat")
                .setItems(labels, (dialog, which) -> showAddressActions(addresses.get(which)))
                .setNegativeButton("Tutup", null).show();
    }

    private void showAddressActions(AddressModel address) {
        new AlertDialog.Builder(this).setTitle(address.getLabel())
                .setItems(new String[]{"Pilih alamat", "Ubah alamat", "Hapus alamat"}, (dialog, which) -> {
                    if (which == 0) {
                        selectedAddressId = address.getAddressId();
                        selectedProfileAddress = false;
                        renderSelectedAddress();
                    } else if (which == 1) {
                        AddressModel owned = addressRepository.getAddressById(address.getAddressId(), user.getId());
                        if (owned != null) showAddressForm(owned);
                    } else {
                        new AlertDialog.Builder(this).setTitle("Hapus alamat?")
                                .setMessage("Alamat ini akan dihapus dari daftar alamat tersimpan.")
                                .setNegativeButton("Batal", null)
                                .setPositiveButton("Hapus", (confirm, button) -> {
                                    if (addressRepository.deleteAddress(address.getAddressId(), user.getId())) {
                                        if (selectedAddressId == address.getAddressId()) selectedAddressId = -1;
                                        loadCheckout();
                                        Toast.makeText(this, "Alamat berhasil dihapus", Toast.LENGTH_SHORT).show();
                                    } else Toast.makeText(this, "Alamat gagal dihapus", Toast.LENGTH_SHORT).show();
                                }).show();
                    }
                }).show();
    }

    private void renderCouriers() {
        containerCouriers.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < courierList.size(); i++) {
            int position = i;
            CourierModel courier = courierList.get(i);
            boolean selected = selectedCourierPosition == i;
            View row = inflater.inflate(selected ? R.layout.selected_courier_layout : R.layout.unselected_courier_layout,
                    containerCouriers, false);
            ((TextView) row.findViewById(R.id.textView121)).setText(courier.getName());
            ((TextView) row.findViewById(R.id.textView123)).setText(courier.getEstimation());
            ((TextView) row.findViewById(R.id.textView120)).setText(courier.getPrice());
            row.setOnClickListener(view -> {
                selectedCourierPosition = position;
                renderCouriers();
                updateCosts();
            });
            containerCouriers.addView(row);
        }
    }

    private void renderOrderItems() {
        containerOrderItems.removeAllViews();
        long totalQuantity = 0;
        LayoutInflater inflater = LayoutInflater.from(this);
        for (CheckoutTrip trip : checkoutTrips) {
            View card = inflater.inflate(R.layout.checkout_trip_group_layout, containerOrderItems, false);
            ((TextView) card.findViewById(R.id.checkoutTripTitle)).setText(trip.destination + ", " + trip.country);
            ((TextView) card.findViewById(R.id.checkoutTripJastiper)).setText("Jastiper: " + trip.jastiperName);
            card.setTag(trip);
            LinearLayout products = card.findViewById(R.id.checkoutTripProducts);
            for (CartProductModel product : trip.store.getProducts()) {
                View item = inflater.inflate(R.layout.checkout_item_layout, products, false);
                ImageView image = item.findViewById(R.id.imageOrderItem);
                java.io.File imageFile = LocalImageStorage.file(this, product.getImagePath());
                if (imageFile != null && imageFile.isFile()) image.setImageURI(Uri.fromFile(imageFile));
                image.setContentDescription("Foto " + product.getName());
                ((TextView) item.findViewById(R.id.textOrderItemName)).setText(product.getName());
                ((TextView) item.findViewById(R.id.textOrderItemPrice)).setText("Harga: "
                        + formatProductAmount(product.getPrice(), product.getCurrencyCode()));
                ((TextView) item.findViewById(R.id.textOrderItemQuantity)).setText("Jumlah: " + product.getQuantity());
                ((TextView) item.findViewById(R.id.textOrderItemTotal)).setText("Subtotal: "
                        + formatProductAmount(product.getSubtotal(), product.getCurrencyCode()));
                products.addView(item);
                totalQuantity = Math.addExact(totalQuantity, product.getQuantity());
            }
            containerOrderItems.addView(card);
        }
        if (checkoutTrips.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Keranjang kosong. Tambahkan produk sebelum checkout.");
            empty.setTextColor(0xFF786F72);
            empty.setPadding(0, 12, 0, 12);
            containerOrderItems.addView(empty);
        }
        ((TextView) findViewById(R.id.textView115)).setText(String.valueOf(totalQuantity));
    }

    private void loadExchangeRates(int loadVersion) {
        Set<String> currencies = new LinkedHashSet<>();
        for (CheckoutTrip trip : checkoutTrips) {
            String code = trip.store.getCurrencyCode();
            if (!CurrencyUtils.isSupportedCurrency(code)) {
                trip.rateFailed = true;
            } else if (!"IDR".equalsIgnoreCase(code)) currencies.add(code);
            else trip.exchangeRateDate = java.time.LocalDate.now().toString();
        }
        updateCosts();
        if (currencies.isEmpty()) return;
        executor.execute(() -> {
            Map<String, ExchangeRateModel> rates = new LinkedHashMap<>();
            Set<String> failed = new LinkedHashSet<>();
            for (String currency : currencies) {
                try {
                    ExchangeRateModel rate = exchangeRateRepository.getRate(currency, "IDR");
                    rates.put(currency, rate);
                } catch (Exception exception) {
                    failed.add(currency);
                }
            }
            mainHandler.post(() -> {
                if (isFinishing() || isDestroyed() || loadVersion != checkoutLoadVersion) return;
                for (CheckoutTrip trip : checkoutTrips) {
                    String currency = trip.store.getCurrencyCode();
                    if (rates.containsKey(currency)) {
                        ExchangeRateModel model = rates.get(currency);
                        trip.store.setExchangeRate(model.getRate());
                        trip.exchangeRateDate = model.getDate();
                    }
                    else if (failed.contains(currency)) trip.store.setRateFailed();
                    trip.rateFailed = !CurrencyUtils.isSupportedCurrency(currency) || failed.contains(currency);
                }
                updateCosts();
            });
        });
    }

    private void updateCosts() {
        long subtotal = 0;
        long serviceFee = 0;
        long shipping = 0;
        long total = 0;
        long downPayment = 0;
        boolean valid = !checkoutTrips.isEmpty() && selectedCourierPosition >= 0 && selectedCourierPosition < courierList.size();
        long shippingPerTrip = valid ? courierPrice(courierList.get(selectedCourierPosition)) : 0;
        for (CheckoutTrip trip : checkoutTrips) {
            try {
                validateTrip(trip);
                trip.cost = CheckoutCostCalculator.calculate(trip.store.getConvertedSubtotal(),
                        trip.store.getServiceFeeBps(), shippingPerTrip);
                subtotal = Math.addExact(subtotal, trip.cost.getSubtotal());
                serviceFee = Math.addExact(serviceFee, trip.cost.getServiceFee());
                shipping = Math.addExact(shipping, trip.cost.getShippingFee());
                total = Math.addExact(total, trip.cost.getTotal());
                downPayment = Math.addExact(downPayment, trip.cost.getDownPayment());
            } catch (RuntimeException exception) {
                trip.rateFailed = true;
                trip.cost = null;
                valid = false;
            }
        }
        for (int i = 0; i < containerOrderItems.getChildCount(); i++) {
            View card = containerOrderItems.getChildAt(i);
            if (!(card.getTag() instanceof CheckoutTrip)) continue;
            CheckoutTrip trip = (CheckoutTrip) card.getTag();
            boolean tripValid = trip.cost != null;
            ((TextView) card.findViewById(R.id.checkoutTripCourier)).setText("Kurir: "
                    + (selectedCourierPosition < 0 ? "Belum dipilih" : courierList.get(selectedCourierPosition).getName()));
            setAmount(card, R.id.checkoutTripSubtotal, tripValid ? trip.cost.getSubtotal() : null);
            setAmount(card, R.id.checkoutTripServiceFee, tripValid ? trip.cost.getServiceFee() : null);
            setAmount(card, R.id.checkoutTripShipping, tripValid ? trip.cost.getShippingFee() : null);
            setAmount(card, R.id.checkoutTripTotal, tripValid ? trip.cost.getTotal() : null);
            setAmount(card, R.id.checkoutTripDp, tripValid ? trip.cost.getDownPayment() : null);
        }
        calculationValid = valid;
        setSummary(R.id.textView133, valid ? subtotal : null);
        setSummary(R.id.textViewServiceFee, valid ? serviceFee : null);
        setSummary(R.id.textView131, valid ? shipping : null);
        setSummary(R.id.textView135, valid ? total : null);
        setSummary(R.id.textView136, valid ? downPayment : null);
        setSummary(R.id.textView138, valid ? total - downPayment : null);
        TextView continueButton = findViewById(R.id.textView145);
        continueButton.setText(valid ? "Checkout | " + CurrencyUtils.formatPrice(downPayment, "IDR") : "Checkout | Periksa data");
        continueButton.setAlpha(valid ? 1f : 0.55f);
    }

    private void validateTrip(CheckoutTrip trip) {
        if (trip.rateFailed || trip.store.getExchangeRate() == null || trip.store.getServiceFeeBps() < 0
                || trip.store.getServiceFeeBps() > 10000 || trip.store.getProducts().isEmpty()) {
            throw new IllegalStateException("Data biaya trip tidak valid");
        }
        for (CartProductModel product : trip.store.getProducts()) {
            if (product.getPrice() < 0 || product.getQuantity() <= 0 || product.getQuantity() > product.getStock()
                    || !CurrencyUtils.isSupportedCurrency(product.getCurrencyCode())) {
                throw new IllegalArgumentException("Data produk tidak valid");
            }
        }
    }

    private long courierPrice(CourierModel courier) {
        return Long.parseLong(courier.getPrice().replace(".", "").replace(",", ""));
    }

    private void setAmount(View parent, int id, Long value) {
        String label = id == R.id.checkoutTripSubtotal ? "Subtotal produk: "
                : id == R.id.checkoutTripServiceFee ? "Service fee: "
                : id == R.id.checkoutTripShipping ? "Shipping fee: "
                : id == R.id.checkoutTripTotal ? "Total order: " : "DP 50%: ";
        ((TextView) parent.findViewById(id)).setText(label
                + (value == null ? "-" : CurrencyUtils.formatPrice(value, "IDR")));
    }

    private String formatProductAmount(long amount, String currencyCode) {
        return CurrencyUtils.isSupportedCurrency(currencyCode)
                ? CurrencyUtils.formatPrice(amount, currencyCode)
                : amount + " " + valueOrDash(currencyCode);
    }

    private void setSummary(int id, Long value) {
        ((TextView) findViewById(id)).setText(value == null ? "-"
                : java.text.NumberFormat.getIntegerInstance(new Locale("id", "ID")).format(value));
    }

    private void continueToPayment() {
        if (wishlistOfferId > 0) { continueWishlistOfferToPayment(); return; }
        if (checkoutTrips.isEmpty()) {
            showValidation("Keranjang kosong. Tambahkan produk sebelum melanjutkan.");
            return;
        }
        if (selectedExtraAddress() == null && !(selectedProfileAddress && hasProfileAddress())) {
            showValidation("Pilih atau tambahkan alamat pengiriman terlebih dahulu.");
            return;
        }
        if (user == null || user.getPhone() == null || user.getPhone().trim().isEmpty()) {
            showValidation("Lengkapi nomor telepon melalui profil sebelum melanjutkan.");
            return;
        }
        if (selectedCourierPosition < 0 || selectedCourierPosition >= courierList.size()) {
            showValidation("Pilih kurir sebelum melanjutkan.");
            return;
        }
        if (!calculationValid) {
            showValidation("Data harga atau kurs belum valid. Periksa keranjang dan coba lagi.");
            return;
        }
        if (!checkBox.isChecked()) {
            showValidation("Setujui ketentuan DP terlebih dahulu");
            return;
        }
        if (!session.isLoggedIn() || !session.isBuyer() || session.getUserId() != user.getId()) {
            showValidation("Sesi buyer tidak valid. Silakan masuk kembali.");
            return;
        }
        try {
            List<OrderRepository.SubOrderDraft> drafts = new ArrayList<>();
            String address = selectedProfileAddress ? user.getAddress() : selectedExtraAddress().getAddress();
            for (CheckoutTrip trip : checkoutTrips) {
                if (trip.cost == null || trip.store.getExchangeRate() == null || trip.exchangeRateDate == null) {
                    throw new IllegalStateException("Kurs salah satu trip belum valid.");
                }
                drafts.add(new OrderRepository.SubOrderDraft(trip.tripId, trip.jastiperId, address,
                        trip.store.getCurrencyCode(), trip.store.getExchangeRate(), trip.exchangeRateDate,
                        trip.store.getSubtotal(), trip.store.getServiceFeeBps(), trip.jastipDeadline,
                        trip.cost, trip.items));
            }
            String number = "JG-" + new java.text.SimpleDateFormat("yyMMddHHmmss", Locale.US)
                    .format(new java.util.Date()) + "-" + java.util.UUID.randomUUID().toString().substring(0, 4).toUpperCase(Locale.US);
            OrderRepository.CreateResult result = orderRepository.createParentOrder(user.getId(), number, address, drafts);
            if (!result.isSuccess()) {
                showValidation(result.error);
                return;
            }
            Intent intent = new Intent(this, PaymentActivity.class);
            intent.putExtra(PaymentActivity.EXTRA_PARENT_ORDER_ID, result.orderId);
            startActivity(intent);
        } catch (ArithmeticException exception) {
            showValidation("Total biaya terlalu besar untuk diproses.");
        } catch (RuntimeException exception) {
            showValidation(exception.getMessage() == null ? "Checkout gagal. Periksa kembali data Checkout." : exception.getMessage());
        }
    }

    private void continueWishlistOfferToPayment() {
        if (existingWishlistOrderId > 0) { openExistingWishlistOrder(); return; }
        if (submittingWishlistOrder) return;
        if (!calculationValid || acceptedWishlistOffer == null) { showValidation("Penawaran tidak lagi dapat diproses."); return; }
        if (selectedExtraAddress() == null && !(selectedProfileAddress && hasProfileAddress())) {
            showValidation("Pilih atau tambahkan alamat pengiriman terlebih dahulu."); return;
        }
        if (user == null || user.getPhone() == null || user.getPhone().trim().isEmpty()) {
            showValidation("Lengkapi nomor telepon melalui profil sebelum melanjutkan."); return;
        }
        if (!checkBox.isChecked()) { showValidation("Setujui ketentuan DP terlebih dahulu."); return; }
        if (!session.isLoggedIn() || !session.isBuyer() || session.getUserId() != user.getId()) {
            showValidation("Sesi Buyer tidak valid. Silakan masuk kembali."); return;
        }
        submittingWishlistOrder = true;
        findViewById(R.id.textView145).setEnabled(false);
        String address=selectedProfileAddress?user.getAddress():selectedExtraAddress().getAddress();
        String number="JG-"+new java.text.SimpleDateFormat("yyMMddHHmmss",Locale.US).format(new java.util.Date())+
                "-"+java.util.UUID.randomUUID().toString().substring(0,4).toUpperCase(Locale.US);
        OrderRepository.CreateResult result=orderRepository.createWishlistOrder(user.getId(),wishlistOfferId,number,address);
        if (!result.isSuccess()) {
            submittingWishlistOrder=false;findViewById(R.id.textView145).setEnabled(true);showValidation(result.error);return;
        }
        if (result.alreadyExists) {
            existingWishlistOrderId=result.orderId;openExistingWishlistOrder();return;
        }
        Intent payment=new Intent(this,PaymentActivity.class);payment.putExtra(PaymentActivity.EXTRA_PARENT_ORDER_ID,result.orderId);startActivity(payment);
    }

    private void openExistingWishlistOrder() {
        Intent detail=new Intent(this,OrderDetailActivity.class);
        detail.putExtra(OrderDetailActivity.EXTRA_PARENT_ORDER_ID,existingWishlistOrderId);startActivity(detail);
    }

    private void showValidation(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private String valueOrDash(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value.trim();
    }

    @Override
    protected void onDestroy() {
        ++checkoutLoadVersion;
        executor.shutdownNow();
        super.onDestroy();
    }

    private static final class CheckoutTrip {
        final long tripId;
        final String jastiperName;
        final String destination;
        final String country;
        final long jastiperId;
        final String jastipDeadline;
        final List<CartItemModel> items;
        final CartStoreModel store;
        String exchangeRateDate;
        CheckoutCostCalculator.TripCost cost;
        boolean rateFailed;

        CheckoutTrip(long tripId, String jastiperName, String destination, String country, long jastiperId,
                     String jastipDeadline, List<CartItemModel> items, CartStoreModel store) {
            this.tripId = tripId;
            this.jastiperName = jastiperName;
            this.destination = destination;
            this.country = country;
            this.jastiperId = jastiperId;
            this.jastipDeadline = jastipDeadline;
            this.items = items;
            this.store = store;
        }
    }
}
