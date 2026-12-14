package com.fsd17.approval.dto.auth;

import com.fsd17.approval.model.enums.Role;
import java.time.Instant;

public record UserResponseDto(
        String id,
        String name,
        String email,
        Role role,
        Instant createdAt) {
}
