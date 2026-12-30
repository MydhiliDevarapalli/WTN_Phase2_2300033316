package com.nexora.payment;

import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
public class PaymentController {
    private final PaymentService service;
    private final StripeWebhookService webhooks;
    public PaymentController(PaymentService service, StripeWebhookService webhooks) { this.service = service; this.webhooks = webhooks; }
    @PostMapping("/checkout-sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckoutSessionResponse start(@Valid @RequestBody PaymentCheckoutRequest request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String bearer, @AuthenticationPrincipal Jwt principal) {
        return service.start(principal.getClaimAsString("userId"), bearer, request.orderId());
    }
    @GetMapping("/sessions/{sessionId}")
    public PaymentStatusResponse status(@PathVariable String sessionId, @AuthenticationPrincipal Jwt principal) {
        return service.status(principal.getClaimAsString("userId"), sessionId);
    }
    @PostMapping("/webhooks/stripe")
    public Map<String, Boolean> webhook(@RequestBody byte[] payload, @RequestHeader("Stripe-Signature") String signature) {
        webhooks.handle(payload, signature); return Map.of("received", true);
    }
}
