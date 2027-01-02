package com.uas.jastipgo.database;

import android.provider.BaseColumns;

public final class DatabaseContract {

    private DatabaseContract() {
        // Prevent instantiation
    }

    // =========================
    // USERS
    // =========================
    public static final class UserEntry implements BaseColumns {
        public static final String TABLE_NAME = "users";

        public static final String COLUMN_FULL_NAME = "full_name";
        public static final String COLUMN_USERNAME = "username";
        public static final String COLUMN_EMAIL = "email";
        public static final String COLUMN_PASSWORD_HASH = "password_hash";
        public static final String COLUMN_PHONE = "phone";
        public static final String COLUMN_ADDRESS = "address";
        public static final String COLUMN_ROLE = "role";
        public static final String COLUMN_CREATED_AT = "created_at";
        public static final String COLUMN_UPDATED_AT = "updated_at";

        private UserEntry() {
        }
    }

    public static final class BuyerAddressEntry {
        public static final String TABLE_NAME = "buyer_addresses";
        public static final String COLUMN_ADDRESS_ID = "address_id";
        public static final String COLUMN_BUYER_ID = "buyer_id";
        public static final String COLUMN_LABEL = "label";
        public static final String COLUMN_RECIPIENT_NAME = "recipient_name";
        public static final String COLUMN_ADDRESS = "address";
        public static final String COLUMN_IS_DEFAULT = "is_default";
        public static final String COLUMN_CREATED_AT = "created_at";

        private BuyerAddressEntry() {}
    }

    // =========================
    // TRIPS
    // =========================
    public static final class TripEntry implements BaseColumns {
        public static final String TABLE_NAME = "trips";

        public static final String COLUMN_JASTIPER_ID = "jastiper_id";
        public static final String COLUMN_DESTINATION = "destination";
        public static final String COLUMN_COUNTRY = "country";
        public static final String COLUMN_CURRENCY_CODE = "currency_code";
        public static final String COLUMN_DESCRIPTION = "description";
        public static final String COLUMN_IMAGE_PATH = "image_path";
        public static final String COLUMN_SERVICE_FEE_BPS = "service_fee_bps";
        public static final String COLUMN_DEPARTURE_DATE = "departure_date";
        public static final String COLUMN_RETURN_DATE = "return_date";
        public static final String COLUMN_JASTIP_DEADLINE = "jastip_deadline";
        public static final String COLUMN_QUOTA_TOTAL = "quota_total";
        public static final String COLUMN_QUOTA_FILLED = "quota_filled";
        public static final String COLUMN_STATUS = "status";
        public static final String COLUMN_CREATED_AT = "created_at";
        public static final String COLUMN_UPDATED_AT = "updated_at";

        private TripEntry() {
        }
    }

    // =========================
    // PRODUCTS
    // =========================
    public static final class ProductEntry implements BaseColumns {
        public static final String TABLE_NAME = "products";

        public static final String COLUMN_TRIP_ID = "trip_id";
        public static final String COLUMN_PRODUCT_NAME = "product_name";
        public static final String COLUMN_DESCRIPTION = "description";
        public static final String COLUMN_PRICE = "price";
        public static final String COLUMN_STOCK = "stock";
        public static final String COLUMN_IMAGE_PATH = "image_path";
        public static final String COLUMN_STATUS = "status";
        public static final String COLUMN_CREATED_AT = "created_at";
        public static final String COLUMN_UPDATED_AT = "updated_at";

        private ProductEntry() {
        }
    }

    // =========================
    // CARTS
    // =========================
    public static final class CartEntry implements BaseColumns {
        public static final String TABLE_NAME = "carts";

        public static final String COLUMN_BUYER_ID = "buyer_id";
        public static final String COLUMN_CREATED_AT = "created_at";
        public static final String COLUMN_UPDATED_AT = "updated_at";

        private CartEntry() {
        }
    }

    // =========================
    // CART ITEMS
    // =========================
    public static final class CartItemEntry implements BaseColumns {
        public static final String TABLE_NAME = "cart_items";

        public static final String COLUMN_CART_ID = "cart_id";
        public static final String COLUMN_PRODUCT_ID = "product_id";
        public static final String COLUMN_QUANTITY = "quantity";
        public static final String COLUMN_CREATED_AT = "created_at";

        private CartItemEntry() {
        }
    }

    // =========================
    // WISHLISTS
    // =========================
    public static final class WishlistEntry implements BaseColumns {
        public static final String TABLE_NAME = "wishlists";

        public static final String COLUMN_BUYER_ID = "buyer_id";
        public static final String COLUMN_PRODUCT_NAME = "product_name";
        public static final String COLUMN_COUNTRY = "country";
        public static final String COLUMN_CURRENCY_CODE = "currency_code";
        public static final String COLUMN_DESCRIPTION = "description";
        public static final String COLUMN_IMAGE_PATH = "image_path";
        public static final String COLUMN_STATUS = "status";
        public static final String COLUMN_CREATED_AT = "created_at";

        private WishlistEntry() {
        }
    }

    // =========================
    // WISHLIST OFFERS
    // =========================
    public static final class WishlistOfferEntry implements BaseColumns {
        public static final String TABLE_NAME = "wishlist_offers";

        public static final String COLUMN_WISHLIST_ID = "wishlist_id";
        public static final String COLUMN_JASTIPER_ID = "jastiper_id";
        public static final String COLUMN_TRIP_ID = "trip_id";
        public static final String COLUMN_PRODUCT_ID = "product_id";
        public static final String COLUMN_OFFERED_PRICE = "offered_price";
        public static final String COLUMN_PRODUCT_PRICE_ORIGINAL = "product_price_original";
        public static final String COLUMN_CURRENCY_CODE = "currency_code";
        public static final String COLUMN_EXCHANGE_RATE = "exchange_rate";
        public static final String COLUMN_PRODUCT_PRICE_IDR = "product_price_idr";
        public static final String COLUMN_SERVICE_FEE = "service_fee";
        public static final String COLUMN_IMAGE_PATH = "image_path";
        public static final String COLUMN_MESSAGE = "message";
        public static final String COLUMN_STATUS = "status";
        public static final String COLUMN_CREATED_AT = "created_at";
        public static final String COLUMN_UPDATED_AT = "updated_at";

        private WishlistOfferEntry() {
        }
    }

    // =========================
    // BUYER REQUESTS
    // =========================
    public static final class BuyerRequestEntry implements BaseColumns {
        public static final String TABLE_NAME = "buyer_requests";

        public static final String COLUMN_BUYER_ID = "buyer_id";
        public static final String COLUMN_TARGET_JASTIPER_ID = "target_jastiper_id";
        public static final String COLUMN_PRODUCT_NAME = "product_name";
        public static final String COLUMN_DESCRIPTION = "description";
        public static final String COLUMN_COUNTRY = "country";
        public static final String COLUMN_BUDGET = "budget";
        public static final String COLUMN_IMAGE_PATH = "image_path";
        public static final String COLUMN_STATUS = "status";
        public static final String COLUMN_CREATED_AT = "created_at";
        public static final String COLUMN_UPDATED_AT = "updated_at";

        private BuyerRequestEntry() {
        }
    }

    // =========================
    // BUYER REQUEST RESPONSES
    // =========================
    public static final class BuyerRequestResponseEntry implements BaseColumns {
        public static final String TABLE_NAME = "buyer_request_responses";

        public static final String COLUMN_REQUEST_ID = "request_id";
        public static final String COLUMN_JASTIPER_ID = "jastiper_id";
        public static final String COLUMN_OFFERED_PRICE = "offered_price";
        public static final String COLUMN_MESSAGE = "message";
        public static final String COLUMN_STATUS = "status";
        public static final String COLUMN_CREATED_AT = "created_at";
        public static final String COLUMN_UPDATED_AT = "updated_at";

        private BuyerRequestResponseEntry() {
        }
    }

    // =========================
    // ORDERS
    // =========================
    public static final class ParentOrderEntry implements BaseColumns {
        public static final String TABLE_NAME = "parent_orders";
        public static final String COLUMN_BUYER_ID = "buyer_id";
        public static final String COLUMN_ORDER_NUMBER = "order_number";
        public static final String COLUMN_TOTAL_AMOUNT = "total_amount";
        public static final String COLUMN_DP_AMOUNT = "dp_amount";
        public static final String COLUMN_REMAINING_AMOUNT = "remaining_amount";
        public static final String COLUMN_VERIFIED_AMOUNT = "verified_amount";
        public static final String COLUMN_PAYMENT_STATUS = "payment_status";
        public static final String COLUMN_ORDER_STATUS = "order_status";
        public static final String COLUMN_CREATED_AT = "created_at";
        public static final String COLUMN_PAYMENT_DEADLINE = "payment_deadline";
        public static final String COLUMN_UPDATED_AT = "updated_at";
        public static final String COLUMN_STOCK_RESERVATION_STATUS = "stock_reservation_status";
        private ParentOrderEntry() {}
    }

    public static final class PaymentProofEntry implements BaseColumns {
        public static final String TABLE_NAME = "payment_proofs";
        public static final String COLUMN_PAYMENT_ID = "payment_id";
        public static final String COLUMN_PROOF_IMAGE_PATH = "proof_image_path";
        public static final String COLUMN_CREATED_AT = "created_at";
        private PaymentProofEntry() {}
    }

    public static final class OrderEntry implements BaseColumns {
        public static final String TABLE_NAME = "orders";

        public static final String COLUMN_ORDER_NUMBER = "order_number";
        public static final String COLUMN_PARENT_ORDER_ID = "parent_order_id";
        public static final String COLUMN_BUYER_ID = "buyer_id";
        public static final String COLUMN_JASTIPER_ID = "jastiper_id";
        public static final String COLUMN_TRIP_ID = "trip_id";
        public static final String COLUMN_SOURCE_TYPE = "source_type";
        public static final String COLUMN_WISHLIST_ID = "wishlist_id";
        public static final String COLUMN_WISHLIST_OFFER_ID = "wishlist_offer_id";
        public static final String COLUMN_SHIPPING_ADDRESS = "shipping_address";
        public static final String COLUMN_SUBTOTAL = "subtotal";
        public static final String COLUMN_SERVICE_FEE = "service_fee";
        public static final String COLUMN_SHIPPING_FEE = "shipping_fee";
        public static final String COLUMN_TOTAL_AMOUNT = "total_amount";
        public static final String COLUMN_DP_AMOUNT = "dp_amount";
        public static final String COLUMN_REMAINING_AMOUNT = "remaining_amount";
        public static final String COLUMN_STATUS = "status";
        public static final String COLUMN_CURRENCY_CODE = "currency_code";
        public static final String COLUMN_EXCHANGE_RATE = "exchange_rate";
        public static final String COLUMN_EXCHANGE_RATE_DATE = "exchange_rate_date";
        public static final String COLUMN_ORIGINAL_SUBTOTAL = "original_subtotal";
        public static final String COLUMN_CONVERTED_SUBTOTAL = "converted_subtotal";
        public static final String COLUMN_SERVICE_FEE_BPS = "service_fee_bps";
        public static final String COLUMN_CREATED_AT = "created_at";
        public static final String COLUMN_UPDATED_AT = "updated_at";

        private OrderEntry() {
        }
    }

    // =========================
    // ORDER ITEMS
    // =========================
    public static final class OrderItemEntry implements BaseColumns {
        public static final String TABLE_NAME = "order_items";

        public static final String COLUMN_SUB_ORDER_ID = "sub_order_id";
        public static final String COLUMN_PRODUCT_ID = "product_id";
        public static final String COLUMN_PRODUCT_NAME = "product_name";
        public static final String COLUMN_UNIT_PRICE = "unit_price";
        public static final String COLUMN_QUANTITY = "quantity";
        public static final String COLUMN_SUBTOTAL = "subtotal";
        public static final String COLUMN_ORIGINAL_UNIT_PRICE = "original_unit_price";
        public static final String COLUMN_CONVERTED_UNIT_PRICE = "converted_unit_price";

        private OrderItemEntry() {
        }
    }

    // =========================
    // PAYMENTS
    // =========================
    public static final class PaymentEntry implements BaseColumns {
        public static final String TABLE_NAME = "payments";

        public static final String COLUMN_PARENT_ORDER_ID = "parent_order_id";
        public static final String COLUMN_PAYMENT_TYPE = "payment_type";
        public static final String COLUMN_AMOUNT = "amount";
        public static final String COLUMN_PAYMENT_METHOD = "payment_method";
        public static final String COLUMN_PROOF_IMAGE_PATH = "proof_image_path";
        public static final String COLUMN_STATUS = "status";
        public static final String COLUMN_PAID_AT = "paid_at";
        public static final String COLUMN_CREATED_AT = "created_at";

        private PaymentEntry() {
        }
    }

    // =========================
    // NOTIFICATIONS
    // =========================
    public static final class NotificationEntry implements BaseColumns {
        public static final String TABLE_NAME = "notifications";

        public static final String COLUMN_USER_ID = "user_id";
        public static final String COLUMN_TITLE = "title";
        public static final String COLUMN_MESSAGE = "message";
        public static final String COLUMN_TYPE = "type";
        public static final String COLUMN_REFERENCE_ID = "reference_id";
        public static final String COLUMN_IS_READ = "is_read";
        public static final String COLUMN_CREATED_AT = "created_at";

        private NotificationEntry() {
        }
    }
}
