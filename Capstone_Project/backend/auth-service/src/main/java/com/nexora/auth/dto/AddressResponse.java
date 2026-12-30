package com.nexora.auth.dto;

import com.nexora.auth.entity.CustomerAddress;
import java.time.Instant;

public record AddressResponse(String id, String label, String recipientName, String phone, String line1,
        String line2, String city, String region, String postalCode, String country, boolean defaultAddress, Instant createdAt) {
    public static AddressResponse from(CustomerAddress address) {
        return new AddressResponse(address.getId(), address.getLabel(), address.getRecipientName(), address.getPhone(),
                address.getLine1(), address.getLine2(), address.getCity(), address.getRegion(), address.getPostalCode(),
                address.getCountry(), address.isDefaultAddress(), address.getCreatedAt());
    }
}
