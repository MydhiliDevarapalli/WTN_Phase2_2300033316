package com.nexora.product.dto;

import com.nexora.product.entity.Product;
import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String description,
        String brand,
        BigDecimal price,
        Integer stock,
        String imageUrl,
        BigDecimal rating,
        Integer reviewCount,
        CategoryResponse category) {
    public static ProductResponse from(Product product) {
        var category = product.getCategory();
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getBrand(), product.getPrice(), product.getStock(), product.getImageUrl(),
                product.getRating(), product.getReviewCount(),
                new CategoryResponse(category.getId(), category.getName(), category.getSlug(), category.getImageUrl()));
    }
}
