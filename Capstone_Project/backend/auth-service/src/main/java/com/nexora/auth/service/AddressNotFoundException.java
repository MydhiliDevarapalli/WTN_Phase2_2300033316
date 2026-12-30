package com.nexora.auth.service;

public class AddressNotFoundException extends RuntimeException {
    public AddressNotFoundException(String id) { super("Address not found: " + id); }
}
