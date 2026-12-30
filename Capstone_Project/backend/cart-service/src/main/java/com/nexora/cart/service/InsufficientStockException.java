package com.nexora.cart.service;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException() { super("Requested quantity exceeds current available stock"); }
}
