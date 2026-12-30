package com.nexora.payment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_attempts", uniqueConstraints = {
        @UniqueConstraint(name = "uq_payment_attempt_order", columnNames = "order_id"),
        @UniqueConstraint(name = "uq_payment_attempt_session", columnNames = "stripe_session_id")})
public class PaymentAttempt {
    @Id @Column(length = 36) private String id;
    @Column(name = "order_id", nullable = false, length = 36) private String orderId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "stripe_session_id", nullable = false, length = 100) private String stripeSessionId;
    @Column(name = "checkout_url", nullable = false, length = 1000) private String checkoutUrl;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 3) private String currency;
    @Column(nullable = false, length = 20) private String status;
    @Column(name = "payment_intent_id", length = 100) private String paymentIntentId;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    protected PaymentAttempt() { }
    public PaymentAttempt(String orderId, String userId, String stripeSessionId, String checkoutUrl,
                          BigDecimal amount, String currency) {
        this.id = UUID.randomUUID().toString(); this.orderId = orderId; this.userId = userId;
        this.stripeSessionId = stripeSessionId; this.checkoutUrl = checkoutUrl; this.amount = amount;
        this.currency = currency; this.status = "PENDING";
    }
    @PrePersist void createTimes() { if (createdAt == null) createdAt = Instant.now(); if (updatedAt == null) updatedAt = createdAt; }
    @PreUpdate void updateTime() { updatedAt = Instant.now(); }
    public String getId() { return id; }
    public String getOrderId() { return orderId; }
    public String getUserId() { return userId; }
    public String getStripeSessionId() { return stripeSessionId; }
    public String getCheckoutUrl() { return checkoutUrl; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public String getPaymentIntentId() { return paymentIntentId; }
    public void succeeded(String paymentIntentId) { status = "SUCCEEDED"; this.paymentIntentId = paymentIntentId; }
    public void failed() { if ("PENDING".equals(status)) status = "FAILED"; }
    public void refunded() { status = "REFUNDED"; }
}
