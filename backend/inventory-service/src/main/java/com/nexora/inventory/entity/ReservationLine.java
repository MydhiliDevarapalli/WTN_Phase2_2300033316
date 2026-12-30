package com.nexora.inventory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "inventory_reservation_lines")
@IdClass(ReservationLineId.class)
public class ReservationLine {
    @Id
    @Column(name = "reservation_id", length = 36)
    private String reservationId;
    @Id
    @Column(name = "product_id")
    private Long productId;
    @Column(nullable = false)
    private int quantity;

    protected ReservationLine() { }
    public ReservationLine(String reservationId, Long productId, int quantity) {
        this.reservationId = reservationId; this.productId = productId; this.quantity = quantity;
    }
    public String getReservationId() { return reservationId; }
    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
}
