package com.eventhub.backend.dto;

import com.eventhub.backend.entity.RezervasyonDurumu;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class RezervasyonResponse {

    private Long id;
    private Long kullaniciId;
    private Long etkinlikId;
    private String etkinlikBasligi;
    private Integer adet;
    private BigDecimal toplamTutar;
    private RezervasyonDurumu durum;
    private Instant createdAt;
}