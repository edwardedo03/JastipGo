package com.uas.jastipgo.utils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CheckoutCostCalculatorTest {
    @Test
    public void calculatesAndAggregatesEachTripIncludingShippingInDp() {
        CheckoutCostCalculator.TripCost first = CheckoutCostCalculator.calculate(500_000, 1000, 18_000);
        CheckoutCostCalculator.TripCost second = CheckoutCostCalculator.calculate(300_000, 1000, 20_000);

        assertEquals(50_000, first.getServiceFee());
        assertEquals(568_000, first.getTotal());
        assertEquals(284_000, first.getDownPayment());
        assertEquals(30_000, second.getServiceFee());
        assertEquals(350_000, second.getTotal());
        assertEquals(175_000, second.getDownPayment());
        assertEquals(800_000, first.getSubtotal() + second.getSubtotal());
        assertEquals(80_000, first.getServiceFee() + second.getServiceFee());
        assertEquals(38_000, first.getShippingFee() + second.getShippingFee());
        assertEquals(918_000, first.getTotal() + second.getTotal());
        assertEquals(459_000, first.getDownPayment() + second.getDownPayment());
    }

    @Test
    public void changingShippingRecalculatesTripTotalAndDownPayment() {
        CheckoutCostCalculator.TripCost first = CheckoutCostCalculator.calculate(500_000, 1000, 15_000);
        CheckoutCostCalculator.TripCost second = CheckoutCostCalculator.calculate(300_000, 1000, 15_000);

        assertEquals(565_000, first.getTotal());
        assertEquals(282_500, first.getDownPayment());
        assertEquals(345_000, second.getTotal());
        assertEquals(172_500, second.getDownPayment());
        assertEquals(910_000, first.getTotal() + second.getTotal());
        assertEquals(455_000, first.getDownPayment() + second.getDownPayment());
    }

    @Test
    public void roundsHalfUpWhenTripTotalIsOdd() {
        assertEquals(51, CheckoutCostCalculator.calculate(101, 0, 0).getDownPayment());
    }
}
