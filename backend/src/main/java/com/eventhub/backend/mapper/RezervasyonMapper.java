package com.eventhub.backend.mapper;

import com.eventhub.backend.dto.RezervasyonResponse;
import com.eventhub.backend.entity.Rezervasyon;
import org.springframework.stereotype.Component;

@Component
public class RezervasyonMapper {

    public RezervasyonResponse toResponse(Rezervasyon r) {
        RezervasyonResponse response = new RezervasyonResponse();
        response.setId(r.getId());
        response.setKullaniciId(r.getKullanici().getId());
        response.setEtkinlikId(r.getEtkinlik().getId());
        response.setEtkinlikBasligi(r.getEtkinlik().getTitle());
        response.setAdet(r.getAdet());
        response.setToplamTutar(r.getToplamTutar());
        response.setDurum(r.getDurum());
        response.setCreatedAt(r.getCreatedAt());
        return response;
    }
}