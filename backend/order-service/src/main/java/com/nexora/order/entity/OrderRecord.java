package com.nexora.order.entity;

import java.math.BigDecimal;
import java.time.Instant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import com.nexora.order.dto.AddressSnapshot;

@Entity
@Table(name = "orders", uniqueConstraints = @UniqueConstraint(name = "uq_orders_user_idempotency", columnNames = {"user_id", "idempotency_key"}))
public class OrderRecord {
    @Id @Column(length = 36)
    private String id;
    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;
    @Column(name = "idempotency_key", nullable = false, length = 36)
    private String idempotencyKey;
    @Column(nullable = false, length = 24)
    private String status;
    @Column(name = "payment_status", nullable = false, length = 24)
    private String paymentStatus;
    @Column(name = "payment_reference", length = 100)
    private String paymentReference;
    @Column(name = "reservation_id", nullable = false, length = 36)
    private String reservationId;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;
    @Column(name = "delivery_fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal deliveryFee;
    @Column(name = "address_label", length = 40) private String addressLabel;
    @Column(name = "recipient_name", length = 100) private String recipientName;
    @Column(name = "recipient_phone", length = 30) private String recipientPhone;
    @Column(name = "address_line1", length = 160) private String addressLine1;
    @Column(name = "address_line2", length = 160) private String addressLine2;
    @Column(name = "address_city", length = 100) private String addressCity;
    @Column(name = "address_region", length = 100) private String addressRegion;
    @Column(name = "address_postal_code", length = 20) private String addressPostalCode;
    @Column(name = "address_country", length = 80) private String addressCountry;
    @Column(nullable = false, length = 3)
    private String currency;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected OrderRecord() { }
    public OrderRecord(String id, String userId, String idempotencyKey, String reservationId,
                       BigDecimal total, BigDecimal deliveryFee, AddressSnapshot address) {
        this.id = id; this.userId = userId; this.idempotencyKey = idempotencyKey;
        this.reservationId = reservationId; this.total = total; this.deliveryFee = deliveryFee; this.currency = "USD";
        this.addressLabel = address.label(); this.recipientName = address.recipientName(); this.recipientPhone = address.phone();
        this.addressLine1 = address.line1(); this.addressLine2 = address.line2(); this.addressCity = address.city();
        this.addressRegion = address.region(); this.addressPostalCode = address.postalCode(); this.addressCountry = address.country();
        this.status = "PENDING_PAYMENT"; this.paymentStatus = "PENDING";
    }
    @PrePersist void onCreate() { if (createdAt == null) createdAt = Instant.now(); }
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getStatus() { return status; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getPaymentReference() { return paymentReference; }
    public String getReservationId() { return reservationId; }
    public BigDecimal getTotal() { return total; }
    public BigDecimal getDeliveryFee() { return deliveryFee; }
    public String getAddressLabel() { return addressLabel; }
    public String getRecipientName() { return recipientName; }
    public String getRecipientPhone() { return recipientPhone; }
    public String getAddressLine1() { return addressLine1; }
    public String getAddressLine2() { return addressLine2; }
    public String getAddressCity() { return addressCity; }
    public String getAddressRegion() { return addressRegion; }
    public String getAddressPostalCode() { return addressPostalCode; }
    public String getAddressCountry() { return addressCountry; }
    public String getCurrency() { return currency; }
    public Instant getCreatedAt() { return createdAt; }
    public void cancel() { this.status = "CANCELLED"; }
    public void paymentSucceeded(String reference) { this.status = "CONFIRMED"; this.paymentStatus = "PAID"; this.paymentReference = reference; }
    public void paymentFailed() { this.status = "PAYMENT_FAILED"; this.paymentStatus = "FAILED"; }
    public void refundRequired(String reference) { this.paymentStatus = "REFUND_PENDING"; this.paymentReference = reference; }
    public void refundCompleted() { this.paymentStatus = "REFUNDED"; }
}
