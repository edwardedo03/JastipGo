package com.uas.jastipgo.repositories;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.models.PaymentModel;

import java.util.ArrayList;
import java.util.List;

public class PaymentRepository {
    private final DatabaseHelper helper;
    public PaymentRepository(DatabaseHelper helper) { this.helper = helper; }

    public List<PaymentModel> getPayments(long parentOrderId, long buyerId) {
        List<PaymentModel> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery("SELECT p._id,p.parent_order_id,p.amount,p.payment_type,p.payment_method,p.proof_image_path,p.status,p.created_at "
                + "FROM payments p JOIN parent_orders o ON o._id=p.parent_order_id WHERE p.parent_order_id=? AND o.buyer_id=? ORDER BY p._id",
                new String[]{String.valueOf(parentOrderId), String.valueOf(buyerId)})) {
            while (c.moveToNext()) result.add(new PaymentModel(c.getLong(0), c.getLong(1), c.getLong(2), c.getString(3), c.getString(4), c.getString(5), c.getString(6), c.getString(7)));
        }
        return result;
    }

    public boolean submitProof(long parentOrderId, long buyerId, String type, String method, String proofPath) {
        if (parentOrderId <= 0 || buyerId <= 0 || proofPath == null || proofPath.trim().isEmpty()
                || (!"DP".equals(type) && !"REMAINDER".equals(type))) return false;
        new OrderRepository(helper).expirePendingOrders();
        SQLiteDatabase db = helper.getWritableDatabase(); db.beginTransaction();
        try {
            long amount; String paymentStatus; long verified; long remaining;
            try (Cursor c = db.rawQuery("SELECT total_amount,dp_amount,remaining_amount,verified_amount,payment_status FROM parent_orders WHERE _id=? AND buyer_id=?",
                    new String[]{String.valueOf(parentOrderId), String.valueOf(buyerId)})) {
                if (!c.moveToFirst()) return false;
                amount = "DP".equals(type) ? c.getLong(1) : c.getLong(0) - c.getLong(3);
                remaining = c.getLong(2); verified = c.getLong(3); paymentStatus = c.getString(4);
            }
            if ("DP".equals(type) && !"WAITING_DP".equals(paymentStatus)) return false;
            if ("REMAINDER".equals(type) && (!"WAITING_FULL_PAYMENT".equals(paymentStatus)
                    || !new OrderRepository(helper).isReadyForRemainder(parentOrderId))) return false;
            if (amount <= 0) return false;
            long paymentId;
            try (Cursor c = db.query("payments", new String[]{"_id", "status"}, "parent_order_id=? AND payment_type=?",
                    new String[]{String.valueOf(parentOrderId), type}, null, null, null)) {
                if (c.moveToFirst()) {
                    String existingStatus = c.getString(1);
                    if (!"REJECTED".equals(existingStatus) && !"PENDING".equals(existingStatus)) return false;
                    paymentId = c.getLong(0);
                    ContentValues update = new ContentValues(); update.put("amount", amount); update.put("payment_method", method);
                    update.put("proof_image_path", proofPath); update.put("status", "PENDING");
                    if ("REJECTED".equals(existingStatus)) update.putNull("paid_at");
                    update.put("created_at", OrderRepository.now());
                    db.update("payments", update, "_id=?", new String[]{String.valueOf(paymentId)});
                } else {
                    ContentValues values = new ContentValues(); values.put("parent_order_id", parentOrderId); values.put("payment_type", type);
                    values.put("amount", amount); values.put("payment_method", method); values.put("proof_image_path", proofPath);
                    values.put("status", "PENDING"); values.put("created_at", OrderRepository.now());
                    paymentId = db.insertOrThrow("payments", null, values);
                }
            }
            ContentValues proof = new ContentValues(); proof.put("payment_id", paymentId); proof.put("proof_image_path", proofPath); proof.put("created_at", OrderRepository.now());
            db.insertOrThrow("payment_proofs", null, proof);
            ContentValues parent = new ContentValues(); parent.put("payment_status", "DP".equals(type) ? "DP_PENDING_VERIFICATION" : "FULL_PAYMENT_PENDING_VERIFICATION");
            parent.put("updated_at", OrderRepository.now());
            db.update("parent_orders", parent, "_id=? AND buyer_id=?", new String[]{String.valueOf(parentOrderId), String.valueOf(buyerId)});
            db.setTransactionSuccessful(); return true;
        } finally { db.endTransaction(); }
    }

    public boolean verifyPayment(long paymentId) { return updatePaymentStatus(paymentId, "VERIFIED"); }
    public boolean rejectPayment(long paymentId) { return updatePaymentStatus(paymentId, "REJECTED"); }

    private boolean updatePaymentStatus(long paymentId, String status) {
        SQLiteDatabase db = helper.getWritableDatabase(); db.beginTransaction();
        try {
            long parentId, amount; String type;
            try (Cursor c = db.query("payments", new String[]{"parent_order_id", "amount", "payment_type", "status"}, "_id=?",
                    new String[]{String.valueOf(paymentId)}, null, null, null)) {
                if (!c.moveToFirst() || !"PENDING".equals(c.getString(3))) return false;
                parentId=c.getLong(0); amount=c.getLong(1); type=c.getString(2);
            }
            ContentValues payment = new ContentValues(); payment.put("status", status);
            if ("VERIFIED".equals(status)) payment.put("paid_at", OrderRepository.now());
            db.update("payments", payment, "_id=? AND status='PENDING'", new String[]{String.valueOf(paymentId)});
            try (Cursor c = db.query("parent_orders", new String[]{"total_amount", "dp_amount", "verified_amount", "remaining_amount"}, "_id=?",
                    new String[]{String.valueOf(parentId)}, null, null, null)) {
                if (!c.moveToFirst()) return false;
                long verified = c.getLong(2) + ("VERIFIED".equals(status) ? amount : 0);
                String paymentStatus = "REJECTED".equals(status) ? ("DP".equals(type) ? "WAITING_DP" : "WAITING_FULL_PAYMENT")
                        : verified >= c.getLong(0) ? "PAID"
                        : verified >= c.getLong(1) ? "WAITING_FULL_PAYMENT" : "DP_PAID";
                ContentValues parent = new ContentValues(); parent.put("verified_amount", verified); parent.put("payment_status", paymentStatus);
                if ("REJECTED".equals(status) && "DP".equals(type)) parent.put("order_status", "WAITING_PAYMENT");
                else if ("VERIFIED".equals(status) && "DP".equals(type)) {
                    parent.put("order_status", "PROCESSING");
                    parent.put("stock_reservation_status", "COMMITTED");
                }
                parent.put("updated_at", OrderRepository.now());
                db.update("parent_orders", parent, "_id=?", new String[]{String.valueOf(parentId)});
                if ("VERIFIED".equals(status) && "DP".equals(type)) {
                    ContentValues sub = new ContentValues(); sub.put("status", "WAITING_PROCESSING"); sub.put("updated_at", OrderRepository.now());
                    db.update("orders", sub, "parent_order_id=? AND status='WAITING_PAYMENT'", new String[]{String.valueOf(parentId)});
                }
            }
            db.setTransactionSuccessful(); return true;
        } finally { db.endTransaction(); }
    }
}
