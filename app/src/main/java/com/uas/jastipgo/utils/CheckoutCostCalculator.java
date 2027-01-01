package com.uas.jastipgo.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class CheckoutCostCalculator {
    private CheckoutCostCalculator() {}

    public static TripCost calculate(long convertedSubtotal, int serviceFeeBps, long shippingFee) {
        if (convertedSubtotal < 0 || shippingFee < 0) throw new IllegalArgumentException("Biaya tidak valid");
        long serviceFee = CurrencyUtils.calculateServiceFeeIdr(convertedSubtotal, serviceFeeBps);
        long total = Math.addExact(Math.addExact(convertedSubtotal, serviceFee), shippingFee);
        long downPayment = BigDecimal.valueOf(total).divide(BigDecimal.valueOf(2), 0, RoundingMode.HALF_UP).longValueExact();
        return new TripCost(convertedSubtotal, serviceFee, shippingFee, total, downPayment);
    }

    public static final class TripCost {
        private final long subtotal;
        private final long serviceFee;
        private final long shippingFee;
        private final long total;
        private final long downPayment;

        private TripCost(long subtotal, long serviceFee, long shippingFee, long total, long downPayment) {
            this.subtotal = subtotal;
            this.serviceFee = serviceFee;
            this.shippingFee = shippingFee;
            this.total = total;
            this.downPayment = downPayment;
        }

        public long getSubtotal() { return subtotal; }
        public long getServiceFee() { return serviceFee; }
        public long getShippingFee() { return shippingFee; }
        public long getTotal() { return total; }
        public long getDownPayment() { return downPayment; }
    }
}
