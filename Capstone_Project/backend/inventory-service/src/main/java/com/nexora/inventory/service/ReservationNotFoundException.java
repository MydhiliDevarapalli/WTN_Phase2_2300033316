package com.nexora.inventory.service;

public class ReservationNotFoundException extends RuntimeException {
    public ReservationNotFoundException(String id) { super("Reservation " + id + " was not found"); }
}
