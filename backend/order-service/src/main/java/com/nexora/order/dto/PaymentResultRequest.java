package com.nexora.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PaymentResultRequest(boolean successful, boolean refundCompleted, @Size(max = 100) String paymentIntentId,
                                   @NotBlank @Size(max = 100) String eventId) { }
