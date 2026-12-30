package com.nexora.order.controller;

import com.nexora.order.dto.OrderResponse;
import com.nexora.order.dto.CheckoutRequest;
import com.nexora.order.service.OrderService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service) { this.service = service; }

    @PostMapping("/orders/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(@RequestHeader("Idempotency-Key") @NotBlank @Size(max = 36) String idempotencyKey,
                                  @RequestHeader(HttpHeaders.AUTHORIZATION) String bearer,
                                  @jakarta.validation.Valid @RequestBody CheckoutRequest request,
                                  @AuthenticationPrincipal Jwt principal) {
        return service.checkout(userId(principal), bearer, idempotencyKey, request.addressId());
    }

    @GetMapping("/orders")
    public List<OrderResponse> mine(@AuthenticationPrincipal Jwt principal) { return service.findMine(userId(principal)); }

    @GetMapping("/orders/{orderId}")
    public OrderResponse byId(@PathVariable String orderId, @AuthenticationPrincipal Jwt principal) {
        return service.findOne(userId(principal), orderId);
    }

    @PostMapping("/orders/{orderId}/cancel")
    public OrderResponse cancel(@PathVariable String orderId, @RequestHeader(HttpHeaders.AUTHORIZATION) String bearer,
                                @AuthenticationPrincipal Jwt principal) {
        return service.cancel(userId(principal), orderId, bearer);
    }

    private String userId(Jwt principal) {
        String id = principal.getClaimAsString("userId");
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Token does not include a user identifier");
        return id;
    }
}
