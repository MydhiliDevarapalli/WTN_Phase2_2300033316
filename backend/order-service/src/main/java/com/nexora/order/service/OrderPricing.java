package com.nexora.order.service;

import java.math.BigDecimal;

public final class OrderPricing {
    private static final BigDecimal FREE_DELIVERY_THRESHOLD = new BigDecimal("100.00");
    private static final BigDecimal STANDARD_DELIVERY_FEE = new BigDecimal("8.00");
    private OrderPricing() { }

    public static BigDecimal deliveryFee(BigDecimal subtotal) {
        if (subtotal == null || subtotal.signum() < 0) throw new IllegalArgumentException("Subtotal must not be negative");
        return subtotal.compareTo(FREE_DELIVERY_THRESHOLD) >= 0 ? BigDecimal.ZERO : STANDARD_DELIVERY_FEE;
    }
}
