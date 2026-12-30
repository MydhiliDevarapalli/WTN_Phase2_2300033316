package com.nexora.auth.dto;

import com.nexora.auth.entity.AuthUser;

public record UserResponse(String id, String name, String email, String role) {
    public static UserResponse from(AuthUser user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
