package com.nexora.payment;

import com.nexora.payment.entity.PaymentAttempt;
import com.nexora.payment.repository.PaymentAttemptRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class PaymentService {
    private final PaymentAttemptRepository attempts;
    private final RestClient orderClient;
    private final StripeGateway stripe;
    public PaymentService(PaymentAttemptRepository attempts, @Qualifier("orderClient") RestClient orderClient, StripeGateway stripe) {
        this.attempts = attempts; this.orderClient = orderClient; this.stripe = stripe;
    }

    public CheckoutSessionResponse start(String userId, String bearer, String orderId) {
        var existing = attempts.findByOrderIdAndUserId(orderId, userId);
        if (existing.isPresent()) {
            PaymentAttempt attempt = existing.get();
            if ("PENDING".equals(attempt.getStatus())) return session(attempt);
            throw new PaymentConflictException("This order already has a completed or failed payment attempt");
        }
        final OrderSnapshot order;
        try { order = orderClient.get().uri("/orders/{id}", orderId)
                .header(HttpHeaders.AUTHORIZATION, bearer).retrieve().body(OrderSnapshot.class); }
        catch (org.springframework.web.client.HttpClientErrorException.NotFound exception) {
            throw new PaymentConflictException("Order is unavailable for payment");
        } catch (RestClientException exception) { throw new PaymentProviderUnavailableException("Order service is temporarily unavailable"); }
        if (order == null) throw new PaymentProviderUnavailableException("Order service returned no order details");
        if (!"PENDING_PAYMENT".equals(order.status()) || !"PENDING".equals(order.paymentStatus()))
            throw new PaymentConflictException("Only pending-payment orders can be paid");
        StripeGateway.Session created = stripe.createSession(order.id(), order.total(), order.currency());
        PaymentAttempt attempt = new PaymentAttempt(order.id(), userId, created.id(), created.url(), order.total(), order.currency());
        try { return session(attempts.saveAndFlush(attempt)); }
        catch (DataIntegrityViolationException exception) {
            return attempts.findByOrderIdAndUserId(order.id(), userId).map(this::session)
                    .orElseThrow(() -> new PaymentProviderUnavailableException("Payment session could not be saved"));
        }
    }

    @Transactional(readOnly = true)
    public PaymentStatusResponse status(String userId, String sessionId) {
        PaymentAttempt attempt = attempts.findByStripeSessionIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new PaymentConflictException("Payment session is unavailable"));
        return new PaymentStatusResponse(attempt.getOrderId(), attempt.getStripeSessionId(), attempt.getStatus(),
                attempt.getAmount(), attempt.getCurrency());
    }

    private CheckoutSessionResponse session(PaymentAttempt attempt) {
        return new CheckoutSessionResponse(attempt.getOrderId(), attempt.getStripeSessionId(), attempt.getCheckoutUrl(),
                attempt.getStatus(), attempt.getAmount(), attempt.getCurrency());
    }
}
