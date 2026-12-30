package com.nexora.inventory.controller;

import com.nexora.inventory.dto.ReservationResponse;
import com.nexora.inventory.service.InventoryService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InternalInventoryController {
    private final InventoryService service;
    private final byte[] internalKey;
    public InternalInventoryController(InventoryService service, @Value("${security.internal-api-key}") String key) {
        this.service = service; this.internalKey = key.getBytes(StandardCharsets.UTF_8);
        if (internalKey.length < 32) throw new IllegalStateException("Inventory service key must be at least 32 UTF-8 bytes");
    }
    @PostMapping("/internal/inventory/reservations/{id}/commit")
    public ReservationResponse commit(@PathVariable String id, @RequestHeader("X-Service-Key") String presented) {
        verify(presented); return service.commitInternal(id);
    }
    @PostMapping("/internal/inventory/reservations/{id}/release")
    public ReservationResponse release(@PathVariable String id, @RequestHeader("X-Service-Key") String presented) {
        verify(presented); return service.releaseInternal(id);
    }
    private void verify(String presented) {
        if (presented == null || !MessageDigest.isEqual(internalKey, presented.getBytes(StandardCharsets.UTF_8)))
            throw new org.springframework.security.access.AccessDeniedException("Service credential is invalid");
    }
}
