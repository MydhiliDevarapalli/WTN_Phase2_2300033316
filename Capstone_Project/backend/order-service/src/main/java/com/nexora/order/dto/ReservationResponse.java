package com.nexora.order.dto;

import java.time.Instant;
public record ReservationResponse(String reservationId, String status, Instant expiresAt) { }
