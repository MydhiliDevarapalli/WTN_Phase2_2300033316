package com.nexora.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public record ReservationRequest(@NotBlank String reservationId, @NotEmpty @Size(max = 100) List<@Valid ReservationLineRequest> lines) {
    public boolean hasValidId() {
        if (reservationId == null || reservationId.isBlank()) return false;
        try { UUID.fromString(reservationId); return true; }
        catch (IllegalArgumentException exception) { return false; }
    }
}
