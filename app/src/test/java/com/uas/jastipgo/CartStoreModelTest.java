package com.uas.jastipgo;

import static org.junit.Assert.assertEquals;

import com.uas.jastipgo.models.CartProductModel;
import com.uas.jastipgo.models.CartStoreModel;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Collections;

public class CartStoreModelTest {
    @Test
    public void calculatesIdrFeeAndTotalFromConvertedSubtotal() {
        CartProductModel product = new CartProductModel(1, 1, "Item", null, null, 100, 1, 5, "USD");
        CartStoreModel store = new CartStoreModel("Trip", "Info", Collections.singletonList(product), "USD", 1000);
        store.setExchangeRate(new BigDecimal("15000"));

        assertEquals(100, store.getSubtotal());
        assertEquals(1_500_000, store.getConvertedSubtotal());
        assertEquals(150_000, store.getServiceFee());
        assertEquals(1_650_000, store.getTotal());
    }

    @Test(expected = IllegalStateException.class)
    public void doesNotConvertBeforeRateIsAvailable() {
        CartProductModel product = new CartProductModel(1, 1, "Item", null, null, 100, 1, 5, "USD");
        new CartStoreModel("Trip", "Info", Collections.singletonList(product), "USD", 1000).getConvertedSubtotal();
    }
}
