package com.nexora.inventory.dto;

import java.time.Instant;
import java.util.List;

public record ReservationResponse(String reservationId, String status, Instant expiresAt, List<ReservationLineRequest> lines) { }
