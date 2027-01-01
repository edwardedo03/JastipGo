package com.uas.jastipgo.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // =========================
    // DATABASE CONFIGURATION
    // =========================

    private static final String DATABASE_NAME = "jastipgo.db";
    private static final int DATABASE_VERSION = 4;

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

        // 6. WISHLISTS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.WishlistEntry.TABLE_NAME + " (" +
                        DatabaseContract.WishlistEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.WishlistEntry.COLUMN_BUYER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.WishlistEntry.COLUMN_PRODUCT_NAME + " TEXT NOT NULL, " +
                        DatabaseContract.WishlistEntry.COLUMN_COUNTRY + " TEXT NOT NULL, " +
                        DatabaseContract.WishlistEntry.COLUMN_DESCRIPTION + " TEXT, " +
                        DatabaseContract.WishlistEntry.COLUMN_IMAGE_PATH + " TEXT, " +
                        DatabaseContract.WishlistEntry.COLUMN_STATUS + " TEXT NOT NULL DEFAULT 'ACTIVE' " +
                        "CHECK (" + DatabaseContract.WishlistEntry.COLUMN_STATUS +
                        " IN ('ACTIVE', 'FULFILLED', 'ARCHIVED')), " +
                        DatabaseContract.WishlistEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, " +

                        "FOREIGN KEY (" + DatabaseContract.WishlistEntry.COLUMN_BUYER_ID + ") " +
                        "REFERENCES " + DatabaseContract.UserEntry.TABLE_NAME +
                        "(" + DatabaseContract.UserEntry._ID + ") ON DELETE RESTRICT" +
                        ")"
        );

        // 7. WISHLIST OFFERS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.WishlistOfferEntry.TABLE_NAME + " (" +
                        DatabaseContract.WishlistOfferEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.WishlistOfferEntry.COLUMN_WISHLIST_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.WishlistOfferEntry.COLUMN_JASTIPER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.WishlistOfferEntry.COLUMN_TRIP_ID + " INTEGER, " +
                        DatabaseContract.WishlistOfferEntry.COLUMN_PRODUCT_ID + " INTEGER, " +
                        DatabaseContract.WishlistOfferEntry.COLUMN_OFFERED_PRICE + " INTEGER NOT NULL " +
                        "CHECK (" + DatabaseContract.WishlistOfferEntry.COLUMN_OFFERED_PRICE + " >= 0), " +
                        DatabaseContract.WishlistOfferEntry.COLUMN_MESSAGE + " TEXT, " +
                        DatabaseContract.WishlistOfferEntry.COLUMN_STATUS + " TEXT NOT NULL DEFAULT 'PENDING' " +
                        "CHECK (" + DatabaseContract.WishlistOfferEntry.COLUMN_STATUS +
                        " IN ('PENDING', 'ACCEPTED', 'REJECTED')), " +
                        DatabaseContract.WishlistOfferEntry.COLUMN_CREATED_AT + " TEXT NOT NULL, " +
                        DatabaseContract.WishlistOfferEntry.COLUMN_UPDATED_AT + " TEXT NOT NULL, " +

                        "UNIQUE (" +
                        DatabaseContract.WishlistOfferEntry.COLUMN_WISHLIST_ID + ", " +
                        DatabaseContract.WishlistOfferEntry.COLUMN_JASTIPER_ID +
                        "), " +

                        "FOREIGN KEY (" + DatabaseContract.WishlistOfferEntry.COLUMN_WISHLIST_ID + ") " +
                        "REFERENCES " + DatabaseContract.WishlistEntry.TABLE_NAME +
                        "(" + DatabaseContract.WishlistEntry._ID + ") ON DELETE RESTRICT, " +

                        "FOREIGN KEY (" + DatabaseContract.WishlistOfferEntry.COLUMN_JASTIPER_ID + ") " +
                        "REFERENCES " + DatabaseContract.UserEntry.TABLE_NAME +
                        "(" + DatabaseContract.UserEntry._ID + ") ON DELETE RESTRICT, " +

                        "FOREIGN KEY (" + DatabaseContract.WishlistOfferEntry.COLUMN_TRIP_ID + ") " +
                        "REFERENCES " + DatabaseContract.TripEntry.TABLE_NAME +
                        "(" + DatabaseContract.TripEntry._ID + ") ON DELETE SET NULL, " +

                        "FOREIGN KEY (" + DatabaseContract.WishlistOfferEntry.COLUMN_PRODUCT_ID + ") " +
                        "REFERENCES " + DatabaseContract.ProductEntry.TABLE_NAME +
                        "(" + DatabaseContract.ProductEntry._ID + ") ON DELETE SET NULL" +
                        ")"
        );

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

        // 10. ORDERS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.OrderEntry.TABLE_NAME + " (" +
                        DatabaseContract.OrderEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.OrderEntry.COLUMN_ORDER_NUMBER + " TEXT NOT NULL UNIQUE, " +
                        DatabaseContract.OrderEntry.COLUMN_BUYER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.OrderEntry.COLUMN_JASTIPER_ID + " INTEGER NOT NULL, " +
                        DatabaseContract.OrderEntry.COLUMN_TRIP_ID + " INTEGER NOT NULL, " +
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

                        "FOREIGN KEY (" + DatabaseContract.OrderEntry.COLUMN_BUYER_ID + ") " +
                        "REFERENCES " + DatabaseContract.UserEntry.TABLE_NAME +
                        "(" + DatabaseContract.UserEntry._ID + ") ON DELETE RESTRICT, " +

                        "FOREIGN KEY (" + DatabaseContract.OrderEntry.COLUMN_JASTIPER_ID + ") " +
                        "REFERENCES " + DatabaseContract.UserEntry.TABLE_NAME +
                        "(" + DatabaseContract.UserEntry._ID + ") ON DELETE RESTRICT, " +

                        "FOREIGN KEY (" + DatabaseContract.OrderEntry.COLUMN_TRIP_ID + ") " +
                        "REFERENCES " + DatabaseContract.TripEntry.TABLE_NAME +
                        "(" + DatabaseContract.TripEntry._ID + ") ON DELETE RESTRICT" +
                        ")"
        );

        // 11. ORDER ITEMS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.OrderItemEntry.TABLE_NAME + " (" +
                        DatabaseContract.OrderItemEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.OrderItemEntry.COLUMN_ORDER_ID + " INTEGER NOT NULL, " +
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

                        "FOREIGN KEY (" + DatabaseContract.OrderItemEntry.COLUMN_ORDER_ID + ") " +
                        "REFERENCES " + DatabaseContract.OrderEntry.TABLE_NAME +
                        "(" + DatabaseContract.OrderEntry._ID + ") ON DELETE RESTRICT, " +

                        "FOREIGN KEY (" + DatabaseContract.OrderItemEntry.COLUMN_PRODUCT_ID + ") " +
                        "REFERENCES " + DatabaseContract.ProductEntry.TABLE_NAME +
                        "(" + DatabaseContract.ProductEntry._ID + ") ON DELETE SET NULL" +
                        ")"
        );

        // 12. PAYMENTS
        db.execSQL(
                "CREATE TABLE " + DatabaseContract.PaymentEntry.TABLE_NAME + " (" +
                        DatabaseContract.PaymentEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        DatabaseContract.PaymentEntry.COLUMN_ORDER_ID + " INTEGER NOT NULL, " +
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
                        DatabaseContract.PaymentEntry.COLUMN_ORDER_ID + ", " +
                        DatabaseContract.PaymentEntry.COLUMN_PAYMENT_TYPE +
                        "), " +

                        "FOREIGN KEY (" + DatabaseContract.PaymentEntry.COLUMN_ORDER_ID + ") " +
                        "REFERENCES " + DatabaseContract.OrderEntry.TABLE_NAME +
                        "(" + DatabaseContract.OrderEntry._ID + ") ON DELETE RESTRICT" +
                        ")"
        );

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
                        "ON order_items(order_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_payments_order " +
                        "ON payments(order_id)"
        );

        db.execSQL(
                "CREATE INDEX idx_notifications_user " +
                        "ON notifications(user_id)"
        );

        db.execSQL("CREATE INDEX idx_buyer_addresses_buyer ON "
                + DatabaseContract.BuyerAddressEntry.TABLE_NAME + "("
                + DatabaseContract.BuyerAddressEntry.COLUMN_BUYER_ID + ")");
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
    }
}
