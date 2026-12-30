package com.nexora.cart.service;

public class CartConflictException extends RuntimeException {
    public CartConflictException() { super("The cart changed at the same time. Please retry the update"); }
}
