package com.nexora.cart.dto;

import java.math.BigDecimal;

public record CartItemResponse(ProductSnapshot product, Integer quantity, BigDecimal lineTotal) { }
