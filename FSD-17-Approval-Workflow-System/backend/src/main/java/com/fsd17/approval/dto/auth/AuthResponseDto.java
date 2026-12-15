package com.fsd17.approval.dto.auth;

public record AuthResponseDto(
        String token,
        String tokenType,
        long expiresInMs,
        UserResponseDto user) {
}
