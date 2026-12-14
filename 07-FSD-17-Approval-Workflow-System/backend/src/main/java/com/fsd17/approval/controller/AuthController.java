package com.fsd17.approval.controller;

import com.fsd17.approval.dto.auth.AuthResponseDto;
import com.fsd17.approval.dto.auth.LoginRequestDto;
import com.fsd17.approval.dto.auth.RegisterRequestDto;
import com.fsd17.approval.dto.auth.UserResponseDto;
import com.fsd17.approval.dto.common.ApiResponse;
import com.fsd17.approval.mapper.DtoMapper;
import com.fsd17.approval.security.UserPrincipal;
import com.fsd17.approval.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponseDto>> register(@Valid @RequestBody RegisterRequestDto dto) {
        UserResponseDto created = authService.register(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("User registered successfully", created));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDto>> login(@Valid @RequestBody LoginRequestDto dto) {
        AuthResponseDto auth = authService.login(dto);
        return ResponseEntity.ok(ApiResponse.ok("Login successful", auth));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponseDto>> me(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Current user fetched", DtoMapper.user(principal.getUser())));
    }
}
