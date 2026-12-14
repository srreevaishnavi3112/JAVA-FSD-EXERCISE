package com.fsd17.approval.service;

import com.fsd17.approval.dto.auth.AuthResponseDto;
import com.fsd17.approval.dto.auth.LoginRequestDto;
import com.fsd17.approval.dto.auth.RegisterRequestDto;
import com.fsd17.approval.dto.auth.UserResponseDto;
import com.fsd17.approval.exception.ConflictException;
import com.fsd17.approval.mapper.DtoMapper;
import com.fsd17.approval.model.User;
import com.fsd17.approval.model.enums.Role;
import com.fsd17.approval.repository.UserRepository;
import com.fsd17.approval.security.JwtService;
import com.fsd17.approval.security.UserPrincipal;
import java.time.Instant;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository users,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public UserResponseDto register(RegisterRequestDto dto) {
        String normalizedEmail = dto.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Email is already registered");
        }
        Instant now = Instant.now();
        Role assignedRole = dto.role() != null ? dto.role() : Role.CREATOR;

        User user = User.builder()
                .name(dto.name().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(dto.password()))
                .role(assignedRole)
                .createdAt(now)
                .updatedAt(now)
                .build();

        return DtoMapper.user(users.save(user));
    }

    public AuthResponseDto login(LoginRequestDto dto) {
        String normalizedEmail = dto.email().trim().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, dto.password()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = principal.getUser();
        user.setLastLoginAt(Instant.now());
        users.save(user);

        String token = jwtService.generateToken(principal);
        return new AuthResponseDto(token, "Bearer", jwtService.getExpirationMs(), DtoMapper.user(user));
    }
}
