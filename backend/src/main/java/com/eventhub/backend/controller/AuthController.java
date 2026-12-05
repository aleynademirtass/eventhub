package com.eventhub.backend.controller;

import com.eventhub.backend.dto.AuthResponse;
import com.eventhub.backend.dto.GirisRequest;
import com.eventhub.backend.dto.KayitRequest;
import com.eventhub.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/kayit")
    public ResponseEntity<AuthResponse> kayit(@Valid @RequestBody KayitRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.kayit(request));
    }

    @PostMapping("/giris")
    public ResponseEntity<AuthResponse> giris(@Valid @RequestBody GirisRequest request) {
        return ResponseEntity.ok(authService.giris(request));
    }
}