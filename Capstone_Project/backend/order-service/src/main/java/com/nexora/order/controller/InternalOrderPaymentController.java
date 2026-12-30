package com.nexora.order.controller;

import com.nexora.order.dto.PaymentResultRequest;
import com.nexora.order.dto.PaymentResultResponse;
import com.nexora.order.service.OrderService;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InternalOrderPaymentController {
    private final OrderService service;
    private final byte[] internalKey;
    public InternalOrderPaymentController(OrderService service, @Value("${security.internal-api-key}") String key) {
        this.service = service; this.internalKey = key.getBytes(StandardCharsets.UTF_8);
        if (internalKey.length < 32) throw new IllegalStateException("ORDER_INTERNAL_API_KEY must be at least 32 UTF-8 bytes");
    }
    @PostMapping("/internal/orders/{orderId}/payment-result")
    @ResponseStatus(HttpStatus.OK)
    public PaymentResultResponse paymentResult(@PathVariable String orderId,
            @RequestHeader("X-Service-Key") String presented, @Valid @RequestBody PaymentResultRequest request) {
        if (presented == null || !MessageDigest.isEqual(internalKey, presented.getBytes(StandardCharsets.UTF_8)))
            throw new org.springframework.security.access.AccessDeniedException("Service credential is invalid");
        return service.applyPaymentResult(orderId, request.successful(), request.refundCompleted(), request.paymentIntentId());
    }
}
