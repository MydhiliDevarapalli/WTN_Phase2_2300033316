package com.nexora.order.dto;

public record AddressSnapshot(String id, String label, String recipientName, String phone,
                              String line1, String line2, String city, String region,
                              String postalCode, String country) { }
