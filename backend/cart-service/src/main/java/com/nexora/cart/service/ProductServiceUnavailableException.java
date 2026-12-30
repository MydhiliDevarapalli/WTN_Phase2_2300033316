package com.nexora.cart.service;

public class ProductServiceUnavailableException extends RuntimeException {
    public ProductServiceUnavailableException() { super("Product service is temporarily unavailable"); }
}
