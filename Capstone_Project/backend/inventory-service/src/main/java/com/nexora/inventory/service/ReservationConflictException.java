package com.nexora.inventory.service;

public class ReservationConflictException extends RuntimeException {
    public ReservationConflictException(String detail) { super(detail); }
}
