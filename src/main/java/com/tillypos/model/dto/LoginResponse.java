package com.tillypos.model.dto;

public record LoginResponse(
        Long userId,
        String name,
        String role,
        String sessionToken
) {
}
