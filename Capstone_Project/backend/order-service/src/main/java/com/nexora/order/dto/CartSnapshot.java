package com.nexora.order.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartSnapshot(List<Item> items, BigDecimal subtotal) {
    public record Item(Product product, Integer quantity, BigDecimal lineTotal) { }
    public record Product(Long id, String name, String description, String brand,
                          BigDecimal price, Integer stock, String imageUrl,
                          BigDecimal rating, Integer reviewCount, Object category) { }
}
