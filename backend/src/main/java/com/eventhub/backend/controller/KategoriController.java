package com.eventhub.backend.controller;

import com.eventhub.backend.dto.KategoriRequest;
import com.eventhub.backend.dto.KategoriResponse;
import com.eventhub.backend.service.KategoriService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/kategoriler")
public class KategoriController {

    private final KategoriService kategoriService;

    public KategoriController(KategoriService kategoriService) {
        this.kategoriService = kategoriService;
    }

    @PostMapping
    public ResponseEntity<KategoriResponse> olustur(@Valid @RequestBody KategoriRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(kategoriService.olustur(request));
    }

    @GetMapping
    public ResponseEntity<List<KategoriResponse>> hepsiniGetir() {
        return ResponseEntity.ok(kategoriService.hepsiniGetir());
    }

    @GetMapping("/{id}")
    public ResponseEntity<KategoriResponse> getir(@PathVariable Long id) {
        return ResponseEntity.ok(kategoriService.getir(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<KategoriResponse> guncelle(@PathVariable Long id,
                                                     @Valid @RequestBody KategoriRequest request) {
        return ResponseEntity.ok(kategoriService.guncelle(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> sil(@PathVariable Long id) {
        kategoriService.sil(id);
        return ResponseEntity.noContent().build();
    }
}