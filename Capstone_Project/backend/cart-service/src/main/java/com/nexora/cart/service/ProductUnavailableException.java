package com.nexora.cart.service;

public class ProductUnavailableException extends RuntimeException {
    public ProductUnavailableException(Long productId) { super("Product " + productId + " is unavailable"); }
}
