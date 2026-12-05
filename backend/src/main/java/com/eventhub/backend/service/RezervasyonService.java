package com.eventhub.backend.service;

import com.eventhub.backend.dto.RezervasyonRequest;
import com.eventhub.backend.dto.RezervasyonResponse;
import com.eventhub.backend.entity.Etkinlik;
import com.eventhub.backend.entity.EtkinlikDurumu;
import com.eventhub.backend.entity.Kullanici;
import com.eventhub.backend.entity.Rezervasyon;
import com.eventhub.backend.entity.RezervasyonDurumu;
import com.eventhub.backend.entity.Rol;
import com.eventhub.backend.exception.CakismaException;
import com.eventhub.backend.exception.IsKuraliException;
import com.eventhub.backend.exception.KaynakBulunamadiException;
import com.eventhub.backend.exception.YetkisizIslemException;
import com.eventhub.backend.mapper.RezervasyonMapper;
import com.eventhub.backend.repository.EtkinlikRepository;
import com.eventhub.backend.repository.KullaniciRepository;
import com.eventhub.backend.repository.RezervasyonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class RezervasyonService {

    private final RezervasyonRepository rezervasyonRepository;
    private final EtkinlikRepository etkinlikRepository;
    private final KullaniciRepository kullaniciRepository;
    private final RezervasyonMapper rezervasyonMapper;

    public RezervasyonService(RezervasyonRepository rezervasyonRepository,
                              EtkinlikRepository etkinlikRepository,
                              KullaniciRepository kullaniciRepository,
                              RezervasyonMapper rezervasyonMapper) {
        this.rezervasyonRepository = rezervasyonRepository;
        this.etkinlikRepository = etkinlikRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.rezervasyonMapper = rezervasyonMapper;
    }

    // Kullanıcı artık token'dan geliyor (request'ten değil)
    @Transactional
    public RezervasyonResponse olustur(RezervasyonRequest request, Long kullaniciId) {
        Kullanici kullanici = kullaniciRepository.findById(kullaniciId)
                .orElseThrow(() -> new KaynakBulunamadiException("Kullanıcı bulunamadı."));

        Etkinlik etkinlik = etkinlikRepository.findById(request.getEtkinlikId())
                .orElseThrow(() -> new KaynakBulunamadiException("Etkinlik bulunamadı."));

        if (etkinlik.getDurum() != EtkinlikDurumu.YAYINDA) {
            throw new IsKuraliException(
                    "Sadece yayındaki etkinlikler için rezervasyon yapılabilir.");
        }
        if (!etkinlik.getStartDate().isAfter(Instant.now())) {
            throw new IsKuraliException("Başlamış etkinlik için rezervasyon yapılamaz.");
        }
        if (request.getAdet() > etkinlik.getAvailableTickets()) {
            throw new CakismaException(
                    "Yeterli bilet yok. Kalan: " + etkinlik.getAvailableTickets());
        }

        // Bilet düşür. Commit'te UPDATE ... WHERE id=? AND version=? çalışır.
        etkinlik.setAvailableTickets(etkinlik.getAvailableTickets() - request.getAdet());

        Rezervasyon rezervasyon = new Rezervasyon();
        rezervasyon.setKullanici(kullanici);
        rezervasyon.setEtkinlik(etkinlik);
        rezervasyon.setAdet(request.getAdet());
        rezervasyon.setToplamTutar(
                etkinlik.getPrice().multiply(BigDecimal.valueOf(request.getAdet())));
        rezervasyon.setDurum(RezervasyonDurumu.AKTIF);

        return rezervasyonMapper.toResponse(rezervasyonRepository.save(rezervasyon));
    }

    @Transactional(readOnly = true)
    public List<RezervasyonResponse> kullanicininRezervasyonlari(Long kullaniciId) {
        return rezervasyonRepository.findByKullaniciIdOrderByCreatedAtDesc(kullaniciId)
                .stream().map(rezervasyonMapper::toResponse).toList();
    }

    @Transactional
    public RezervasyonResponse iptalEt(Long id, Long kullaniciId, Rol rol) {
        Rezervasyon rezervasyon = rezervasyonRepository.findById(id)
                .orElseThrow(() -> new KaynakBulunamadiException("Rezervasyon bulunamadı."));

        // Sahiplik: başkasının rezervasyonunu sadece admin iptal edebilir
        if (rol != Rol.ADMIN && !rezervasyon.getKullanici().getId().equals(kullaniciId)) {
            throw new YetkisizIslemException("Bu rezervasyon size ait değil.");
        }

        if (rezervasyon.getDurum() != RezervasyonDurumu.AKTIF) {
            throw new IsKuraliException("Bu rezervasyon zaten iptal edilmiş.");
        }

        Etkinlik etkinlik = rezervasyon.getEtkinlik();
        if (!etkinlik.getStartDate().isAfter(Instant.now())) {
            throw new IsKuraliException("Başlamış etkinliğin rezervasyonu iptal edilemez.");
        }

        rezervasyon.setDurum(RezervasyonDurumu.IPTAL);
        etkinlik.setAvailableTickets(etkinlik.getAvailableTickets() + rezervasyon.getAdet());

        return rezervasyonMapper.toResponse(rezervasyon);
    }
}