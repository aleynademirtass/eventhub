package com.eventhub.backend.service;

import com.eventhub.backend.dto.EtkinlikRequest;
import com.eventhub.backend.dto.EtkinlikResponse;
import com.eventhub.backend.entity.Etkinlik;
import com.eventhub.backend.entity.EtkinlikDurumu;
import com.eventhub.backend.entity.Kategori;
import com.eventhub.backend.entity.Kullanici;
import com.eventhub.backend.entity.Mekan;
import com.eventhub.backend.entity.Rol;

import com.eventhub.backend.exception.IsKuraliException;
import com.eventhub.backend.exception.KaynakBulunamadiException;
import com.eventhub.backend.mapper.EtkinlikMapper;
import com.eventhub.backend.repository.EtkinlikRepository;
import com.eventhub.backend.repository.KategoriRepository;
import com.eventhub.backend.repository.KullaniciRepository;
import com.eventhub.backend.repository.MekanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class EtkinlikService {

    private final EtkinlikRepository etkinlikRepository;
    private final KategoriRepository kategoriRepository;
    private final MekanRepository mekanRepository;
    private final KullaniciRepository kullaniciRepository;
    private final EtkinlikMapper etkinlikMapper;

    public EtkinlikService(
            EtkinlikRepository etkinlikRepository,
            KategoriRepository kategoriRepository,
            MekanRepository mekanRepository,
            KullaniciRepository kullaniciRepository,
            EtkinlikMapper etkinlikMapper) {

        this.etkinlikRepository = etkinlikRepository;
        this.kategoriRepository = kategoriRepository;
        this.mekanRepository = mekanRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.etkinlikMapper = etkinlikMapper;
    }

    // Etkinlik oluşturma
    @Transactional
    public EtkinlikResponse etkinlikOlustur(EtkinlikRequest request) {

        // Başlangıç ve bitiş tarihi kontrolü
        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new IllegalArgumentException(
                    "Etkinlik bitiş tarihi başlangıç tarihinden sonra olmalıdır."
            );
        }

        Kategori kategori = kategoriRepository.findById(request.getKategoriId())
                .orElseThrow(() -> new KaynakBulunamadiException("Kategori bulunamadı."));

        Mekan mekan = mekanRepository.findById(request.getMekanId())
                .orElseThrow(() -> new KaynakBulunamadiException("Mekan bulunamadı."));

        // Kapasite kontrolü
        if (request.getCapacity() > mekan.getCapacity()) {
            throw new IsKuraliException("Etkinlik kapasitesi mekan kapasitesini aşamaz.");
        }

        Kullanici organizator = kullaniciRepository.findById(request.getOrganizatorId())
                .orElseThrow(() -> new KaynakBulunamadiException("Organizatör bulunamadı."));

        // Rol kontrolü
        if (organizator.getRol() != Rol.ORGANIZATOR) {
            throw new IllegalArgumentException(
                    "Bu kullanıcı organizatör yetkisine sahip değil."
            );
        }

        // Entity oluşturma
        Etkinlik etkinlik = new Etkinlik();

        etkinlik.setTitle(request.getTitle());
        etkinlik.setDescription(request.getDescription());
        etkinlik.setStartDate(request.getStartDate());
        etkinlik.setEndDate(request.getEndDate());
        etkinlik.setCapacity(request.getCapacity());
        etkinlik.setKategori(kategori);
        etkinlik.setMekan(mekan);
        etkinlik.setOrganizator(organizator);
        etkinlik.setDurum(EtkinlikDurumu.TASLAK);
        etkinlik.setPrice(request.getPrice());
        // Veritabanına kaydetme
        Etkinlik kaydedilenEtkinlik = etkinlikRepository.save(etkinlik);
        etkinlik.setPrice(request.getPrice());
        // Entity -> Response DTO dönüşümü
        return etkinlikMapper.toResponse(kaydedilenEtkinlik);
    }
}