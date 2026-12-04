package com.eventhub.backend.controller;

import com.eventhub.backend.dto.EtkinlikRequest;
import com.eventhub.backend.dto.EtkinlikResponse;
import com.eventhub.backend.service.EtkinlikService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/etkinlikler")
public class EtkinlikController {

    private final EtkinlikService etkinlikService;

    public EtkinlikController(EtkinlikService etkinlikService) {
        this.etkinlikService = etkinlikService;
    }

    // Etkinlik oluşturma
    @PostMapping
    public ResponseEntity<EtkinlikResponse> etkinlikOlustur(
            @Valid @RequestBody EtkinlikRequest request) {

        EtkinlikResponse response = etkinlikService.etkinlikOlustur(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EtkinlikResponse> guncelle(@PathVariable Long id,
                                                     @Valid @RequestBody EtkinlikRequest request) {
        return ResponseEntity.ok(etkinlikService.guncelle(id, request));
    }

    @PatchMapping("/{id}/yayinla")
    public ResponseEntity<EtkinlikResponse> yayinla(@PathVariable Long id) {
        return ResponseEntity.ok(etkinlikService.yayinla(id));
    }

    @PatchMapping("/{id}/iptal")
    public ResponseEntity<EtkinlikResponse> iptalEt(@PathVariable Long id) {
        return ResponseEntity.ok(etkinlikService.iptalEt(id));
    }
}