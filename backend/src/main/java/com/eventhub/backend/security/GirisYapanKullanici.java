package com.eventhub.backend.security;

import com.eventhub.backend.entity.Rol;

public record GirisYapanKullanici(Long id, String email, Rol rol) {
}