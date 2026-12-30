package com.nexora.payment;

import java.math.BigDecimal;

public record OrderSnapshot(String id, String status, String paymentStatus, BigDecimal total, String currency) { }
