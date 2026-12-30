package com.nexora.order.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class OrderPricingTest {
    @Test
    void chargesStandardDeliveryBelowThreshold() {
        assertEquals(new BigDecimal("8.00"), OrderPricing.deliveryFee(new BigDecimal("99.99")));
    }
    @Test
    void deliveryBecomesFreeAtThreshold() {
        assertEquals(BigDecimal.ZERO, OrderPricing.deliveryFee(new BigDecimal("100.00")));
        assertEquals(BigDecimal.ZERO, OrderPricing.deliveryFee(new BigDecimal("125.00")));
    }
    @Test
    void rejectsNegativeSubtotal() {
        assertThrows(IllegalArgumentException.class, () -> OrderPricing.deliveryFee(new BigDecimal("-0.01")));
    }
}
