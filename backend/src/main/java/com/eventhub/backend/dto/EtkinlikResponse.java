package com.eventhub.backend.dto;

import com.eventhub.backend.entity.EtkinlikDurumu;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@Getter
@Setter
public class EtkinlikResponse {
    private BigDecimal price;
    private Integer availableTickets;
    private Long id;

    private String title;

    private String description;

    private Instant startDate;

    private Instant endDate;

    private Integer capacity;

    private EtkinlikDurumu durum;

    private Long kategoriId;

    private String kategoriAdi;

    private Long mekanId;

    private String mekanAdi;

    private String mekanSehri;

    private Long organizatorId;

    private String organizatorAdi;

    private Instant createdAt;

    public record HataResponse(int status, String mesaj, Map<String, String> detaylar, Instant zaman) {
    }
}