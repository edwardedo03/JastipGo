package com.uas.jastipgo.repositories;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.CartItemModel;
import com.uas.jastipgo.models.OrderModel;
import com.uas.jastipgo.models.OrderItemModel;
import com.uas.jastipgo.models.SubOrderModel;
import com.uas.jastipgo.utils.CheckoutCostCalculator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class OrderRepository {
    private final DatabaseHelper helper;
    public OrderRepository(DatabaseHelper helper) { this.helper = helper; }

    public static final class SubOrderDraft {
        public final long tripId, jastiperId, originalSubtotal;
        public final String shippingAddress, currencyCode, exchangeRateDate, jastipDeadline;
        public final BigDecimal exchangeRate;
        public final int serviceFeeBps;
        public final CheckoutCostCalculator.TripCost cost;
        public final List<CartItemModel> items;
        public SubOrderDraft(long tripId, long jastiperId, String shippingAddress, String currencyCode,
                             BigDecimal exchangeRate, String exchangeRateDate, long originalSubtotal,
                             int serviceFeeBps, String jastipDeadline, CheckoutCostCalculator.TripCost cost,
                             List<CartItemModel> items) {
            this.tripId=tripId; this.jastiperId=jastiperId; this.shippingAddress=shippingAddress;
            this.currencyCode=currencyCode; this.exchangeRate=exchangeRate; this.exchangeRateDate=exchangeRateDate;
            this.originalSubtotal=originalSubtotal; this.serviceFeeBps=serviceFeeBps;
            this.jastipDeadline=jastipDeadline; this.cost=cost; this.items=items;
        }
    }
    public static final class CreateResult {
        public final long orderId; public final String error; public final boolean alreadyExists;
        private CreateResult(long orderId, String error) { this(orderId,error,false); }
        private CreateResult(long orderId, String error, boolean alreadyExists) { this.orderId=orderId; this.error=error; this.alreadyExists=alreadyExists; }
        public boolean isSuccess() { return orderId > 0; }
    }

    public long getParentOrderForWishlistOffer(long offerId,long buyerId) {
        try(Cursor c=helper.getReadableDatabase().rawQuery("SELECT parent_order_id FROM orders WHERE source_type='WISHLIST' AND wishlist_offer_id=? AND buyer_id=?",
                new String[]{String.valueOf(offerId),String.valueOf(buyerId)})){return c.moveToFirst()?c.getLong(0):-1;}
    }

    public CreateResult createWishlistOrder(long buyerId,long offerId,String orderNumber,String address) {
        if(buyerId<=0||offerId<=0||orderNumber==null||orderNumber.trim().isEmpty()||address==null||address.trim().isEmpty())
            return new CreateResult(-1,"Data checkout Wishlist tidak lengkap.");
        SQLiteDatabase db=helper.getWritableDatabase();db.beginTransaction();
        try {
            long wishlistId,jastiperId,originalPrice,productPriceIdr,serviceFee,total;String product,currency,rate;
            try(Cursor c=db.rawQuery("SELECT w._id,o.jastiper_id,w.product_name,o.product_price_original,o.currency_code,o.exchange_rate,"
                    +"o.product_price_idr,o.service_fee,o.offered_price FROM wishlist_offers o JOIN wishlists w ON w._id=o.wishlist_id "
                    +"WHERE o._id=? AND w.buyer_id=? AND o.status='ACCEPTED' AND w.status='COMPLETED'",
                    new String[]{String.valueOf(offerId),String.valueOf(buyerId)})){
                if(!c.moveToFirst())return new CreateResult(-1,"Penawaran tidak diterima atau tidak lagi dapat dibeli.");
                wishlistId=c.getLong(0);jastiperId=c.getLong(1);product=c.getString(2);originalPrice=c.getLong(3);currency=c.getString(4);
                rate=c.getString(5);productPriceIdr=c.getLong(6);serviceFee=c.getLong(7);total=c.getLong(8);
            }
            long expectedTotal=Math.addExact(productPriceIdr,serviceFee);
            if(total<=0||total!=expectedTotal||rate==null||rate.trim().isEmpty())return new CreateResult(-1,"Rincian harga penawaran tidak valid.");
            try(Cursor existing=db.rawQuery("SELECT parent_order_id FROM orders WHERE wishlist_offer_id=?",new String[]{String.valueOf(offerId)})){
                if(existing.moveToFirst())return new CreateResult(existing.getLong(0),null,true);
            }
            String created=now();long deadline=System.currentTimeMillis()+30L*60L*1000L;
            long dp=BigDecimal.valueOf(total).divide(BigDecimal.valueOf(2),0,RoundingMode.HALF_UP).longValueExact();
            ContentValues parent=new ContentValues();parent.put("buyer_id",buyerId);parent.put("order_number",orderNumber.trim());
            parent.put("total_amount",total);parent.put("dp_amount",dp);parent.put("remaining_amount",total-dp);parent.put("verified_amount",0);
            parent.put("payment_status","WAITING_DP");parent.put("order_status","WAITING_PAYMENT");parent.put("created_at",created);
            parent.put("payment_deadline",timestamp(deadline));parent.put("updated_at",created);parent.put("stock_reservation_status","NOT_REQUIRED");
            long parentId=db.insertOrThrow("parent_orders",null,parent);
            ContentValues sub=new ContentValues();sub.put("parent_order_id",parentId);sub.put("order_number",orderNumber.trim()+"-01");
            sub.put("buyer_id",buyerId);sub.put("jastiper_id",jastiperId);sub.putNull("trip_id");sub.put("source_type","WISHLIST");
            sub.put("wishlist_id",wishlistId);sub.put("wishlist_offer_id",offerId);sub.put("shipping_address",address.trim());
            sub.put("subtotal",productPriceIdr);sub.put("service_fee",serviceFee);sub.put("shipping_fee",0);sub.put("total_amount",total);
            sub.put("dp_amount",dp);sub.put("remaining_amount",total-dp);sub.put("status","WAITING_PAYMENT");sub.put("currency_code",currency);
            sub.put("exchange_rate",rate);sub.put("original_subtotal",originalPrice);sub.put("converted_subtotal",productPriceIdr);
            sub.put("service_fee_bps",0);sub.put("created_at",created);sub.put("updated_at",created);
            long subId=db.insertOrThrow("orders",null,sub);
            ContentValues item=new ContentValues();item.put("sub_order_id",subId);item.putNull("product_id");item.put("product_name",product);
            item.put("unit_price",productPriceIdr);item.put("quantity",1);item.put("subtotal",productPriceIdr);
            item.put("original_unit_price",originalPrice);item.put("converted_unit_price",productPriceIdr);db.insertOrThrow("order_items",null,item);
            db.setTransactionSuccessful();return new CreateResult(parentId,null);
        }catch(RuntimeException e){return new CreateResult(-1,e.getMessage()==null?"Checkout Wishlist gagal.":e.getMessage());}
        finally{db.endTransaction();}
    }

    public CreateResult createParentOrder(long buyerId, String orderNumber, String address, List<SubOrderDraft> drafts) {
        if (buyerId <= 0 || orderNumber == null || orderNumber.trim().isEmpty() || address == null
                || address.trim().isEmpty() || drafts == null || drafts.isEmpty()) return new CreateResult(-1, "Data checkout tidak lengkap.");
        SQLiteDatabase db = helper.getWritableDatabase();
        String created = now();
        long nowMillis = System.currentTimeMillis();
        long deadline = nowMillis + 30L * 60L * 1000L;
        try {
            for (SubOrderDraft draft : drafts) {
                if (draft.cost == null || draft.items == null || draft.items.isEmpty()) return new CreateResult(-1, "Data produk atau biaya tidak valid.");
                long tripDeadline = parseTripDeadline(draft.jastipDeadline);
                if (tripDeadline <= nowMillis) return new CreateResult(-1, "Deadline salah satu trip sudah lewat.");
                deadline = Math.min(deadline, tripDeadline);
            }
            if (deadline <= nowMillis) return new CreateResult(-1, "Waktu pembayaran sudah melewati deadline trip.");
            db.beginTransaction();
            ContentValues parent = new ContentValues();
            parent.put("buyer_id", buyerId); parent.put("order_number", orderNumber);
            long total = 0, dp = 0;
            for (SubOrderDraft d : drafts) { total = Math.addExact(total, d.cost.getTotal()); dp = Math.addExact(dp, d.cost.getDownPayment()); }
            parent.put("total_amount", total); parent.put("dp_amount", dp); parent.put("remaining_amount", total-dp);
            parent.put("verified_amount", 0); parent.put("payment_status", "WAITING_DP");
            parent.put("order_status", "WAITING_PAYMENT"); parent.put("created_at", created);
            parent.put("payment_deadline", timestamp(deadline)); parent.put("updated_at", created);
            parent.put("stock_reservation_status", "RESERVED");
            long parentId = db.insertOrThrow("parent_orders", null, parent);
            int subIndex = 1;
            for (SubOrderDraft draft : drafts) {
                validateTrip(db, draft, nowMillis);
                ContentValues sub = new ContentValues();
                sub.put("parent_order_id", parentId); sub.put("order_number", orderNumber + "-" + String.format(Locale.US, "%02d", subIndex++));
                sub.put("buyer_id", buyerId); sub.put("jastiper_id", draft.jastiperId); sub.put("trip_id", draft.tripId);
                sub.put("shipping_address", draft.shippingAddress); sub.put("subtotal", draft.cost.getSubtotal());
                sub.put("service_fee", draft.cost.getServiceFee()); sub.put("shipping_fee", draft.cost.getShippingFee());
                sub.put("total_amount", draft.cost.getTotal()); sub.put("dp_amount", draft.cost.getDownPayment());
                sub.put("remaining_amount", draft.cost.getTotal()-draft.cost.getDownPayment());
                sub.put("status", "WAITING_PAYMENT"); sub.put("currency_code", draft.currencyCode);
                sub.put("exchange_rate", draft.exchangeRate.toPlainString()); sub.put("exchange_rate_date", draft.exchangeRateDate);
                sub.put("original_subtotal", draft.originalSubtotal); sub.put("converted_subtotal", draft.cost.getSubtotal());
                sub.put("service_fee_bps", draft.serviceFeeBps); sub.put("created_at", created); sub.put("updated_at", created);
                long subId = db.insertOrThrow("orders", null, sub);
                for (CartItemModel item : draft.items) reserveAndSnapshot(db, subId, buyerId, item, draft);
            }
            for (SubOrderDraft draft : drafts) for (CartItemModel item : draft.items) {
                db.delete("cart_items", "_id = ? AND cart_id IN (SELECT _id FROM carts WHERE buyer_id = ?)",
                        new String[]{String.valueOf(item.getCartItemId()), String.valueOf(buyerId)});
            }
            db.setTransactionSuccessful();
            return new CreateResult(parentId, null);
        } catch (RuntimeException exception) {
            return new CreateResult(-1, exception.getMessage() == null ? "Checkout gagal. Stok mungkin berubah; periksa keranjang." : exception.getMessage());
        } finally {
            if (db.inTransaction()) db.endTransaction();
        }
    }

    private void validateTrip(SQLiteDatabase db, SubOrderDraft draft, long now) {
        try (Cursor c = db.rawQuery("SELECT status, jastiper_id, jastip_deadline, currency_code, service_fee_bps FROM trips WHERE _id = ?",
                new String[]{String.valueOf(draft.tripId)})) {
            if (!c.moveToFirst() || !"OPEN".equals(c.getString(0)) || c.getLong(1) != draft.jastiperId
                    || parseTripDeadline(c.getString(2)) <= now) throw new IllegalStateException("Trip tidak lagi tersedia atau deadline sudah lewat.");
            if (!draft.jastipDeadline.equals(c.getString(2))) throw new IllegalStateException("Deadline trip berubah. Muat ulang Checkout.");
            if (!draft.currencyCode.equals(c.getString(3)) || draft.serviceFeeBps != c.getInt(4))
                throw new IllegalStateException("Biaya atau mata uang trip berubah. Muat ulang Checkout.");
        }
    }

    private void reserveAndSnapshot(SQLiteDatabase db, long subId, long buyerId, CartItemModel item, SubOrderDraft draft) {
        if (item.getQuantity() <= 0 || item.getProductId() <= 0) throw new IllegalStateException("Kuantitas produk tidak valid.");
        try (Cursor cart = db.rawQuery("SELECT ci.quantity,ci.product_id FROM cart_items ci JOIN carts c ON c._id=ci.cart_id WHERE ci._id=? AND c.buyer_id=?",
                new String[]{String.valueOf(item.getCartItemId()), String.valueOf(buyerId)})) {
            if (!cart.moveToFirst() || cart.getInt(0) != item.getQuantity() || cart.getLong(1) != item.getProductId()) {
                throw new IllegalStateException("Keranjang berubah. Muat ulang Checkout.");
            }
        }
        try (Cursor c = db.rawQuery("SELECT p.product_name,p.price,p.stock,p.status,p.trip_id,t.status,t.jastiper_id FROM products p JOIN trips t ON t._id=p.trip_id WHERE p._id=?",
                new String[]{String.valueOf(item.getProductId())})) {
            if (!c.moveToFirst() || c.getLong(4) != draft.tripId || c.getLong(6) != draft.jastiperId
                    || !"ACTIVE".equals(c.getString(3)) || !"OPEN".equals(c.getString(5)) || c.getInt(2) < item.getQuantity()
                    || c.getInt(1) != item.getProductPrice()) throw new IllegalStateException("Stok atau harga produk berubah. Muat ulang Checkout.");
            ContentValues stock = new ContentValues();
            stock.put("stock", c.getInt(2)-item.getQuantity());
            int changed = db.update("products", stock, "_id = ? AND stock >= ? AND status = 'ACTIVE'",
                    new String[]{String.valueOf(item.getProductId()), String.valueOf(item.getQuantity())});
            if (changed != 1) throw new IllegalStateException("Stok tidak mencukupi.");
            long originalUnit = item.getProductPrice();
            long convertedUnit = BigDecimal.valueOf(originalUnit).multiply(draft.exchangeRate).setScale(0, java.math.RoundingMode.HALF_UP).longValueExact();
            ContentValues row = new ContentValues(); row.put("sub_order_id", subId); row.put("product_id", item.getProductId());
            row.put("product_name", c.getString(0)); row.put("unit_price", convertedUnit); row.put("quantity", item.getQuantity());
            row.put("subtotal", Math.multiplyExact(convertedUnit, item.getQuantity())); row.put("original_unit_price", originalUnit);
            row.put("converted_unit_price", convertedUnit); db.insertOrThrow("order_items", null, row);
        }
    }

    public void expirePendingOrders() {
        SQLiteDatabase db = helper.getWritableDatabase(); db.beginTransaction();
        try (Cursor c = db.query("parent_orders", new String[]{"_id"}, "payment_status = 'WAITING_DP' AND payment_deadline < ?",
                new String[]{now()}, null, null, null)) {
            List<Long> expired = new ArrayList<>(); while (c.moveToNext()) expired.add(c.getLong(0));
            for (long id : expired) {
                ContentValues update = new ContentValues(); update.put("payment_status", "EXPIRED");
                update.put("order_status", "EXPIRED"); update.put("updated_at", now());
                db.update("parent_orders", update, "_id = ? AND payment_status = 'WAITING_DP'", new String[]{String.valueOf(id)});
                db.update("orders", status("CANCELLED"), "parent_order_id = ?", new String[]{String.valueOf(id)});
                releaseStock(db, id);
            }
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }

    public boolean releaseStock(long parentOrderId) {
        SQLiteDatabase db = helper.getWritableDatabase(); boolean own = !db.inTransaction(); if (own) db.beginTransaction();
        try { boolean changed = releaseStock(db, parentOrderId); if (own) db.setTransactionSuccessful(); return changed; }
        finally { if (own) db.endTransaction(); }
    }
    private boolean releaseStock(SQLiteDatabase db, long parentId) {
        ContentValues values = new ContentValues(); values.put("stock_reservation_status", "RELEASED");
        int changed = db.update("parent_orders", values, "_id = ? AND stock_reservation_status = 'RESERVED'", new String[]{String.valueOf(parentId)});
        if (changed != 1) return false;
        try (Cursor c = db.rawQuery("SELECT oi.product_id,SUM(oi.quantity) FROM order_items oi JOIN orders o ON o._id=oi.sub_order_id WHERE o.parent_order_id=? AND oi.product_id IS NOT NULL GROUP BY oi.product_id", new String[]{String.valueOf(parentId)})) {
            while (c.moveToNext()) {
                db.execSQL("UPDATE products SET stock = stock + ? WHERE _id = ?", new Object[]{c.getLong(1), c.getLong(0)});
            }
        }
        return true;
    }

    public OrderModel getParentOrder(long orderId, long buyerId) {
        try (Cursor c = helper.getReadableDatabase().query("parent_orders", null, "_id = ? AND buyer_id = ?",
                new String[]{String.valueOf(orderId), String.valueOf(buyerId)}, null, null, null)) {
            return c.moveToFirst() ? parent(c) : null;
        }
    }
    public List<OrderModel> getOrdersByBuyer(long buyerId) { return parents("buyer_id = ?", new String[]{String.valueOf(buyerId)}); }
    public List<SubOrderModel> getSubOrders(long parentId, long buyerId) {
        return subOrders("parent_order_id = ? AND buyer_id = ?", new String[]{String.valueOf(parentId), String.valueOf(buyerId)});
    }
    public List<SubOrderModel> getSubOrdersByJastiper(long jastiperId) { return subOrders("jastiper_id = ?", new String[]{String.valueOf(jastiperId)}); }
    public SubOrderModel getSubOrder(long subId, long jastiperId) {
        List<SubOrderModel> list = subOrders("_id = ? AND jastiper_id = ?", new String[]{String.valueOf(subId), String.valueOf(jastiperId)});
        return list.isEmpty() ? null : list.get(0);
    }
    public String getTripLabel(long tripId) {
        try (Cursor c = helper.getReadableDatabase().rawQuery("SELECT destination,country FROM trips WHERE _id=?", new String[]{String.valueOf(tripId)})) {
            return c.moveToFirst() ? c.getString(0) + ", " + c.getString(1) : "Trip #" + tripId;
        }
    }
    public String getSubOrderLabel(SubOrderModel sub) {
        if (sub == null) return "Pesanan";
        if (!"WISHLIST".equals(sub.getSourceType())) return getTripLabel(sub.getTripId());
        try (Cursor c = helper.getReadableDatabase().query("wishlists", new String[]{"product_name"}, "_id=?",
                new String[]{String.valueOf(sub.getWishlistId())}, null, null, null)) {
            return c.moveToFirst() ? "Wishlist · " + c.getString(0) : "Wishlist";
        }
    }
    public String getUserName(long userId) {
        try (Cursor c = helper.getReadableDatabase().query("users", new String[]{"full_name"}, "_id=?", new String[]{String.valueOf(userId)}, null, null, null)) {
            return c.moveToFirst() ? c.getString(0) : "-";
        }
    }
    public long getParentIdForSubOrder(long subId, long jastiperId) {
        try (Cursor c = helper.getReadableDatabase().query("orders", new String[]{"parent_order_id"}, "_id=? AND jastiper_id=?", new String[]{String.valueOf(subId), String.valueOf(jastiperId)}, null, null, null)) {
            return c.moveToFirst() ? c.getLong(0) : -1;
        }
    }
    public String getParentOrderNumberForSubOrder(long subId, long jastiperId) {
        try (Cursor c = helper.getReadableDatabase().rawQuery("SELECT p.order_number FROM orders o JOIN parent_orders p ON p._id=o.parent_order_id WHERE o._id=? AND o.jastiper_id=?", new String[]{String.valueOf(subId),String.valueOf(jastiperId)})) { return c.moveToFirst() ? c.getString(0) : "-"; }
    }
    public String getParentPaymentStatusForSubOrder(long subId, long jastiperId) {
        try (Cursor c = helper.getReadableDatabase().rawQuery("SELECT p.payment_status FROM orders o JOIN parent_orders p ON p._id=o.parent_order_id WHERE o._id=? AND o.jastiper_id=?", new String[]{String.valueOf(subId),String.valueOf(jastiperId)})) { return c.moveToFirst() ? c.getString(0) : ""; }
    }
    public long getBuyerIdForSubOrder(long subId, long jastiperId) {
        try (Cursor c = helper.getReadableDatabase().query("orders", new String[]{"buyer_id"}, "_id=? AND jastiper_id=?", new String[]{String.valueOf(subId),String.valueOf(jastiperId)}, null, null, null)) { return c.moveToFirst() ? c.getLong(0) : -1; }
    }
    public List<OrderItemModel> getItemsForBuyer(long subId, long buyerId) {
        return items("sub_order_id = ? AND sub_order_id IN (SELECT _id FROM orders WHERE buyer_id = ?)",
                new String[]{String.valueOf(subId), String.valueOf(buyerId)});
    }
    public List<OrderItemModel> getItemsForJastiper(long subId, long jastiperId) {
        return items("sub_order_id = ? AND sub_order_id IN (SELECT _id FROM orders WHERE jastiper_id = ?)",
                new String[]{String.valueOf(subId), String.valueOf(jastiperId)});
    }
    private List<OrderItemModel> items(String where, String[] args) {
        List<OrderItemModel> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().query("order_items", null, where, args, null, null, "_id")) {
            while (c.moveToNext()) result.add(new OrderItemModel(c.getLong(c.getColumnIndexOrThrow("_id")), c.getLong(c.getColumnIndexOrThrow("sub_order_id")),
                    c.isNull(c.getColumnIndexOrThrow("product_id")) ? 0 : c.getLong(c.getColumnIndexOrThrow("product_id")), c.getString(c.getColumnIndexOrThrow("product_name")),
                    c.getLong(c.getColumnIndexOrThrow("unit_price")), c.getLong(c.getColumnIndexOrThrow("quantity")), c.getLong(c.getColumnIndexOrThrow("subtotal")),
                    c.getLong(c.getColumnIndexOrThrow("original_unit_price")), c.getLong(c.getColumnIndexOrThrow("converted_unit_price"))));
        } return result;
    }
    public boolean updateSubOrderStatus(long subId, long jastiperId, String status) {
        if (!"PROCESSING".equals(status) && !"PURCHASED".equals(status) && !"IN_TRANSIT".equals(status) && !"COMPLETED".equals(status)) return false;
        SQLiteDatabase db = helper.getWritableDatabase(); db.beginTransaction();
        try (Cursor c = db.rawQuery("SELECT o.parent_order_id,p.payment_status,o.status FROM orders o JOIN parent_orders p ON p._id=o.parent_order_id WHERE o._id=? AND o.jastiper_id=?", new String[]{String.valueOf(subId),String.valueOf(jastiperId)})) {
            if (!c.moveToFirst() || (!"DP_PAID".equals(c.getString(1)) && !"WAITING_FULL_PAYMENT".equals(c.getString(1)) && !"FULL_PAYMENT_PENDING_VERIFICATION".equals(c.getString(1)) && !"PAID".equals(c.getString(1)))) return false;
            String old = c.getString(2); if (!validTransition(old, status)) return false;
            if ("IN_TRANSIT".equals(status) && !canShip(c.getString(1))) return false;
            ContentValues values = status(status); values.put("updated_at", now());
            int changed = db.update("orders", values, "_id=? AND jastiper_id=?", new String[]{String.valueOf(subId),String.valueOf(jastiperId)});
            if (changed != 1) return false;
            if ("COMPLETED".equals(status)) closeParentIfDone(db, String.valueOf(c.getLong(0)));
            db.setTransactionSuccessful(); return true;
        } finally { db.endTransaction(); }
    }
    public boolean cancelPendingOrder(long parentId, long buyerId) {
        SQLiteDatabase db = helper.getWritableDatabase(); db.beginTransaction();
        try {
            ContentValues parent = new ContentValues(); parent.put("payment_status", "CANCELLED"); parent.put("order_status", "CANCELLED"); parent.put("updated_at", now());
            int changed = db.update("parent_orders", parent, "_id=? AND buyer_id=? AND payment_status='WAITING_DP' AND order_status='WAITING_PAYMENT'",
                    new String[]{String.valueOf(parentId),String.valueOf(buyerId)});
            if (changed != 1) return false;
            ContentValues sub = status("CANCELLED"); db.update("orders", sub, "parent_order_id=?", new String[]{String.valueOf(parentId)});
            releaseStock(db,parentId); db.setTransactionSuccessful(); return true;
        } finally { db.endTransaction(); }
    }
    private List<OrderModel> parents(String where, String[] args) {
        List<OrderModel> result = new ArrayList<>(); try (Cursor c = helper.getReadableDatabase().query("parent_orders", null, where, args, null, null, "created_at DESC")) { while (c.moveToNext()) result.add(parent(c)); } return result;
    }
    private List<SubOrderModel> subOrders(String where, String[] args) {
        List<SubOrderModel> result = new ArrayList<>(); try (Cursor c = helper.getReadableDatabase().query("orders", null, where, args, null, null, "_id")) {
            while (c.moveToNext()) result.add(new SubOrderModel(c.getLong(c.getColumnIndexOrThrow("_id")), c.getLong(c.getColumnIndexOrThrow("parent_order_id")),
                    c.isNull(c.getColumnIndexOrThrow("trip_id"))?0:c.getLong(c.getColumnIndexOrThrow("trip_id")), c.getLong(c.getColumnIndexOrThrow("jastiper_id")),
                    c.getString(c.getColumnIndexOrThrow("source_type")), c.isNull(c.getColumnIndexOrThrow("wishlist_id"))?0:c.getLong(c.getColumnIndexOrThrow("wishlist_id")),
                    c.isNull(c.getColumnIndexOrThrow("wishlist_offer_id"))?0:c.getLong(c.getColumnIndexOrThrow("wishlist_offer_id")), c.getString(c.getColumnIndexOrThrow("order_number")),
                    c.getString(c.getColumnIndexOrThrow("shipping_address")), c.getLong(c.getColumnIndexOrThrow("subtotal")), c.getLong(c.getColumnIndexOrThrow("service_fee")),
                    c.getLong(c.getColumnIndexOrThrow("shipping_fee")), c.getLong(c.getColumnIndexOrThrow("total_amount")), c.getLong(c.getColumnIndexOrThrow("dp_amount")),
                    c.getLong(c.getColumnIndexOrThrow("remaining_amount")), c.getString(c.getColumnIndexOrThrow("status")),
                    c.getString(c.getColumnIndexOrThrow("currency_code")), c.getString(c.getColumnIndexOrThrow("created_at")),
                    c.getString(c.getColumnIndexOrThrow("updated_at")), c.getString(c.getColumnIndexOrThrow("exchange_rate")),
                    c.getString(c.getColumnIndexOrThrow("exchange_rate_date")), c.getLong(c.getColumnIndexOrThrow("original_subtotal")),
                    c.getLong(c.getColumnIndexOrThrow("converted_subtotal")), c.getLong(c.getColumnIndexOrThrow("service_fee_bps"))));
        } return result;
    }
    private OrderModel parent(Cursor c) { return new OrderModel(c.getLong(c.getColumnIndexOrThrow("_id")), c.getLong(c.getColumnIndexOrThrow("buyer_id")), c.getString(c.getColumnIndexOrThrow("order_number")), c.getLong(c.getColumnIndexOrThrow("total_amount")), c.getLong(c.getColumnIndexOrThrow("dp_amount")), c.getLong(c.getColumnIndexOrThrow("remaining_amount")), c.getLong(c.getColumnIndexOrThrow("verified_amount")), c.getString(c.getColumnIndexOrThrow("payment_status")), c.getString(c.getColumnIndexOrThrow("order_status")), c.getString(c.getColumnIndexOrThrow("created_at")), c.getString(c.getColumnIndexOrThrow("payment_deadline"))); }
    private ContentValues status(String value) { ContentValues v = new ContentValues(); v.put("status", value); v.put("updated_at", now()); return v; }
    private boolean validTransition(String from, String to) { return ("WAITING_PROCESSING".equals(from) && "PROCESSING".equals(to)) || ("PROCESSING".equals(from) && "PURCHASED".equals(to)) || ("PURCHASED".equals(from) && "IN_TRANSIT".equals(to)) || ("IN_TRANSIT".equals(from) && "COMPLETED".equals(to)); }
    /** Pelunasan baru dibuka setelah semua sub-order yang tidak batal sudah dibeli (struk diunggah). */
    public boolean isReadyForRemainder(long parentId) {
        List<String> statuses = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().query("orders", new String[]{"status"}, "parent_order_id=?",
                new String[]{String.valueOf(parentId)}, null, null, null)) {
            while (c.moveToNext()) statuses.add(c.getString(0));
        }
        return allPurchased(statuses);
    }
    public static boolean allPurchased(List<String> statuses) {
        boolean any = false;
        for (String status : statuses) {
            if ("CANCELLED".equals(status)) continue;
            if (!"PURCHASED".equals(status) && !"IN_TRANSIT".equals(status) && !"COMPLETED".equals(status)) return false;
            any = true;
        }
        return any;
    }
    /** Refund sold out hanya setelah DP terverifikasi, sebelum barang dibeli, dan sebelum pelunasan dikirim. */
    public static boolean canRefund(String subStatus, String paymentStatus) {
        return ("WAITING_PROCESSING".equals(subStatus) || "PROCESSING".equals(subStatus))
                && "WAITING_FULL_PAYMENT".equals(paymentStatus);
    }
    /**
     * Barang sold out: batalkan sub-order dan keluarkan nilainya dari pesanan induk (refund DP hanya simulasi).
     * Stok sengaja tidak dikembalikan karena barangnya memang habis.
     */
    public boolean refundSoldOut(long subId, long jastiperId) {
        SQLiteDatabase db = helper.getWritableDatabase(); db.beginTransaction();
        try (Cursor c = db.rawQuery("SELECT o.parent_order_id,o.status,p.payment_status,o.total_amount,o.dp_amount,o.remaining_amount FROM orders o JOIN parent_orders p ON p._id=o.parent_order_id WHERE o._id=? AND o.jastiper_id=?",
                new String[]{String.valueOf(subId), String.valueOf(jastiperId)})) {
            if (!c.moveToFirst() || !canRefund(c.getString(1), c.getString(2))) return false;
            String parentId = String.valueOf(c.getLong(0));
            if (db.update("orders", status("CANCELLED"), "_id=? AND status=?", new String[]{String.valueOf(subId), c.getString(1)}) != 1) return false;
            db.execSQL("UPDATE parent_orders SET total_amount=total_amount-?, dp_amount=dp_amount-?, remaining_amount=remaining_amount-?, verified_amount=verified_amount-?, updated_at=? WHERE _id=?",
                    new Object[]{c.getLong(3), c.getLong(4), c.getLong(5), c.getLong(4), now(), parentId});
            closeParentIfDone(db, parentId);
            db.setTransactionSuccessful(); return true;
        } finally { db.endTransaction(); }
    }
    /** Semua sub-order batal: pesanan dibatalkan. Sisanya selesai semua: pesanan selesai. */
    private void closeParentIfDone(SQLiteDatabase db, String parentId) {
        try (Cursor c = db.rawQuery("SELECT SUM(status!='CANCELLED'), SUM(status NOT IN ('COMPLETED','CANCELLED')) FROM orders WHERE parent_order_id=?", new String[]{parentId})) {
            if (!c.moveToFirst() || c.getLong(1) != 0) return;
            ContentValues parent = new ContentValues(); parent.put("updated_at", now());
            if (c.getLong(0) == 0) { parent.put("payment_status", "CANCELLED"); parent.put("order_status", "CANCELLED"); }
            else parent.put("order_status", "COMPLETED");
            db.update("parent_orders", parent, "_id=?", new String[]{parentId});
        }
    }
    /** Sub-order batal dari pesanan yang DP-nya sudah diterima berarti DP-nya direfund. */
    public boolean isDpVerified(long parentId) {
        try (Cursor c = helper.getReadableDatabase().query("payments", new String[]{"_id"}, "parent_order_id=? AND payment_type='DP' AND status='VERIFIED'",
                new String[]{String.valueOf(parentId)}, null, null, null)) {
            return c.moveToFirst();
        }
    }
    public static final String SHIP_BLOCKED_REASON = "Dalam Perjalanan baru bisa dipilih setelah pelunasan diverifikasi.";
    /** Barang baru boleh dikirim setelah pelunasan diverifikasi, bukan sekadar bukti diunggah. */
    public static boolean canShip(String paymentStatus) { return "PAID".equals(paymentStatus); }
    public static String statusLabel(String status, String paymentStatus) {
        if ("CANCELLED".equals(status)) return "Dibatalkan";
        if ("DP_PENDING_VERIFICATION".equals(paymentStatus)) return "Menunggu Verifikasi DP";
        if ("FULL_PAYMENT_PENDING_VERIFICATION".equals(paymentStatus)) return "Verifikasi Pelunasan";
        if ("WAITING_PAYMENT".equals(status)) return "Menunggu DP";
        if ("WAITING_PROCESSING".equals(status)) return "Siap diproses";
        if ("PROCESSING".equals(status)) return "Dibeli Jastiper";
        if ("PURCHASED".equals(status)) return "Produk dibeli";
        if ("IN_TRANSIT".equals(status)) return "Dalam Perjalanan";
        if ("COMPLETED".equals(status)) return "Selesai";
        return status;
    }
    public static String now() { return timestamp(System.currentTimeMillis()); }
    private static String timestamp(long millis) { SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US); f.setTimeZone(TimeZone.getTimeZone("UTC")); return f.format(new Date(millis)); }
    private static long parseTripDeadline(String value) {
        try { return LocalDate.parse(value).plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()-1; }
        catch (DateTimeParseException e) { throw new IllegalStateException("Format deadline trip tidak valid."); }
    }
}
