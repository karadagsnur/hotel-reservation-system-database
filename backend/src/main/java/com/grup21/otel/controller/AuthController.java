package com.grup21.otel.controller;

import com.grup21.otel.dto.*;
import com.grup21.otel.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenResponse kayit(@Valid @RequestBody KayitRequest istek) {
        return authService.kayit(istek);
    }

    @PostMapping("/login")
    public TokenResponse giris(@Valid @RequestBody GirisRequest istek) {
        return authService.giris(istek);
    }
}