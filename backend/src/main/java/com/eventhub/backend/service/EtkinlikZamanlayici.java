package com.eventhub.backend.service;

import com.eventhub.backend.entity.Etkinlik;
import com.eventhub.backend.entity.EtkinlikDurumu;
import com.eventhub.backend.repository.EtkinlikRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class EtkinlikZamanlayici {

    private static final Logger log = LoggerFactory.getLogger(EtkinlikZamanlayici.class);

    private final EtkinlikRepository etkinlikRepository;

    public EtkinlikZamanlayici(EtkinlikRepository etkinlikRepository) {
        this.etkinlikRepository = etkinlikRepository;
    }

    // Her 1 dakikada bir çalışır (önceki çalışma bittikten 60 sn sonra)
    @Scheduled(initialDelay = 30_000, fixedDelay = 60_000)
    @Transactional
    public void bitenEtkinlikleriTamamla() {
        List<Etkinlik> biten = etkinlikRepository
                .findByDurumAndEndDateBefore(EtkinlikDurumu.YAYINDA, Instant.now());

        for (Etkinlik etkinlik : biten) {
            etkinlik.setDurum(EtkinlikDurumu.TAMAMLANDI);
        }

        if (!biten.isEmpty()) {
            log.info("{} etkinlik TAMAMLANDI durumuna alındı.", biten.size());
        }
    }
}