package com.nexora.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "customer_addresses")
public class CustomerAddress {
    @Id @Column(length = 36) private String id;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(nullable = false, length = 40) private String label;
    @Column(name = "recipient_name", nullable = false, length = 100) private String recipientName;
    @Column(nullable = false, length = 30) private String phone;
    @Column(name = "address_line1", nullable = false, length = 160) private String line1;
    @Column(name = "address_line2", length = 160) private String line2;
    @Column(nullable = false, length = 100) private String city;
    @Column(nullable = false, length = 100) private String region;
    @Column(name = "postal_code", nullable = false, length = 20) private String postalCode;
    @Column(nullable = false, length = 80) private String country;
    @Column(name = "is_default", nullable = false) private boolean defaultAddress;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;

    protected CustomerAddress() { }
    public CustomerAddress(String id, String userId, String label, String recipientName, String phone,
                           String line1, String line2, String city, String region, String postalCode,
                           String country, boolean defaultAddress) {
        this.id = id == null ? UUID.randomUUID().toString() : id; this.userId = userId;
        update(label, recipientName, phone, line1, line2, city, region, postalCode, country, defaultAddress);
    }
    @PrePersist void onCreate() { if (createdAt == null) createdAt = Instant.now(); }
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getLabel() { return label; }
    public String getRecipientName() { return recipientName; }
    public String getPhone() { return phone; }
    public String getLine1() { return line1; }
    public String getLine2() { return line2; }
    public String getCity() { return city; }
    public String getRegion() { return region; }
    public String getPostalCode() { return postalCode; }
    public String getCountry() { return country; }
    public boolean isDefaultAddress() { return defaultAddress; }
    public Instant getCreatedAt() { return createdAt; }
    public void setDefaultAddress(boolean value) { defaultAddress = value; }
    public void update(String label, String recipientName, String phone, String line1, String line2,
                       String city, String region, String postalCode, String country, boolean defaultAddress) {
        this.label = label.trim(); this.recipientName = recipientName.trim(); this.phone = phone.trim();
        this.line1 = line1.trim(); this.line2 = line2 == null || line2.isBlank() ? null : line2.trim();
        this.city = city.trim(); this.region = region.trim(); this.postalCode = postalCode.trim();
        this.country = country.trim(); this.defaultAddress = defaultAddress;
    }
}
