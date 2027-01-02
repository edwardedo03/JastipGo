package com.uas.jastipgo;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.uas.jastipgo.repositories.OrderRepository;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class RemainderGateTest {
    @Test public void openOnlyWhenEveryActiveSubOrderIsPurchased() {
        assertTrue(OrderRepository.allPurchased(Arrays.asList("PURCHASED", "IN_TRANSIT", "COMPLETED")));
        assertFalse(OrderRepository.allPurchased(Arrays.asList("PURCHASED", "PROCESSING")));
        assertFalse(OrderRepository.allPurchased(Arrays.asList("WAITING_PROCESSING")));
    }

    @Test public void cancelledSubOrdersAreIgnoredButCannotOpenPaymentAlone() {
        assertTrue(OrderRepository.allPurchased(Arrays.asList("CANCELLED", "PURCHASED")));
        assertFalse(OrderRepository.allPurchased(Arrays.asList("CANCELLED")));
        assertFalse(OrderRepository.allPurchased(Collections.<String>emptyList()));
    }

    @Test public void refundOnlyAfterDpAndBeforePurchase() {
        assertTrue(OrderRepository.canRefund("WAITING_PROCESSING", "WAITING_FULL_PAYMENT"));
        assertTrue(OrderRepository.canRefund("PROCESSING", "WAITING_FULL_PAYMENT"));
        assertFalse(OrderRepository.canRefund("PURCHASED", "WAITING_FULL_PAYMENT"));
        assertFalse(OrderRepository.canRefund("CANCELLED", "WAITING_FULL_PAYMENT"));
        assertFalse(OrderRepository.canRefund("WAITING_PAYMENT", "DP_PENDING_VERIFICATION"));
        assertFalse(OrderRepository.canRefund("PROCESSING", "FULL_PAYMENT_PENDING_VERIFICATION"));
    }

    @Test public void shipOnlyAfterRemainderIsVerified() {
        assertTrue(OrderRepository.canShip("PAID"));
        assertFalse(OrderRepository.canShip("WAITING_FULL_PAYMENT"));
        assertFalse(OrderRepository.canShip("FULL_PAYMENT_PENDING_VERIFICATION"));
    }
}
