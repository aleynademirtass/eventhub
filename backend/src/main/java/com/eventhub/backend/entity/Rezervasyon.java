package com.eventhub.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "rezervasyonlar")
@Getter
@Setter
@NoArgsConstructor
public class Rezervasyon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kullanici_id", nullable = false)
    private Kullanici kullanici;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etkinlik_id", nullable = false)
    private Etkinlik etkinlik;

    @Column(nullable = false)
    private Integer adet;

    @Column(name = "toplam_tutar", nullable = false, precision = 10, scale = 2)
    private BigDecimal toplamTutar;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RezervasyonDurumu durum;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        if (durum == null) {
            durum = RezervasyonDurumu.AKTIF;
        }
    }
}