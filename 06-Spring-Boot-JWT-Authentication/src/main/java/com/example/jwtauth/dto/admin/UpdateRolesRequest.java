package com.example.jwtauth.dto.admin;

import java.util.Set;

import com.example.jwtauth.model.enums.Role;

import jakarta.validation.constraints.NotEmpty;

/* Body of PUT /api/admin/users/{id}/roles, for example { "roles": ["USER", "ADMIN"] } */
public record UpdateRolesRequest(
        @NotEmpty(message = "At least one role is required")
        Set<Role> roles
) {}
