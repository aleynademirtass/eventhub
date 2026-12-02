package com.eventhub.backend.mapper;

import com.eventhub.backend.dto.EtkinlikResponse;
import com.eventhub.backend.entity.Etkinlik;
import org.springframework.stereotype.Component;

@Component
public class EtkinlikMapper {

    public EtkinlikResponse toResponse(Etkinlik etkinlik) {

        EtkinlikResponse response = new EtkinlikResponse();

        response.setId(etkinlik.getId());
        response.setTitle(etkinlik.getTitle());
        response.setDescription(etkinlik.getDescription());
        response.setStartDate(etkinlik.getStartDate());
        response.setEndDate(etkinlik.getEndDate());
        response.setCapacity(etkinlik.getCapacity());
        response.setDurum(etkinlik.getDurum());
        response.setCreatedAt(etkinlik.getCreatedAt());

        response.setKategoriId(etkinlik.getKategori().getId());
        response.setKategoriAdi(etkinlik.getKategori().getName());

        response.setMekanId(etkinlik.getMekan().getId());
        response.setMekanAdi(etkinlik.getMekan().getName());
        response.setMekanSehri(etkinlik.getMekan().getCity());

        response.setOrganizatorId(etkinlik.getOrganizator().getId());
        response.setOrganizatorAdi(etkinlik.getOrganizator().getFullName());
        response.setPrice(etkinlik.getPrice());
        response.setAvailableTickets(etkinlik.getAvailableTickets());

        response.setPrice(etkinlik.getPrice());
        response.setAvailableTickets(etkinlik.getAvailableTickets());
        return response;
    }
}