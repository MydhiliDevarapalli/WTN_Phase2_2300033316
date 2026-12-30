package com.nexora.cart.controller;

import com.nexora.cart.dto.CartItemRequest;
import com.nexora.cart.dto.CartResponse;
import com.nexora.cart.dto.ProductSnapshot;
import com.nexora.cart.dto.QuantityRequest;
import com.nexora.cart.service.ShoppingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
public class ShoppingController {
    private final ShoppingService service;
    public ShoppingController(ShoppingService service) { this.service = service; }

    @GetMapping("/cart")
    public CartResponse getCart(@AuthenticationPrincipal Jwt principal) { return service.getCart(userId(principal)); }

    @PostMapping("/cart/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse add(@Valid @RequestBody CartItemRequest request, @AuthenticationPrincipal Jwt principal) {
        return service.add(userId(principal), request.productId(), request.quantity());
    }

    @PutMapping("/cart/items/{productId}")
    public CartResponse setQuantity(@PathVariable @Positive Long productId,
                                    @Valid @RequestBody QuantityRequest request, @AuthenticationPrincipal Jwt principal) {
        return service.setQuantity(userId(principal), productId, request.quantity());
    }

    @DeleteMapping("/cart/items/{productId}")
    public CartResponse remove(@PathVariable @Positive Long productId, @AuthenticationPrincipal Jwt principal) {
        return service.remove(userId(principal), productId);
    }

    @DeleteMapping("/cart")
    public CartResponse clear(@AuthenticationPrincipal Jwt principal) { return service.clear(userId(principal)); }

    @GetMapping("/wishlist")
    public List<ProductSnapshot> getWishlist(@AuthenticationPrincipal Jwt principal) { return service.getWishlist(userId(principal)); }

    @PostMapping("/wishlist/{productId}")
    public List<ProductSnapshot> addToWishlist(@PathVariable @Positive Long productId, @AuthenticationPrincipal Jwt principal) {
        return service.addToWishlist(userId(principal), productId);
    }

    @DeleteMapping("/wishlist/{productId}")
    public List<ProductSnapshot> removeFromWishlist(@PathVariable @Positive Long productId, @AuthenticationPrincipal Jwt principal) {
        return service.removeFromWishlist(userId(principal), productId);
    }

    private String userId(Jwt principal) {
        String id = principal.getClaimAsString("userId");
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Token does not include a user identifier");
        return id;
    }
}
