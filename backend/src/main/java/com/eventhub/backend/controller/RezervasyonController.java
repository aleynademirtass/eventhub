package com.eventhub.backend.controller;

import com.eventhub.backend.dto.RezervasyonRequest;
import com.eventhub.backend.dto.RezervasyonResponse;
import com.eventhub.backend.security.GirisYapanKullanici;
import com.eventhub.backend.service.RezervasyonService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rezervasyonlar")
public class RezervasyonController {

    private final RezervasyonService rezervasyonService;

    public RezervasyonController(RezervasyonService rezervasyonService) {
        this.rezervasyonService = rezervasyonService;
    }

    // Rezervasyon oluştur: kullanıcı token'dan gelir
    @PostMapping
    public ResponseEntity<RezervasyonResponse> olustur(
            @Valid @RequestBody RezervasyonRequest request,
            @AuthenticationPrincipal GirisYapanKullanici kullanici) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rezervasyonService.olustur(request, kullanici.id()));
    }

    // Artık ?kullaniciId= yok: herkes sadece kendi rezervasyonlarını görür
    @GetMapping
    public ResponseEntity<List<RezervasyonResponse>> benimRezervasyonlarim(
            @AuthenticationPrincipal GirisYapanKullanici kullanici) {

        return ResponseEntity.ok(
                rezervasyonService.kullanicininRezervasyonlari(kullanici.id()));
    }

    // İptal: sahiplik kontrolü service'te yapılır
    @PatchMapping("/{id}/iptal")
    public ResponseEntity<RezervasyonResponse> iptalEt(
            @PathVariable Long id,
            @AuthenticationPrincipal GirisYapanKullanici kullanici) {

        return ResponseEntity.ok(
                rezervasyonService.iptalEt(id, kullanici.id(), kullanici.rol()));
    }
}