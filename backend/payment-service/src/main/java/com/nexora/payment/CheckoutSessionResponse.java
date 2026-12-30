package com.nexora.payment;

import java.math.BigDecimal;

public record CheckoutSessionResponse(String orderId, String sessionId, String checkoutUrl,
                                      String paymentStatus, BigDecimal amount, String currency) { }
