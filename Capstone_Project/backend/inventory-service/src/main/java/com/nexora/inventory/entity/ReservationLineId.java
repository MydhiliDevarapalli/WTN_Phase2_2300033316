package com.nexora.inventory.entity;

import java.io.Serializable;
import java.util.Objects;

public class ReservationLineId implements Serializable {
    private String reservationId;
    private Long productId;
    public ReservationLineId() { }
    public ReservationLineId(String reservationId, Long productId) { this.reservationId = reservationId; this.productId = productId; }
    @Override public boolean equals(Object other) { return other instanceof ReservationLineId that && Objects.equals(reservationId, that.reservationId) && Objects.equals(productId, that.productId); }
    @Override public int hashCode() { return Objects.hash(reservationId, productId); }
}
