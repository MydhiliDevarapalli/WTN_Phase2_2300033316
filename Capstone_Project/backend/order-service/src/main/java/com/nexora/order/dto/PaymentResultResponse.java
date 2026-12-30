package com.nexora.order.dto;

public record PaymentResultResponse(String orderStatus, String paymentStatus, boolean refundRequired) { }
