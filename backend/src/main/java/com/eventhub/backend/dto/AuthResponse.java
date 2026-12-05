package com.eventhub.backend.dto;

import com.eventhub.backend.entity.Rol;

public record AuthResponse(
        String token,
        String tip,
        Long kullaniciId,
        String email,
        String fullName,
        Rol rol
) {
}