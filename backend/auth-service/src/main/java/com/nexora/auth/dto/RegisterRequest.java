package com.nexora.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @Pattern(regexp = "^$|^[+0-9() .-]{7,30}$", message = "Phone number is not valid") String phone,
        @NotBlank @Size(min = 8, max = 72) String password) { }
