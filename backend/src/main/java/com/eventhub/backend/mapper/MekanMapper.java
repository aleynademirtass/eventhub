package com.eventhub.backend.mapper;

import com.eventhub.backend.dto.MekanResponse;
import com.eventhub.backend.entity.Mekan;
import org.springframework.stereotype.Component;

@Component
public class MekanMapper {

    public MekanResponse toResponse(Mekan mekan) {
        MekanResponse response = new MekanResponse();
        response.setId(mekan.getId());
        response.setName(mekan.getName());
        response.setCity(mekan.getCity());
        response.setAddress(mekan.getAddress());
        response.setCapacity(mekan.getCapacity());
        return response;
    }
}