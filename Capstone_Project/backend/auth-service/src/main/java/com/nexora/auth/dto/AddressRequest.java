package com.nexora.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequest(@NotBlank @Size(max = 40) String label,
        @NotBlank @Size(max = 100) String recipientName, @NotBlank @Size(max = 30) String phone,
        @NotBlank @Size(max = 160) String line1, @Size(max = 160) String line2,
        @NotBlank @Size(max = 100) String city, @NotBlank @Size(max = 100) String region,
        @NotBlank @Size(max = 20) String postalCode, @NotBlank @Size(max = 80) String country,
        boolean defaultAddress) { }
