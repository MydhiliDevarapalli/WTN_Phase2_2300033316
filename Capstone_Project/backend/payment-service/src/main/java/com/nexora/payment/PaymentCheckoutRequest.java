package com.nexora.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PaymentCheckoutRequest(@NotBlank @Size(max = 36) String orderId) { }
