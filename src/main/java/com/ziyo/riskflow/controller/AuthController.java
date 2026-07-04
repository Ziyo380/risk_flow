package com.ziyo.riskflow.controller;

import com.ziyo.riskflow.dto.AuthResponse;
import com.ziyo.riskflow.dto.LoginRequest;
import com.ziyo.riskflow.dto.RegisterRequest;
import com.ziyo.riskflow.dto.UserResponse;
import com.ziyo.riskflow.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(
            @Valid @RequestBody RegisterRequest request
    ) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }
}