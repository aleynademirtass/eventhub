package com.eventhub.backend.controller;

import com.eventhub.backend.dto.RezervasyonRequest;
import com.eventhub.backend.dto.RezervasyonResponse;
import com.eventhub.backend.service.RezervasyonService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rezervasyonlar")
public class RezervasyonController {

    private final RezervasyonService rezervasyonService;

    public RezervasyonController(RezervasyonService rezervasyonService) {
        this.rezervasyonService = rezervasyonService;
    }

    @PostMapping
    public ResponseEntity<RezervasyonResponse> olustur(@Valid @RequestBody RezervasyonRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rezervasyonService.olustur(request));
    }

    @GetMapping
    public ResponseEntity<List<RezervasyonResponse>> kullanicininRezervasyonlari(
            @RequestParam Long kullaniciId) {
        return ResponseEntity.ok(rezervasyonService.kullanicininRezervasyonlari(kullaniciId));
    }

    @PatchMapping("/{id}/iptal")
    public ResponseEntity<RezervasyonResponse> iptalEt(@PathVariable Long id) {
        return ResponseEntity.ok(rezervasyonService.iptalEt(id));
    }
}