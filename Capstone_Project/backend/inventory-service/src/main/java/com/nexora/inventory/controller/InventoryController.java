package com.nexora.inventory.controller;

import com.nexora.inventory.dto.ReservationRequest;
import com.nexora.inventory.dto.ReservationResponse;
import com.nexora.inventory.service.InventoryService;
import jakarta.validation.Valid;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory/reservations")
public class InventoryController {
    private final InventoryService service;
    private final byte[] internalKey;
    public InventoryController(InventoryService service, @Value("${security.internal-api-key}") String internalApiKey) {
        if (internalApiKey.getBytes(StandardCharsets.UTF_8).length < 32) throw new IllegalStateException("INVENTORY_INTERNAL_API_KEY must be at least 32 UTF-8 bytes");
        this.service = service; this.internalKey = internalApiKey.getBytes(StandardCharsets.UTF_8);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse reserve(@RequestHeader("X-Service-Key") String serviceKey,
                                       @Valid @RequestBody ReservationRequest request,
                                       @AuthenticationPrincipal Jwt principal) {
        verifyServiceKey(serviceKey);
        return service.reserve(userId(principal), request);
    }

    @PostMapping("/{reservationId}/release")
    public ReservationResponse release(@RequestHeader("X-Service-Key") String serviceKey,
                                       @PathVariable UUID reservationId,
                                       @AuthenticationPrincipal Jwt principal) {
        verifyServiceKey(serviceKey);
        return service.release(userId(principal), reservationId.toString());
    }

    private String userId(Jwt principal) {
        String id = principal.getClaimAsString("userId");
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Token does not include a user identifier");
        return id;
    }

    private void verifyServiceKey(String presented) {
        if (presented == null || !MessageDigest.isEqual(internalKey, presented.getBytes(StandardCharsets.UTF_8)))
            throw new org.springframework.security.access.AccessDeniedException("Service credential is invalid");
    }
}
