package com.moyu.blog.controller;

import com.moyu.blog.dto.AuthDtos.AuthResponse;
import com.moyu.blog.dto.AuthDtos.LoginRequest;
import com.moyu.blog.dto.AuthDtos.ProfileRequest;
import com.moyu.blog.dto.AuthDtos.RegisterRequest;
import com.moyu.blog.dto.AuthDtos.UserDto;
import com.moyu.blog.service.AuthService;
import com.moyu.blog.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CurrentUserService currentUserService;

    public AuthController(AuthService authService, CurrentUserService currentUserService) {
        this.authService = authService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserDto me() {
        return AuthService.toDto(currentUserService.requireUser());
    }

    @PutMapping("/me")
    public UserDto updateProfile(@Valid @RequestBody ProfileRequest request) {
        return authService.updateProfile(currentUserService.requireUser(), request);
    }
}
