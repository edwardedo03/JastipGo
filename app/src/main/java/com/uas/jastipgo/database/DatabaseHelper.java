package com.uas.jastipgo.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;

import com.uas.jastipgo.utils.CurrencyUtils;

public class DatabaseHelper extends SQLiteOpenHelper {

    // =========================
    // DATABASE CONFIGURATION
    // =========================

    private static final String DATABASE_NAME = "jastipgo.db";
    private static final int DATABASE_VERSION = 7;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // =========================
    // DATABASE CONFIGURATION
    // =========================

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);

        // Aktifkan foreign key constraint
        db.setForeignKeyConstraintsEnabled(true);
    }

    // =========================
    // CREATE DATABASE TABLES
    // =========================

    @Override
    public void onCreate(SQLiteDatabase db) {

        // 1. USERS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.UserEntry.TABLE_NAME + " (" +
                        DatabaseContract.UserEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.UserEntry.COLUMN_FULL_NAME + " TEXT NOT NULL, " +
                        DatabaseContract.UserEntry.COLUMN_USERNAME + " TEXT NOT NULL UNIQUE, " +
                        DatabaseContract.UserEntry.COLUMN_EMAIL + " TEXT NOT NULL UNIQUE, " +
                        DatabaseContract.UserEntry.COLUMN_PASSWORD_HASH + " TEXT NOT NULL, " +
                        DatabaseContract.UserEntry.COLUMN_PHONE + " TEXT, " +
                        DatabaseContract.UserEntry.COLUMN_ADDRESS + " TEXT, " +
                        DatabaseContract.UserEntry.COLUMN_ROLE + " TEXT NOT NULL " +
                        "CHECK (" + DatabaseContract.UserEntry.COLUMN_ROLE +
                        " IN ('BUYER', 'JASTIPER')), " +
                        DatabaseContract.UserEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, " +
                        DatabaseContract.UserEntry.COLUMN_UPDATED_AT + " TEXT NOT NULL" +
                        ")"
        );

        // 2. TRIPS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.TripEntry.TABLE_NAME + " (" +
                        DatabaseContract.TripEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.TripEntry.COLUMN_JASTIPER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.TripEntry.COLUMN_DESTINATION + " TEXT NOT NULL, " +
                        DatabaseContract.TripEntry.COLUMN_COUNTRY + " TEXT NOT NULL, " +
                        DatabaseContract.TripEntry.COLUMN_DESCRIPTION + " TEXT, " +
                        DatabaseContract.TripEntry.COLUMN_IMAGE_PATH + " TEXT, " +
                        DatabaseContract.TripEntry.COLUMN_CURRENCY_CODE + " TEXT NOT NULL DEFAULT 'IDR', " +
                        DatabaseContract.TripEntry.COLUMN_SERVICE_FEE_BPS + " INTEGER NOT NULL DEFAULT 1000, " +
                        DatabaseContract.TripEntry.COLUMN_DEPARTURE_DATE + " TEXT NOT NULL, " +
                        DatabaseContract.TripEntry.COLUMN_RETURN_DATE + " TEXT NOT NULL, " +
                        DatabaseContract.TripEntry.COLUMN_JASTIP_DEADLINE + " TEXT NOT NULL, " +
                        DatabaseContract.TripEntry.COLUMN_QUOTA_TOTAL + " INTEGER NOT NULL " +
                        "CHECK (" + DatabaseContract.TripEntry.COLUMN_QUOTA_TOTAL + " > 0), " +
                        DatabaseContract.TripEntry.COLUMN_QUOTA_FILLED + " INTEGER NOT NULL DEFAULT 0 " +
                        "CHECK (" + DatabaseContract.TripEntry.COLUMN_QUOTA_FILLED + " >= 0), " +
                        DatabaseContract.TripEntry.COLUMN_STATUS + " TEXT NOT NULL DEFAULT 'OPEN' " +
                        "CHECK (" + DatabaseContract.TripEntry.COLUMN_STATUS +
                        " IN ('OPEN', 'CLOSED', 'CANCELLED')), " +
                        DatabaseContract.TripEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, " +
                        DatabaseContract.TripEntry.COLUMN_UPDATED_AT + " TEXT NOT NULL, " +

                        "FOREIGN KEY (" + DatabaseContract.TripEntry.COLUMN_JASTIPER_ID + ") " +
                        "REFERENCES " + DatabaseContract.UserEntry.TABLE_NAME +
                        "(" + DatabaseContract.UserEntry._ID + ") ON DELETE RESTRICT" +
                        ")"
        );

        // 3. PRODUCTS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.ProductEntry.TABLE_NAME + " (" +
                        DatabaseContract.ProductEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.ProductEntry.COLUMN_TRIP_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.ProductEntry.COLUMN_PRODUCT_NAME + " TEXT NOT NULL, " +
                        DatabaseContract.ProductEntry.COLUMN_DESCRIPTION + " TEXT, " +
                        DatabaseContract.ProductEntry.COLUMN_PRICE + " INTEGER NOT NULL " +
                        "CHECK (" + DatabaseContract.ProductEntry.COLUMN_PRICE + " >= 0), " +
                        DatabaseContract.ProductEntry.COLUMN_STOCK + " INTEGER NOT NULL DEFAULT 0 " +
                        "CHECK (" + DatabaseContract.ProductEntry.COLUMN_STOCK + " >= 0), " +
                        DatabaseContract.ProductEntry.COLUMN_IMAGE_PATH + " TEXT, " +
                        DatabaseContract.ProductEntry.COLUMN_STATUS + " TEXT NOT NULL DEFAULT 'ACTIVE' " +
                        "CHECK (" + DatabaseContract.ProductEntry.COLUMN_STATUS +
                        " IN ('ACTIVE', 'INACTIVE')), " +
                        DatabaseContract.ProductEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, " +
                        DatabaseContract.ProductEntry.COLUMN_UPDATED_AT + " TEXT NOT NULL, " +

                        "FOREIGN KEY (" + DatabaseContract.ProductEntry.COLUMN_TRIP_ID + ") " +
                        "REFERENCES " + DatabaseContract.TripEntry.TABLE_NAME +
                        "(" + DatabaseContract.TripEntry._ID + ") ON DELETE RESTRICT" +
                        ")"
        );

        // 4. CARTS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.CartEntry.TABLE_NAME + " (" +
                        DatabaseContract.CartEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.CartEntry.COLUMN_BUYER_ID + " INTEGER NOT NULL UNIQUE, " +
                        DatabaseContract.CartEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, " +
                        DatabaseContract.CartEntry.COLUMN_UPDATED_AT + " TEXT NOT NULL, " +

                        "FOREIGN KEY (" + DatabaseContract.CartEntry.COLUMN_BUYER_ID + ") " +
                        "REFERENCES " + DatabaseContract.UserEntry.TABLE_NAME +
                        "(" + DatabaseContract.UserEntry._ID + ") ON DELETE RESTRICT" +
                        ")"
        );

        // 5. CART ITEMS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.CartItemEntry.TABLE_NAME + " (" +
                        DatabaseContract.CartItemEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.CartItemEntry.COLUMN_CART_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.CartItemEntry.COLUMN_PRODUCT_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.CartItemEntry.COLUMN_QUANTITY + " INTEGER NOT NULL " +
                        "CHECK (" + DatabaseContract.CartItemEntry.COLUMN_QUANTITY + " > 0), " +
                        DatabaseContract.CartItemEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, " +

                        "UNIQUE (" +
                        DatabaseContract.CartItemEntry.COLUMN_CART_ID + ", " +
                        DatabaseContract.CartItemEntry.COLUMN_PRODUCT_ID +
                        "), " +

                        "FOREIGN KEY (" + DatabaseContract.CartItemEntry.COLUMN_CART_ID + ") " +
                        "REFERENCES " + DatabaseContract.CartEntry.TABLE_NAME +
                        "(" + DatabaseContract.CartEntry._ID + ") ON DELETE CASCADE, " +

                        "FOREIGN KEY (" + DatabaseContract.CartItemEntry.COLUMN_PRODUCT_ID + ") " +
                        "REFERENCES " + DatabaseContract.ProductEntry.TABLE_NAME +
                        "(" + DatabaseContract.ProductEntry._ID + ") ON DELETE RESTRICT" +
                        ")"
        );

        createWishlistsTable(db, DatabaseContract.WishlistEntry.TABLE_NAME);
        createWishlistOffersTable(db, DatabaseContract.WishlistOfferEntry.TABLE_NAME,
                DatabaseContract.WishlistEntry.TABLE_NAME);

        // 8. BUYER REQUESTS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.BuyerRequestEntry.TABLE_NAME + " (" +
                        DatabaseContract.BuyerRequestEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.BuyerRequestEntry.COLUMN_BUYER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.BuyerRequestEntry.COLUMN_TARGET_JASTIPER_ID + " INTEGER, " +
                        DatabaseContract.BuyerRequestEntry.COLUMN_PRODUCT_NAME + " TEXT NOT NULL, " +
                        DatabaseContract.BuyerRequestEntry.COLUMN_DESCRIPTION + " TEXT, " +
                        DatabaseContract.BuyerRequestEntry.COLUMN_COUNTRY + " TEXT NOT NULL, " +
                        DatabaseContract.BuyerRequestEntry.COLUMN_BUDGET + " INTEGER " +
                        "CHECK (" + DatabaseContract.BuyerRequestEntry.COLUMN_BUDGET + " IS NULL OR " +
                        DatabaseContract.BuyerRequestEntry.COLUMN_BUDGET + " >= 0), " +
                        DatabaseContract.BuyerRequestEntry.COLUMN_IMAGE_PATH + " TEXT, " +
                        DatabaseContract.BuyerRequestEntry.COLUMN_STATUS + " TEXT NOT NULL DEFAULT 'OPEN' " +
                        "CHECK (" + DatabaseContract.BuyerRequestEntry.COLUMN_STATUS +
                        " IN ('OPEN', 'CLOSED')), " +
                        DatabaseContract.BuyerRequestEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, " +
                        DatabaseContract.BuyerRequestEntry.COLUMN_UPDATED_AT + " TEXT NOT NULL, " +

                        "FOREIGN KEY (" + DatabaseContract.BuyerRequestEntry.COLUMN_BUYER_ID + ") " +
                        "REFERENCES " + DatabaseContract.UserEntry.TABLE_NAME +
                        "(" + DatabaseContract.UserEntry._ID + ") ON DELETE RESTRICT, " +

                        "FOREIGN KEY (" + DatabaseContract.BuyerRequestEntry.COLUMN_TARGET_JASTIPER_ID + ") " +
                        "REFERENCES " + DatabaseContract.UserEntry.TABLE_NAME +
                        "(" + DatabaseContract.UserEntry._ID + ") ON DELETE RESTRICT" +
                        ")"
        );

        // 9. BUYER REQUEST RESPONSES
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.BuyerRequestResponseEntry.TABLE_NAME + " (" +
                        DatabaseContract.BuyerRequestResponseEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.BuyerRequestResponseEntry.COLUMN_REQUEST_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.BuyerRequestResponseEntry.COLUMN_JASTIPER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.BuyerRequestResponseEntry.COLUMN_OFFERED_PRICE + " INTEGER " +
                        "CHECK (" + DatabaseContract.BuyerRequestResponseEntry.COLUMN_OFFERED_PRICE +
                        " IS NULL OR " +
                        DatabaseContract.BuyerRequestResponseEntry.COLUMN_OFFERED_PRICE + " >= 0), " +
                        DatabaseContract.BuyerRequestResponseEntry.COLUMN_MESSAGE + " TEXT, " +
                        DatabaseContract.BuyerRequestResponseEntry.COLUMN_STATUS + " TEXT NOT NULL DEFAULT 'PENDING' " +
                        "CHECK (" + DatabaseContract.BuyerRequestResponseEntry.COLUMN_STATUS +
                        " IN ('PENDING', 'ACCEPTED', 'REJECTED')), " +
                        DatabaseContract.BuyerRequestResponseEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, " +
                        DatabaseContract.BuyerRequestResponseEntry.COLUMN_UPDATED_AT + " TEXT NOT NULL, " +

                        "UNIQUE (" +
                        DatabaseContract.BuyerRequestResponseEntry.COLUMN_REQUEST_ID + ", " +
                        DatabaseContract.BuyerRequestResponseEntry.COLUMN_JASTIPER_ID +
                        "), " +

                        "FOREIGN KEY (" + DatabaseContract.BuyerRequestResponseEntry.COLUMN_REQUEST_ID + ") " +
                        "REFERENCES " + DatabaseContract.BuyerRequestEntry.TABLE_NAME +
                        "(" + DatabaseContract.BuyerRequestEntry._ID + ") ON DELETE RESTRICT, " +

                        "FOREIGN KEY (" + DatabaseContract.BuyerRequestResponseEntry.COLUMN_JASTIPER_ID + ") " +
                        "REFERENCES " + DatabaseContract.UserEntry.TABLE_NAME +
                        "(" + DatabaseContract.UserEntry._ID + ") ON DELETE RESTRICT" +
                        ")"
        );

        createParentOrdersTable(db);

        // 10. SUB-ORDERS (keeps the legacy orders table name for compatibility)
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.OrderEntry.TABLE_NAME + " (" +
                        DatabaseContract.OrderEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.OrderEntry.COLUMN_PARENT_ORDER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.OrderEntry.COLUMN_ORDER_NUMBER + " TEXT NOT NULL UNIQUE, " +
                        DatabaseContract.OrderEntry.COLUMN_BUYER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.OrderEntry.COLUMN_JASTIPER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.OrderEntry.COLUMN_TRIP_ID + " INTEGER, " +
                        DatabaseContract.OrderEntry.COLUMN_SOURCE_TYPE + " TEXT NOT NULL DEFAULT 'TRIP' " +
                        "CHECK (" + DatabaseContract.OrderEntry.COLUMN_SOURCE_TYPE + " IN ('TRIP', 'WISHLIST')), " +
                        DatabaseContract.OrderEntry.COLUMN_WISHLIST_ID + " INTEGER, " +
                        DatabaseContract.OrderEntry.COLUMN_WISHLIST_OFFER_ID + " INTEGER UNIQUE, " +
                        DatabaseContract.OrderEntry.COLUMN_SHIPPING_ADDRESS + " TEXT NOT NULL, " +
                        DatabaseContract.OrderEntry.COLUMN_SUBTOTAL + " INTEGER NOT NULL CHECK (" +
                        DatabaseContract.OrderEntry.COLUMN_SUBTOTAL + " >= 0), " +
                        DatabaseContract.OrderEntry.COLUMN_SERVICE_FEE + " INTEGER NOT NULL DEFAULT 0 CHECK (" +
                        DatabaseContract.OrderEntry.COLUMN_SERVICE_FEE + " >= 0), " +
                        DatabaseContract.OrderEntry.COLUMN_SHIPPING_FEE + " INTEGER NOT NULL DEFAULT 0 CHECK (" +
                        DatabaseContract.OrderEntry.COLUMN_SHIPPING_FEE + " >= 0), " +
                        DatabaseContract.OrderEntry.COLUMN_TOTAL_AMOUNT + " INTEGER NOT NULL CHECK (" +
                        DatabaseContract.OrderEntry.COLUMN_TOTAL_AMOUNT + " >= 0), " +
                        DatabaseContract.OrderEntry.COLUMN_DP_AMOUNT + " INTEGER NOT NULL CHECK (" +
                        DatabaseContract.OrderEntry.COLUMN_DP_AMOUNT + " >= 0), " +
                        DatabaseContract.OrderEntry.COLUMN_REMAINING_AMOUNT + " INTEGER NOT NULL CHECK (" +
                        DatabaseContract.OrderEntry.COLUMN_REMAINING_AMOUNT + " >= 0), " +
                        DatabaseContract.OrderEntry.COLUMN_STATUS + " TEXT NOT NULL DEFAULT 'WAITING_DP', " +
                        DatabaseContract.OrderEntry.COLUMN_CURRENCY_CODE + " TEXT NOT NULL DEFAULT 'IDR', " +
                        DatabaseContract.OrderEntry.COLUMN_EXCHANGE_RATE + " TEXT, " +
                        DatabaseContract.OrderEntry.COLUMN_EXCHANGE_RATE_DATE + " TEXT, " +
                        DatabaseContract.OrderEntry.COLUMN_ORIGINAL_SUBTOTAL + " INTEGER NOT NULL DEFAULT 0, " +
                        DatabaseContract.OrderEntry.COLUMN_CONVERTED_SUBTOTAL + " INTEGER NOT NULL DEFAULT 0, " +
                        DatabaseContract.OrderEntry.COLUMN_SERVICE_FEE_BPS + " INTEGER NOT NULL DEFAULT 1000, " +
                        DatabaseContract.OrderEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, " +
                        DatabaseContract.OrderEntry.COLUMN_UPDATED_AT + " TEXT NOT NULL, " +
                        "CHECK ((" + DatabaseContract.OrderEntry.COLUMN_SOURCE_TYPE + " = 'TRIP' AND "
                        + DatabaseContract.OrderEntry.COLUMN_TRIP_ID + " IS NOT NULL AND "
                        + DatabaseContract.OrderEntry.COLUMN_WISHLIST_ID + " IS NULL AND "
                        + DatabaseContract.OrderEntry.COLUMN_WISHLIST_OFFER_ID + " IS NULL) OR ("
                        + DatabaseContract.OrderEntry.COLUMN_SOURCE_TYPE + " = 'WISHLIST' AND "
                        + DatabaseContract.OrderEntry.COLUMN_TRIP_ID + " IS NULL AND "
                        + DatabaseContract.OrderEntry.COLUMN_WISHLIST_ID + " IS NOT NULL AND "
                        + DatabaseContract.OrderEntry.COLUMN_WISHLIST_OFFER_ID + " IS NOT NULL)), " +

                        "FOREIGN KEY (" + DatabaseContract.OrderEntry.COLUMN_BUYER_ID + ") " +
                        "REFERENCES " + DatabaseContract.UserEntry.TABLE_NAME +
                        "(" + DatabaseContract.UserEntry._ID + ") ON DELETE RESTRICT, " +

                        "FOREIGN KEY (" + DatabaseContract.OrderEntry.COLUMN_JASTIPER_ID + ") " +
                        "REFERENCES " + DatabaseContract.UserEntry.TABLE_NAME +
                        "(" + DatabaseContract.UserEntry._ID + ") ON DELETE RESTRICT, " +

                        "FOREIGN KEY (" + DatabaseContract.OrderEntry.COLUMN_TRIP_ID + ") " +
                        "REFERENCES " + DatabaseContract.TripEntry.TABLE_NAME +
                        "(" + DatabaseContract.TripEntry._ID + ") ON DELETE RESTRICT, " +
                        "FOREIGN KEY (" + DatabaseContract.OrderEntry.COLUMN_WISHLIST_ID + ") " +
                        "REFERENCES " + DatabaseContract.WishlistEntry.TABLE_NAME + "(" + DatabaseContract.WishlistEntry._ID + ") ON DELETE RESTRICT, " +
                        "FOREIGN KEY (" + DatabaseContract.OrderEntry.COLUMN_WISHLIST_OFFER_ID + ") " +
                        "REFERENCES " + DatabaseContract.WishlistOfferEntry.TABLE_NAME + "(" + DatabaseContract.WishlistOfferEntry._ID + ") ON DELETE RESTRICT, " +
                        "FOREIGN KEY (" + DatabaseContract.OrderEntry.COLUMN_PARENT_ORDER_ID + ") " +
                        "REFERENCES " + DatabaseContract.ParentOrderEntry.TABLE_NAME +
                        "(" + DatabaseContract.ParentOrderEntry._ID + ") ON DELETE RESTRICT" +
                        ")"
        );

        // 11. ORDER ITEMS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.OrderItemEntry.TABLE_NAME + " (" +
                        DatabaseContract.OrderItemEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.OrderItemEntry.COLUMN_SUB_ORDER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.OrderItemEntry.COLUMN_PRODUCT_ID + " INTEGER, " +
                        DatabaseContract.OrderItemEntry.COLUMN_PRODUCT_NAME + " TEXT NOT NULL, " +
                        DatabaseContract.OrderItemEntry.COLUMN_UNIT_PRICE + " INTEGER NOT NULL CHECK (" +
                        DatabaseContract.OrderItemEntry.COLUMN_UNIT_PRICE + " >= 0), " +
                        DatabaseContract.OrderItemEntry.COLUMN_QUANTITY + " INTEGER NOT NULL CHECK (" +
                        DatabaseContract.OrderItemEntry.COLUMN_QUANTITY + " > 0), " +
                        DatabaseContract.OrderItemEntry.COLUMN_SUBTOTAL + " INTEGER NOT NULL CHECK (" +
                        DatabaseContract.OrderItemEntry.COLUMN_SUBTOTAL + " >= 0), " +
                        DatabaseContract.OrderItemEntry.COLUMN_ORIGINAL_UNIT_PRICE + " INTEGER NOT NULL DEFAULT 0, " +
                        DatabaseContract.OrderItemEntry.COLUMN_CONVERTED_UNIT_PRICE + " INTEGER NOT NULL DEFAULT 0, " +

                        "FOREIGN KEY (" + DatabaseContract.OrderItemEntry.COLUMN_SUB_ORDER_ID + ") " +
                        "REFERENCES " + DatabaseContract.OrderEntry.TABLE_NAME +
                        "(" + DatabaseContract.OrderEntry._ID + ") ON DELETE RESTRICT" +

                        ")"
        );

        // 12. PAYMENTS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.PaymentEntry.TABLE_NAME + " (" +
                        DatabaseContract.PaymentEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.PaymentEntry.COLUMN_PARENT_ORDER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.PaymentEntry.COLUMN_PAYMENT_TYPE + " TEXT NOT NULL " +
                        "CHECK (" + DatabaseContract.PaymentEntry.COLUMN_PAYMENT_TYPE +
                        " IN ('DP', 'REMAINDER')), " +
                        DatabaseContract.PaymentEntry.COLUMN_AMOUNT + " INTEGER NOT NULL CHECK (" +
                        DatabaseContract.PaymentEntry.COLUMN_AMOUNT + " >= 0), " +
                        DatabaseContract.PaymentEntry.COLUMN_PAYMENT_METHOD + " TEXT, " +
                        DatabaseContract.PaymentEntry.COLUMN_PROOF_IMAGE_PATH + " TEXT, " +
                        DatabaseContract.PaymentEntry.COLUMN_STATUS + " TEXT NOT NULL DEFAULT 'PENDING' " +
                        "CHECK (" + DatabaseContract.PaymentEntry.COLUMN_STATUS +
                        " IN ('PENDING', 'VERIFIED', 'REJECTED')), " +
                        DatabaseContract.PaymentEntry.COLUMN_PAID_AT + " TEXT, " +
                        DatabaseContract.PaymentEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, " +

                        "UNIQUE (" +
                        DatabaseContract.PaymentEntry.COLUMN_PARENT_ORDER_ID + ", " +
                        DatabaseContract.PaymentEntry.COLUMN_PAYMENT_TYPE +
                        "), " +

                        "FOREIGN KEY (" + DatabaseContract.PaymentEntry.COLUMN_PARENT_ORDER_ID + ") " +
                        "REFERENCES " + DatabaseContract.ParentOrderEntry.TABLE_NAME +
                        "(" + DatabaseContract.ParentOrderEntry._ID + ") ON DELETE RESTRICT" +
                        ")"
        );

        createPaymentProofsTable(db);

        // 13. NOTIFICATIONS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.NotificationEntry.TABLE_NAME + " (" +
                        DatabaseContract.NotificationEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.NotificationEntry.COLUMN_USER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.NotificationEntry.COLUMN_TITLE + " TEXT NOT NULL, " +
                        DatabaseContract.NotificationEntry.COLUMN_MESSAGE + " TEXT NOT NULL, " +
                        DatabaseContract.NotificationEntry.COLUMN_TYPE + " TEXT NOT NULL, " +
                        DatabaseContract.NotificationEntry.COLUMN_REFERENCE_ID + " INTEGER, " +
                        DatabaseContract.NotificationEntry.COLUMN_IS_READ + " INTEGER NOT NULL DEFAULT 0 " +
                        "CHECK (" + DatabaseContract.NotificationEntry.COLUMN_IS_READ + " IN (0, 1)), " +
                        DatabaseContract.NotificationEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, " +

                        "FOREIGN KEY (" + DatabaseContract.NotificationEntry.COLUMN_USER_ID + ") " +
                        "REFERENCES " + DatabaseContract.UserEntry.TABLE_NAME +
                        "(" + DatabaseContract.UserEntry._ID + ") ON DELETE RESTRICT" +
                        ")"
        );

        createBuyerAddressesTable(db);

        // Create indexes after all tables exist
        createIndexes(db);
    }

    // =========================
    // CREATE INDEXES
    // =========================

    private void createIndexes(SQLiteDatabase db) {

        db.execSQL("CREATE INDEX idx_parent_orders_buyer ON parent_orders(buyer_id)");
        db.execSQL("CREATE INDEX idx_parent_orders_payment_deadline ON parent_orders(payment_status, payment_deadline)");
        db.execSQL("CREATE INDEX idx_orders_parent ON orders(parent_order_id)");

        db.execSQL(
                "CREATE INDEX idx_trips_jastiper " +
                        "ON trips(jastiper_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_trips_status " +
                        "ON trips(status)"
        );

        db.execSQL(
                "CREATE INDEX idx_products_trip " +
                        "ON products(trip_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_products_status " +
                        "ON products(status)"
        );

        db.execSQL(
                "CREATE INDEX idx_cart_items_cart " +
                        "ON cart_items(cart_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_wishlists_buyer " +
                        "ON wishlists(buyer_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_wishlist_offers_wishlist " +
                        "ON wishlist_offers(wishlist_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_wishlist_offers_jastiper " +
                        "ON wishlist_offers(jastiper_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_buyer_requests_buyer " +
                        "ON buyer_requests(buyer_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_buyer_requests_target " +
                        "ON buyer_requests(target_jastiper_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_request_responses_request " +
                        "ON buyer_request_responses(request_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_orders_buyer " +
                        "ON orders(buyer_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_orders_jastiper " +
                        "ON orders(jastiper_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_order_items_order " +
                "ON order_items(sub_order_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_payments_order " +
                "ON payments(parent_order_id)"
        );
        db.execSQL("CREATE INDEX idx_payment_proofs_payment ON payment_proofs(payment_id)");

        db.execSQL(
                "CREATE INDEX idx_notifications_user " +
                        "ON notifications(user_id)"
        );

        db.execSQL("CREATE INDEX idx_buyer_addresses_buyer ON "
                + DatabaseContract.BuyerAddressEntry.TABLE_NAME + "("
                + DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID + ")");
    }

    private void createPaymentProofsTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE payment_proofs (_id INTEGER PRIMARY KEY AUTOINCREMENT, payment_id INTEGER NOT NULL, "
                + "proof_image_path TEXT NOT NULL, created_at TEXT NOT NULL, "
                + "FOREIGN KEY(payment_id) REFERENCES payments(_id) ON DELETE RESTRICT)");
    }

    private void createBuyerAddressesTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + DatabaseContract.BuyerAddressEntry.TABLE_NAME + " ("
                + DatabaseContract.BuyerAddressEntry.COLUMN_ADDRESS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID + " INTEGER NOT NULL, "
                + DatabaseContract.BuyerAddressEntry.COLUMN_LABEL + " TEXT NOT NULL, "
                + DatabaseContract.BuyerAddressEntry.COLUMN_RECIPIENT_NAME + " TEXT NOT NULL, "
                + DatabaseContract.BuyerAddressEntry.COLUMN_ADDRESS + " TEXT NOT NULL, "
                + DatabaseContract.BuyerAddressEntry.COLUMN_IS_DEFAULT + " INTEGER NOT NULL DEFAULT 0 CHECK ("
                + DatabaseContract.BuyerAddressEntry.COLUMN_IS_DEFAULT + " IN (0, 1)), "
                + DatabaseContract.BuyerAddressEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, "
                + "FOREIGN KEY (" + DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID + ") REFERENCES "
                + DatabaseContract.UserEntry.TABLE_NAME + "(" + DatabaseContract.UserEntry._ID + ") ON DELETE RESTRICT"
                + ")");
    }

    private void createParentOrdersTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + DatabaseContract.ParentOrderEntry.TABLE_NAME + " ("
                + DatabaseContract.ParentOrderEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + DatabaseContract.ParentOrderEntry.COLUMN_BUYER_ID + " INTEGER NOT NULL, "
                + DatabaseContract.ParentOrderEntry.COLUMN_ORDER_NUMBER + " TEXT NOT NULL UNIQUE, "
                + DatabaseContract.ParentOrderEntry.COLUMN_TOTAL_AMOUNT + " INTEGER NOT NULL CHECK (total_amount >= 0), "
                + DatabaseContract.ParentOrderEntry.COLUMN_DP_AMOUNT + " INTEGER NOT NULL CHECK (dp_amount >= 0), "
                + DatabaseContract.ParentOrderEntry.COLUMN_REMAINING_AMOUNT + " INTEGER NOT NULL CHECK (remaining_amount >= 0), "
                + DatabaseContract.ParentOrderEntry.COLUMN_VERIFIED_AMOUNT + " INTEGER NOT NULL DEFAULT 0 CHECK (verified_amount >= 0), "
                + DatabaseContract.ParentOrderEntry.COLUMN_PAYMENT_STATUS + " TEXT NOT NULL, "
                + DatabaseContract.ParentOrderEntry.COLUMN_ORDER_STATUS + " TEXT NOT NULL, "
                + DatabaseContract.ParentOrderEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, "
                + DatabaseContract.ParentOrderEntry.COLUMN_PAYMENT_DEADLINE + " TEXT NOT NULL, "
                + DatabaseContract.ParentOrderEntry.COLUMN_UPDATED_AT + " TEXT NOT NULL, "
                + DatabaseContract.ParentOrderEntry.COLUMN_STOCK_RESERVATION_STATUS + " TEXT NOT NULL DEFAULT 'RESERVED', "
                + "FOREIGN KEY (buyer_id) REFERENCES users(_id) ON DELETE RESTRICT"
                + ")");
    }

    // =========================
    // DATABASE UPGRADE
    // =========================

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {
        /*
         * Jangan menghapus seluruh tabel di sini.
         *
         * Setiap perubahan schema harus dibuat sebagai
         * migration berdasarkan versi database.
         *
         * Contoh:
         *
         * if (oldVersion < 2) {
         *     migrateToVersion2(db);
         * }
         *
         * if (oldVersion < 3) {
         *     migrateToVersion3(db);
         * }
         */

        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + DatabaseContract.TripEntry.TABLE_NAME
                    + " ADD COLUMN " + DatabaseContract.TripEntry.COLUMN_IMAGE_PATH + " TEXT");
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + DatabaseContract.TripEntry.TABLE_NAME
                    + " ADD COLUMN " + DatabaseContract.TripEntry.COLUMN_CURRENCY_CODE
                    + " TEXT NOT NULL DEFAULT 'IDR'");
            db.execSQL("ALTER TABLE " + DatabaseContract.TripEntry.TABLE_NAME
                    + " ADD COLUMN " + DatabaseContract.TripEntry.COLUMN_SERVICE_FEE_BPS
                    + " INTEGER NOT NULL DEFAULT 1000");
            db.execSQL("ALTER TABLE " + DatabaseContract.OrderEntry.TABLE_NAME
                    + " ADD COLUMN " + DatabaseContract.OrderEntry.COLUMN_CURRENCY_CODE
                    + " TEXT NOT NULL DEFAULT 'IDR'");
            db.execSQL("ALTER TABLE " + DatabaseContract.OrderEntry.TABLE_NAME
                    + " ADD COLUMN " + DatabaseContract.OrderEntry.COLUMN_EXCHANGE_RATE + " TEXT");
            db.execSQL("ALTER TABLE " + DatabaseContract.OrderEntry.TABLE_NAME
                    + " ADD COLUMN " + DatabaseContract.OrderEntry.COLUMN_EXCHANGE_RATE_DATE + " TEXT");
            db.execSQL("ALTER TABLE " + DatabaseContract.OrderEntry.TABLE_NAME
                    + " ADD COLUMN " + DatabaseContract.OrderEntry.COLUMN_ORIGINAL_SUBTOTAL
                    + " INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE " + DatabaseContract.OrderEntry.TABLE_NAME
                    + " ADD COLUMN " + DatabaseContract.OrderEntry.COLUMN_CONVERTED_SUBTOTAL
                    + " INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE " + DatabaseContract.OrderEntry.TABLE_NAME
                    + " ADD COLUMN " + DatabaseContract.OrderEntry.COLUMN_SERVICE_FEE_BPS
                    + " INTEGER NOT NULL DEFAULT 1000");
            db.execSQL("ALTER TABLE " + DatabaseContract.OrderItemEntry.TABLE_NAME
                    + " ADD COLUMN " + DatabaseContract.OrderItemEntry.COLUMN_ORIGINAL_UNIT_PRICE
                    + " INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE " + DatabaseContract.OrderItemEntry.TABLE_NAME
                    + " ADD COLUMN " + DatabaseContract.OrderItemEntry.COLUMN_CONVERTED_UNIT_PRICE
                    + " INTEGER NOT NULL DEFAULT 0");
        }
        if (oldVersion < 4) {
            createBuyerAddressesTable(db);
            db.execSQL("CREATE INDEX idx_buyer_addresses_buyer ON "
                    + DatabaseContract.BuyerAddressEntry.TABLE_NAME + "("
                    + DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID + ")");
        }
        if (oldVersion < 5) migrateOrdersToParentOrders(db);
        if (oldVersion < 6) migrateWishlistsToV6(db);
        if (oldVersion < 7) migrateOrdersToV7(db);
    }

    private void createWishlistsTable(SQLiteDatabase db, String tableName) {
        db.execSQL("CREATE TABLE " + tableName + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "buyer_id INTEGER NOT NULL, product_name TEXT NOT NULL, country TEXT NOT NULL, "
                + "currency_code TEXT NOT NULL, description TEXT, image_path TEXT, "
                + "status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK(status IN ('ACTIVE', 'COMPLETED')), "
                + "created_at TEXT NOT NULL, FOREIGN KEY(buyer_id) REFERENCES users(_id) ON DELETE RESTRICT)");
    }

    private void createWishlistOffersTable(SQLiteDatabase db, String tableName, String wishlistTable) {
        db.execSQL("CREATE TABLE " + tableName + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, wishlist_id INTEGER NOT NULL, jastiper_id INTEGER NOT NULL, "
                + "trip_id INTEGER, product_id INTEGER, product_price_original INTEGER NOT NULL DEFAULT 0 CHECK(product_price_original >= 0), "
                + "currency_code TEXT NOT NULL DEFAULT 'IDR', exchange_rate TEXT NOT NULL DEFAULT 'UNKNOWN', "
                + "product_price_idr INTEGER NOT NULL DEFAULT 0 CHECK(product_price_idr >= 0), "
                + "service_fee INTEGER NOT NULL DEFAULT 0 CHECK(service_fee >= 0), image_path TEXT, "
                + "offered_price INTEGER NOT NULL CHECK(offered_price >= 0 AND offered_price = product_price_idr + service_fee), message TEXT, "
                + "status TEXT NOT NULL DEFAULT 'PENDING' CHECK(status IN ('PENDING', 'ACCEPTED', 'REJECTED')), "
                + "created_at TEXT NOT NULL, updated_at TEXT NOT NULL, UNIQUE(wishlist_id, jastiper_id), "
                + "FOREIGN KEY(wishlist_id) REFERENCES " + wishlistTable + "(_id) ON DELETE RESTRICT, "
                + "FOREIGN KEY(jastiper_id) REFERENCES users(_id) ON DELETE RESTRICT, "
                + "FOREIGN KEY(trip_id) REFERENCES trips(_id) ON DELETE SET NULL, "
                + "FOREIGN KEY(product_id) REFERENCES products(_id) ON DELETE SET NULL)");
    }

    private void migrateWishlistsToV6(SQLiteDatabase db) {
        db.execSQL("PRAGMA defer_foreign_keys = ON");
        createWishlistsTable(db, "wishlists_v6");
        try (Cursor cursor = db.query("wishlists", new String[]{"_id", "buyer_id", "product_name", "country",
                "description", "image_path", "status", "created_at"}, null, null, null, null, "_id")) {
            while (cursor.moveToNext()) {
                String originalCountry = cursor.getString(3);
                String country = CurrencyUtils.getCanonicalCountry(originalCountry);
                String currency = CurrencyUtils.getCurrencyCode(originalCountry);
                ContentValues values = new ContentValues();
                values.put("_id", cursor.getLong(0));
                values.put("buyer_id", cursor.getLong(1));
                values.put("product_name", cursor.getString(2));
                values.put("country", country == null ? originalCountry : country);
                // Legacy offers stored IDR totals only; preserve unknown country labels and use that known total currency.
                values.put("currency_code", currency == null ? "IDR" : currency);
                values.put("description", cursor.getString(4));
                values.put("image_path", cursor.getString(5));
                values.put("status", "ACTIVE".equals(cursor.getString(6)) ? "ACTIVE" : "COMPLETED");
                values.put("created_at", cursor.getString(7));
                db.insertOrThrow("wishlists_v6", null, values);
            }
        }

        createWishlistOffersTable(db, "wishlist_offers_v6", "wishlists_v6");
        db.execSQL("INSERT INTO wishlist_offers_v6 (_id, wishlist_id, jastiper_id, trip_id, product_id, "
                + "product_price_original, currency_code, exchange_rate, product_price_idr, service_fee, image_path, "
                + "offered_price, message, status, created_at, updated_at) "
                + "SELECT o._id, o.wishlist_id, o.jastiper_id, o.trip_id, o.product_id, 0, "
                + "COALESCE((SELECT currency_code FROM wishlists_v6 w WHERE w._id=o.wishlist_id), 'IDR'), "
                + "'UNKNOWN', o.offered_price, 0, NULL, o.offered_price, o.message, o.status, o.created_at, o.updated_at "
                + "FROM wishlist_offers o");
        db.execSQL("DROP TABLE wishlist_offers");
        db.execSQL("DROP TABLE wishlists");
        db.execSQL("ALTER TABLE wishlists_v6 RENAME TO wishlists");
        db.execSQL("ALTER TABLE wishlist_offers_v6 RENAME TO wishlist_offers");
        db.execSQL("CREATE INDEX idx_wishlists_buyer ON wishlists(buyer_id)");
        db.execSQL("CREATE INDEX idx_wishlist_offers_wishlist ON wishlist_offers(wishlist_id)");
        db.execSQL("CREATE INDEX idx_wishlist_offers_jastiper ON wishlist_offers(jastiper_id)");
    }

    private void migrateOrdersToV7(SQLiteDatabase db) {
        db.execSQL("PRAGMA defer_foreign_keys = ON");
        db.execSQL("CREATE TABLE orders_v7 (_id INTEGER PRIMARY KEY AUTOINCREMENT, parent_order_id INTEGER NOT NULL, "
                + "order_number TEXT NOT NULL UNIQUE, buyer_id INTEGER NOT NULL, jastiper_id INTEGER NOT NULL, trip_id INTEGER, "
                + "source_type TEXT NOT NULL DEFAULT 'TRIP' CHECK(source_type IN ('TRIP','WISHLIST')), "
                + "wishlist_id INTEGER, wishlist_offer_id INTEGER UNIQUE, shipping_address TEXT NOT NULL, "
                + "subtotal INTEGER NOT NULL CHECK(subtotal >= 0), service_fee INTEGER NOT NULL DEFAULT 0 CHECK(service_fee >= 0), "
                + "shipping_fee INTEGER NOT NULL DEFAULT 0 CHECK(shipping_fee >= 0), total_amount INTEGER NOT NULL CHECK(total_amount >= 0), "
                + "dp_amount INTEGER NOT NULL CHECK(dp_amount >= 0), remaining_amount INTEGER NOT NULL CHECK(remaining_amount >= 0), "
                + "status TEXT NOT NULL DEFAULT 'WAITING_DP', currency_code TEXT NOT NULL DEFAULT 'IDR', exchange_rate TEXT, "
                + "exchange_rate_date TEXT, original_subtotal INTEGER NOT NULL DEFAULT 0, converted_subtotal INTEGER NOT NULL DEFAULT 0, "
                + "service_fee_bps INTEGER NOT NULL DEFAULT 1000, created_at TEXT NOT NULL, updated_at TEXT NOT NULL, "
                + "CHECK((source_type='TRIP' AND trip_id IS NOT NULL AND wishlist_id IS NULL AND wishlist_offer_id IS NULL) OR "
                + "(source_type='WISHLIST' AND trip_id IS NULL AND wishlist_id IS NOT NULL AND wishlist_offer_id IS NOT NULL)), "
                + "FOREIGN KEY(parent_order_id) REFERENCES parent_orders(_id) ON DELETE RESTRICT, "
                + "FOREIGN KEY(buyer_id) REFERENCES users(_id) ON DELETE RESTRICT, "
                + "FOREIGN KEY(jastiper_id) REFERENCES users(_id) ON DELETE RESTRICT, "
                + "FOREIGN KEY(trip_id) REFERENCES trips(_id) ON DELETE RESTRICT, "
                + "FOREIGN KEY(wishlist_id) REFERENCES wishlists(_id) ON DELETE RESTRICT, "
                + "FOREIGN KEY(wishlist_offer_id) REFERENCES wishlist_offers(_id) ON DELETE RESTRICT)");
        db.execSQL("INSERT INTO orders_v7 (_id,parent_order_id,order_number,buyer_id,jastiper_id,trip_id,source_type,"
                + "wishlist_id,wishlist_offer_id,shipping_address,subtotal,service_fee,shipping_fee,total_amount,dp_amount,"
                + "remaining_amount,status,currency_code,exchange_rate,exchange_rate_date,original_subtotal,converted_subtotal,"
                + "service_fee_bps,created_at,updated_at) SELECT _id,parent_order_id,order_number,buyer_id,jastiper_id,trip_id,"
                + "'TRIP',NULL,NULL,shipping_address,subtotal,service_fee,shipping_fee,total_amount,dp_amount,remaining_amount,"
                + "status,currency_code,exchange_rate,exchange_rate_date,original_subtotal,converted_subtotal,service_fee_bps,"
                + "created_at,updated_at FROM orders");
        db.execSQL("CREATE TABLE order_items_v7 (_id INTEGER PRIMARY KEY AUTOINCREMENT, sub_order_id INTEGER NOT NULL, "
                + "product_id INTEGER, product_name TEXT NOT NULL, unit_price INTEGER NOT NULL CHECK(unit_price >= 0), "
                + "quantity INTEGER NOT NULL CHECK(quantity > 0), subtotal INTEGER NOT NULL CHECK(subtotal >= 0), "
                + "original_unit_price INTEGER NOT NULL DEFAULT 0, converted_unit_price INTEGER NOT NULL DEFAULT 0, "
                + "FOREIGN KEY(sub_order_id) REFERENCES orders_v7(_id) ON DELETE RESTRICT)");
        db.execSQL("INSERT INTO order_items_v7 (_id,sub_order_id,product_id,product_name,unit_price,quantity,subtotal,"
                + "original_unit_price,converted_unit_price) SELECT _id,sub_order_id,product_id,product_name,unit_price,"
                + "quantity,subtotal,original_unit_price,converted_unit_price FROM order_items");
        db.execSQL("DROP TABLE order_items");
        db.execSQL("DROP TABLE orders");
        db.execSQL("ALTER TABLE orders_v7 RENAME TO orders");
        db.execSQL("ALTER TABLE order_items_v7 RENAME TO order_items");
        db.execSQL("CREATE INDEX idx_orders_parent ON orders(parent_order_id)");
        db.execSQL("CREATE INDEX idx_orders_buyer ON orders(buyer_id)");
        db.execSQL("CREATE INDEX idx_orders_jastiper ON orders(jastiper_id)");
        db.execSQL("CREATE INDEX idx_order_items_order ON order_items(sub_order_id)");
    }

    private void migrateOrdersToParentOrders(SQLiteDatabase db) {
        createParentOrdersTable(db);
        db.execSQL("ALTER TABLE orders ADD COLUMN parent_order_id INTEGER REFERENCES parent_orders(_id) ON DELETE RESTRICT");
        try (android.database.Cursor c = db.query("orders", new String[]{"_id", "order_number", "buyer_id",
                "total_amount", "dp_amount", "remaining_amount", "status", "created_at", "updated_at"},
                null, null, null, null, "_id")) {
            while (c.moveToNext()) {
                long subId = c.getLong(0);
                String created = c.getString(7);
                String deadline = legacyPaymentDeadline(created);
                android.content.ContentValues values = new android.content.ContentValues();
                values.put("buyer_id", c.getLong(2));
                values.put("order_number", c.getString(1));
                values.put("total_amount", c.getLong(3));
                values.put("dp_amount", c.getLong(4));
                values.put("remaining_amount", c.getLong(5));
                values.put("verified_amount", 0);
                values.put("payment_status", "WAITING_DP");
                values.put("order_status", legacyParentOrderStatus(c.getString(6)));
                values.put("created_at", created);
                values.put("payment_deadline", deadline);
                values.put("updated_at", c.getString(8));
                // Old rows never reserved stock, so they must not release inventory on expiry.
                values.put("stock_reservation_status", "RELEASED");
                long parentId = db.insertOrThrow("parent_orders", null, values);
                android.content.ContentValues link = new android.content.ContentValues();
                link.put("parent_order_id", parentId);
                db.update("orders", link, "_id = ?", new String[]{String.valueOf(subId)});
            }
        }

        db.execSQL("CREATE TABLE order_items_v5 (_id INTEGER PRIMARY KEY AUTOINCREMENT, sub_order_id INTEGER NOT NULL, "
                + "product_id INTEGER, product_name TEXT NOT NULL, unit_price INTEGER NOT NULL CHECK(unit_price >= 0), "
                + "quantity INTEGER NOT NULL CHECK(quantity > 0), subtotal INTEGER NOT NULL CHECK(subtotal >= 0), "
                + "original_unit_price INTEGER NOT NULL DEFAULT 0, converted_unit_price INTEGER NOT NULL DEFAULT 0, "
                + "FOREIGN KEY(sub_order_id) REFERENCES orders(_id) ON DELETE RESTRICT)");
        db.execSQL("INSERT INTO order_items_v5 (_id, sub_order_id, product_id, product_name, unit_price, quantity, subtotal, "
                + "original_unit_price, converted_unit_price) SELECT _id, order_id, product_id, product_name, unit_price, "
                + "quantity, subtotal, original_unit_price, converted_unit_price FROM order_items");
        db.execSQL("DROP TABLE order_items");
        db.execSQL("ALTER TABLE order_items_v5 RENAME TO order_items");

        db.execSQL("CREATE TABLE payments_v5 (_id INTEGER PRIMARY KEY AUTOINCREMENT, parent_order_id INTEGER NOT NULL, "
                + "payment_type TEXT NOT NULL CHECK(payment_type IN ('DP', 'REMAINDER')), amount INTEGER NOT NULL CHECK(amount >= 0), "
                + "payment_method TEXT, proof_image_path TEXT, status TEXT NOT NULL DEFAULT 'PENDING' "
                + "CHECK(status IN ('PENDING', 'VERIFIED', 'REJECTED')), paid_at TEXT, created_at TEXT NOT NULL, "
                + "UNIQUE(parent_order_id, payment_type), FOREIGN KEY(parent_order_id) REFERENCES parent_orders(_id) ON DELETE RESTRICT)");
        db.execSQL("INSERT INTO payments_v5 (_id, parent_order_id, payment_type, amount, payment_method, proof_image_path, status, paid_at, created_at) "
                + "SELECT p._id, o.parent_order_id, p.payment_type, p.amount, p.payment_method, p.proof_image_path, p.status, p.paid_at, p.created_at "
                + "FROM payments p JOIN orders o ON o._id = p.order_id");
        db.execSQL("DROP TABLE payments");
        db.execSQL("ALTER TABLE payments_v5 RENAME TO payments");
        createPaymentProofsTable(db);
        db.execSQL("INSERT INTO payment_proofs(payment_id, proof_image_path, created_at) SELECT _id, proof_image_path, created_at "
                + "FROM payments WHERE proof_image_path IS NOT NULL AND length(proof_image_path) > 0");
        db.execSQL("UPDATE parent_orders SET verified_amount = COALESCE((SELECT SUM(amount) FROM payments "
                + "WHERE payments.parent_order_id = parent_orders._id AND status = 'VERIFIED'), 0)");
        db.execSQL("UPDATE parent_orders SET payment_status = CASE WHEN verified_amount >= total_amount THEN 'PAID' "
                + "WHEN verified_amount >= dp_amount AND verified_amount > 0 THEN 'WAITING_FULL_PAYMENT' "
                + "WHEN verified_amount > 0 THEN 'DP_PAID' ELSE payment_status END");
        db.execSQL("CREATE INDEX idx_parent_orders_buyer ON parent_orders(buyer_id)");
        db.execSQL("CREATE INDEX idx_parent_orders_payment_deadline ON parent_orders(payment_status, payment_deadline)");
        db.execSQL("CREATE INDEX idx_orders_parent ON orders(parent_order_id)");
        db.execSQL("CREATE INDEX idx_order_items_order ON order_items(sub_order_id)");
        db.execSQL("CREATE INDEX idx_payments_order ON payments(parent_order_id)");
        db.execSQL("CREATE INDEX idx_payment_proofs_payment ON payment_proofs(payment_id)");
    }

    private String legacyPaymentDeadline(String createdAt) {
        try {
            java.text.SimpleDateFormat format = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US);
            format.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            java.util.Date created = format.parse(createdAt);
            return format.format(new java.util.Date(created.getTime() + 30L * 60L * 1000L));
        } catch (Exception ignored) {
            return createdAt;
        }
    }

    private String legacyParentOrderStatus(String subOrderStatus) {
        if ("COMPLETED".equals(subOrderStatus)) return "COMPLETED";
        if ("CANCELLED".equals(subOrderStatus)) return "CANCELLED";
        if ("EXPIRED".equals(subOrderStatus)) return "EXPIRED";
        if ("PROCESSING".equals(subOrderStatus) || "PURCHASED".equals(subOrderStatus)
                || "IN_TRANSIT".equals(subOrderStatus)) return "PROCESSING";
        return "WAITING_PAYMENT";
    }
}
