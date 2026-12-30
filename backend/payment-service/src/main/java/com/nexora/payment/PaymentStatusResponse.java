package com.nexora.payment;

import java.math.BigDecimal;

public record PaymentStatusResponse(String orderId, String sessionId, String paymentStatus,
                                    BigDecimal amount, String currency) { }
