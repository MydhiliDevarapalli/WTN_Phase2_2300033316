package com.nexora.payment;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexora.payment.entity.PaymentAttempt;
import com.nexora.payment.repository.PaymentAttemptRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class StripeWebhookService {
    private static final long SIGNATURE_TOLERANCE_SECONDS = 300;
    private final PaymentAttemptRepository attempts;
    private final StripeGateway stripe;
    private final RestClient orderClient;
    private final ObjectMapper json;
    private final String webhookSecret;
    private final String orderInternalKey;

    public StripeWebhookService(PaymentAttemptRepository attempts, StripeGateway stripe, @Qualifier("orderClient") RestClient orderClient,
                                ObjectMapper json, @Value("${services.stripe.webhook-secret}") String webhookSecret,
                                @Value("${services.internal-api-key}") String orderInternalKey) {
        this.attempts = attempts; this.stripe = stripe; this.orderClient = orderClient; this.json = json;
        this.webhookSecret = webhookSecret; this.orderInternalKey = orderInternalKey;
        if (orderInternalKey.getBytes(StandardCharsets.UTF_8).length < 32)
            throw new IllegalStateException("ORDER_INTERNAL_API_KEY must be at least 32 UTF-8 bytes");
    }

    @Transactional
    public void handle(byte[] rawBody, String signature) {
        if (webhookSecret == null || webhookSecret.isBlank()) throw new PaymentProviderUnavailableException("Stripe webhook is not configured");
        verifySignature(rawBody, signature);
        final JsonNode event;
        try { event = json.readTree(rawBody); }
        catch (Exception exception) { throw new IllegalArgumentException("Stripe webhook payload is invalid"); }
        String eventId = event.path("id").asText("");
        String type = event.path("type").asText("");
        JsonNode session = event.path("data").path("object");
        String sessionId = session.path("id").asText("");
        boolean paidEvent = "checkout.session.completed".equals(type)
                || "checkout.session.async_payment_succeeded".equals(type);
        boolean failedEvent = "checkout.session.expired".equals(type)
                || "checkout.session.async_payment_failed".equals(type);
        if (!paidEvent && !failedEvent) return;
        if (sessionId.isBlank() || eventId.isBlank()) throw new IllegalArgumentException("Stripe event is missing identifiers");
        PaymentAttempt attempt = attempts.findByStripeSessionId(sessionId)
                .orElseThrow(() -> new PaymentConflictException("No payment attempt matches this Stripe session"));
        long stripeAmount = session.path("amount_total").asLong(-1);
        String stripeCurrency = session.path("currency").asText("");
        if (stripeAmount != attempt.getAmount().movePointRight(2).longValueExact()
                || !attempt.getCurrency().equalsIgnoreCase(stripeCurrency))
            throw new PaymentConflictException("Stripe session amount does not match the saved payment attempt");
        boolean successful = paidEvent && ("checkout.session.async_payment_succeeded".equals(type)
                || "paid".equals(session.path("payment_status").asText()));
        if (!successful && !failedEvent) return;
        String paymentIntent = session.path("payment_intent").asText("");
        if (successful && paymentIntent.isBlank()) throw new IllegalArgumentException("Paid Stripe session has no payment intent");
        if (successful) attempt.succeeded(paymentIntent); else attempt.failed();
        final OrderPaymentResult orderResult;
        try {
            orderResult = orderClient.post().uri("/internal/orders/{id}/payment-result", attempt.getOrderId())
                    .header("X-Service-Key", orderInternalKey)
                    .body(new InternalPaymentResult(successful, false, successful ? paymentIntent : null, eventId))
                    .retrieve().body(OrderPaymentResult.class);
        } catch (RestClientException exception) {
            throw new PaymentProviderUnavailableException("Order service could not apply the verified payment result");
        }
        if (orderResult == null) throw new PaymentProviderUnavailableException("Order service returned no payment result");
        if (orderResult.refundRequired()) {
            stripe.refund(paymentIntent);
            try {
                orderClient.post().uri("/internal/orders/{id}/payment-result", attempt.getOrderId())
                        .header("X-Service-Key", orderInternalKey)
                        .body(new InternalPaymentResult(false, true, paymentIntent, eventId + ".refund"))
                        .retrieve().toBodilessEntity();
                attempt.refunded();
            } catch (RestClientException exception) {
                throw new PaymentProviderUnavailableException("Refund was accepted but order refund status could not be updated");
            }
        }
        attempts.saveAndFlush(attempt);
    }

    private void verifySignature(byte[] rawBody, String signatureHeader) {
        if (signatureHeader == null || signatureHeader.isBlank()) throw new IllegalArgumentException("Stripe signature is required");
        Long timestamp = null;
        java.util.List<byte[]> signatures = new java.util.ArrayList<>();
        for (String part : signatureHeader.split(",")) {
            String[] pair = part.trim().split("=", 2);
            if (pair.length != 2) continue;
            if ("t".equals(pair[0])) {
                try { timestamp = Long.parseLong(pair[1]); } catch (NumberFormatException ignored) { }
            } else if ("v1".equals(pair[0])) {
                try { signatures.add(HexFormat.of().parseHex(pair[1])); } catch (IllegalArgumentException ignored) { }
            }
        }
        if (timestamp == null || Math.abs(Instant.now().getEpochSecond() - timestamp) > SIGNATURE_TOLERANCE_SECONDS || signatures.isEmpty())
            throw new IllegalArgumentException("Stripe signature is invalid or expired");
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            mac.update((timestamp + ".").getBytes(StandardCharsets.UTF_8));
            byte[] expected = mac.doFinal(rawBody);
            if (signatures.stream().noneMatch(candidate -> MessageDigest.isEqual(expected, candidate)))
                throw new IllegalArgumentException("Stripe signature is invalid");
        } catch (java.security.GeneralSecurityException exception) {
            throw new IllegalStateException("Could not verify Stripe webhook", exception);
        }
    }
    public record InternalPaymentResult(boolean successful, boolean refundCompleted, String paymentIntentId, String eventId) { }
    public record OrderPaymentResult(String orderStatus, String paymentStatus, boolean refundRequired) { }
}
