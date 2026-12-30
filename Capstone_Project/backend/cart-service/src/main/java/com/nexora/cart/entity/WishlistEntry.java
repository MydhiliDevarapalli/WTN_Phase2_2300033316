package com.nexora.cart.entity;

import java.time.Instant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "wishlist_items")
public class WishlistEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;
    @Column(name = "product_id", nullable = false)
    private Long productId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected WishlistEntry() { }
    public WishlistEntry(String userId, Long productId) { this.userId = userId; this.productId = productId; }
    @PrePersist void onCreate() { if (createdAt == null) createdAt = Instant.now(); }
    public Long getProductId() { return productId; }
}
