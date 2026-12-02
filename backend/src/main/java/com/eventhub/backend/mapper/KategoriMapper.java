package com.eventhub.backend.mapper;

import com.eventhub.backend.dto.KategoriResponse;
import com.eventhub.backend.entity.Kategori;
import org.springframework.stereotype.Component;

@Component
public class KategoriMapper {

    public KategoriResponse toResponse(Kategori kategori) {
        KategoriResponse response = new KategoriResponse();
        response.setId(kategori.getId());
        response.setName(kategori.getName());
        return response;
    }
}