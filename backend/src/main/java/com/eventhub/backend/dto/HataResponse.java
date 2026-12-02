package com.eventhub.backend.dto;

import java.time.Instant;
import java.util.Map;

public record HataResponse(
        int status,
        String mesaj,
        Map<String, String> detaylar,
        Instant zaman
) {
}