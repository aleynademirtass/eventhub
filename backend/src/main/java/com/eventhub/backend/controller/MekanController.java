package com.eventhub.backend.controller;

import com.eventhub.backend.dto.MekanRequest;
import com.eventhub.backend.dto.MekanResponse;
import com.eventhub.backend.service.MekanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mekanlar")
public class MekanController {

    private final MekanService mekanService;

    public MekanController(MekanService mekanService) {
        this.mekanService = mekanService;
    }

    @PostMapping
    public ResponseEntity<MekanResponse> olustur(@Valid @RequestBody MekanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mekanService.olustur(request));
    }

    @GetMapping
    public ResponseEntity<List<MekanResponse>> hepsiniGetir(
            @RequestParam(required = false) String sehir) {
        return ResponseEntity.ok(mekanService.hepsiniGetir(sehir));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MekanResponse> getir(@PathVariable Long id) {
        return ResponseEntity.ok(mekanService.getir(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MekanResponse> guncelle(@PathVariable Long id,
                                                  @Valid @RequestBody MekanRequest request) {
        return ResponseEntity.ok(mekanService.guncelle(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> sil(@PathVariable Long id) {
        mekanService.sil(id);
        return ResponseEntity.noContent().build();
    }
}