package com.nexora.payment;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component
public class StripeGateway {
    private final RestClient stripe;
    private final String secretKey;
    private final String frontendUrl;
    private final long sessionTtlSeconds;
    public StripeGateway(@Qualifier("stripeClient") RestClient stripe, @Value("${services.stripe.secret-key}") String secretKey,
                         @Value("${services.stripe.frontend-url}") String frontendUrl,
                         @Value("${services.stripe.session-ttl-seconds:1920}") long sessionTtlSeconds) {
        this.stripe = stripe; this.secretKey = secretKey; this.frontendUrl = frontendUrl.replaceAll("/+$", "");
        if (sessionTtlSeconds < 1800 || sessionTtlSeconds > 86400) throw new IllegalStateException("Stripe session TTL must be between 1800 and 86400 seconds");
        this.sessionTtlSeconds = sessionTtlSeconds;
    }
    public Session createSession(String orderId, BigDecimal amount, String currency) {
        requireSecret();
        long cents;
        try { cents = amount.movePointRight(2).setScale(0, RoundingMode.UNNECESSARY).longValueExact(); }
        catch (ArithmeticException exception) { throw new IllegalArgumentException("Order amount must have at most two decimal places"); }
        if (cents <= 0) throw new IllegalArgumentException("Order amount must be positive");
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("mode", "payment");
        form.add("success_url", frontendUrl + "/payment/success?session_id={CHECKOUT_SESSION_ID}");
        form.add("cancel_url", frontendUrl + "/orders?payment=cancelled");
        form.add("client_reference_id", orderId);
        form.add("expires_at", Long.toString(Instant.now().getEpochSecond() + sessionTtlSeconds));
        form.add("metadata[orderId]", orderId);
        form.add("payment_intent_data[metadata][orderId]", orderId);
        form.add("line_items[0][price_data][currency]", currency.toLowerCase());
        form.add("line_items[0][price_data][unit_amount]", Long.toString(cents));
        form.add("line_items[0][price_data][product_data][name]", "NEXORA order " + orderId.substring(0, Math.min(8, orderId.length())));
        form.add("line_items[0][quantity]", "1");
        try {
            JsonNode response = stripe.post().uri("/checkout/sessions").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .header("Authorization", "Bearer " + secretKey).header("Idempotency-Key", "nexora-checkout-" + orderId)
                    .body(form).retrieve().body(JsonNode.class);
            if (response == null || response.path("id").asText().isBlank() || response.path("url").asText().isBlank())
                throw new PaymentProviderUnavailableException("Stripe returned an incomplete checkout session");
            return new Session(response.path("id").asText(), response.path("url").asText());
        } catch (org.springframework.web.client.RestClientException exception) {
            throw new PaymentProviderUnavailableException("Stripe could not create a checkout session");
        }
    }
    public void refund(String paymentIntentId) {
        requireSecret();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>(); form.add("payment_intent", paymentIntentId);
        try {
            stripe.post().uri("/refunds").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .header("Authorization", "Bearer " + secretKey).header("Idempotency-Key", "nexora-refund-" + paymentIntentId)
                    .body(form).retrieve().toBodilessEntity();
        } catch (org.springframework.web.client.RestClientException exception) {
            throw new PaymentProviderUnavailableException("Stripe could not complete a required refund");
        }
    }
    private void requireSecret() {
        if (secretKey == null || secretKey.isBlank()) throw new PaymentProviderUnavailableException("Stripe is not configured; set STRIPE_SECRET_KEY");
    }
    public record Session(String id, String url) { }
}
