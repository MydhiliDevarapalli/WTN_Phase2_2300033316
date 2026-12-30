package com.nexora.inventory.service;

public class InsufficientInventoryException extends RuntimeException {
    public InsufficientInventoryException(Long productId) { super("Insufficient inventory for product " + productId); }
}
