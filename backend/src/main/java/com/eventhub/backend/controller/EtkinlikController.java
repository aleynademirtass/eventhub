package com.eventhub.backend.controller;

import com.eventhub.backend.dto.EtkinlikRequest;
import com.eventhub.backend.dto.EtkinlikResponse;
import com.eventhub.backend.dto.SayfaResponse;
import com.eventhub.backend.entity.EtkinlikDurumu;
import com.eventhub.backend.security.GirisYapanKullanici;
import com.eventhub.backend.service.EtkinlikService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/etkinlikler")
public class EtkinlikController {

    private final EtkinlikService etkinlikService;

    public EtkinlikController(EtkinlikService etkinlikService) {
        this.etkinlikService = etkinlikService;
    }

    @PostMapping
    public ResponseEntity<EtkinlikResponse> etkinlikOlustur(
            @Valid @RequestBody EtkinlikRequest request,
            @AuthenticationPrincipal GirisYapanKullanici kullanici) {

        EtkinlikResponse response = etkinlikService.etkinlikOlustur(request, kullanici.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<SayfaResponse<EtkinlikResponse>> listele(
            @RequestParam(required = false) Long kategoriId,
            @RequestParam(required = false) String sehir,
            @RequestParam(required = false) EtkinlikDurumu durum,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int sayfa,
            @RequestParam(defaultValue = "10") int boyut) {

        return ResponseEntity.ok(
                etkinlikService.listele(kategoriId, sehir, durum, q, sayfa, boyut));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EtkinlikResponse> getir(@PathVariable Long id) {
        return ResponseEntity.ok(etkinlikService.getir(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EtkinlikResponse> guncelle(
            @PathVariable Long id,
            @Valid @RequestBody EtkinlikRequest request,
            @AuthenticationPrincipal GirisYapanKullanici kullanici) {

        return ResponseEntity.ok(
                etkinlikService.guncelle(id, request, kullanici.id(), kullanici.rol()));
    }

    @PatchMapping("/{id}/yayinla")
    public ResponseEntity<EtkinlikResponse> yayinla(
            @PathVariable Long id,
            @AuthenticationPrincipal GirisYapanKullanici kullanici) {

        return ResponseEntity.ok(
                etkinlikService.yayinla(id, kullanici.id(), kullanici.rol()));
    }

    @PatchMapping("/{id}/iptal")
    public ResponseEntity<EtkinlikResponse> iptalEt(
            @PathVariable Long id,
            @AuthenticationPrincipal GirisYapanKullanici kullanici) {

        return ResponseEntity.ok(
                etkinlikService.iptalEt(id, kullanici.id(), kullanici.rol()));
    }
}