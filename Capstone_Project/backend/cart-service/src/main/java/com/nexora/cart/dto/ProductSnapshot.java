package com.nexora.cart.dto;

import java.math.BigDecimal;

public record ProductSnapshot(Long id, String name, String description, String brand,
                              BigDecimal price, Integer stock, String imageUrl,
                              BigDecimal rating, Integer reviewCount, CategorySnapshot category) {
    public record CategorySnapshot(Long id, String name, String slug, String imageUrl) { }
}
