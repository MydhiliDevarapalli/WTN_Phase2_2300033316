package com.nexora.inventory.entity;

import java.time.Instant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inventory_reservations")
public class Reservation {
    @Id
    @Column(name = "reservation_id", length = 36)
    private String id;
    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;
    @Column(nullable = false, length = 20)
    private String status;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    protected Reservation() { }
    public Reservation(String id, String userId, Instant now, Instant expiresAt) {
        this.id = id; this.userId = userId; this.status = "RESERVED"; this.createdAt = now; this.expiresAt = expiresAt;
    }
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getStatus() { return status; }
    public Instant getExpiresAt() { return expiresAt; }
    public void release() { status = "RELEASED"; }
    public void commit() { status = "COMMITTED"; }
}
