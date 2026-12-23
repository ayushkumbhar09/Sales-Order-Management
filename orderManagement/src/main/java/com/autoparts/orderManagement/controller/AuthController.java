package com.autoparts.orderManagement.controller;

import com.autoparts.orderManagement.dto.LoginRequest;
import com.autoparts.orderManagement.dto.LoginResponse;
import com.autoparts.orderManagement.service.AuthService;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
