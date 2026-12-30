package com.nexora.order.dto;

import java.util.List;

public record ReservationRequest(String reservationId, List<Line> lines) {
    public record Line(Long productId, Integer quantity) { }
}
