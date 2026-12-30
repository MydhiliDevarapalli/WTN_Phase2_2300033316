package com.nexora.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductUpsertRequest(
        @NotBlank @Size(max = 180) String name,
        @NotBlank String description,
        @Size(max = 100) String brand,
        @NotNull @DecimalMin("0.00") BigDecimal price,
        @NotNull @PositiveOrZero Integer stock,
        @NotBlank @Size(max = 700) String imageUrl,
        @NotNull @Positive Long categoryId,
        boolean active) { }
