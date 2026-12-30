package com.nexora.cart.service;

public class CartItemNotFoundException extends RuntimeException {
    public CartItemNotFoundException(Long productId) { super("Product " + productId + " is not in the cart"); }
}
