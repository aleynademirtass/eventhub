package com.eventhub.backend.service;

import com.eventhub.backend.dto.EtkinlikRequest;
import com.eventhub.backend.dto.EtkinlikResponse;
import com.eventhub.backend.dto.SayfaResponse;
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
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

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
            throw new IsKuraliException(
                    "Etkinlik bitiş tarihi başlangıç tarihinden sonra olmalıdır.");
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
            throw new IsKuraliException("Bu kullanıcı organizatör yetkisine sahip değil.");
        }

        // Entity oluşturma
        Etkinlik etkinlik = new Etkinlik();
        etkinlik.setTitle(request.getTitle());
        etkinlik.setDescription(request.getDescription());
        etkinlik.setStartDate(request.getStartDate());
        etkinlik.setEndDate(request.getEndDate());
        etkinlik.setCapacity(request.getCapacity());
        etkinlik.setPrice(request.getPrice());
        etkinlik.setKategori(kategori);
        etkinlik.setMekan(mekan);
        etkinlik.setOrganizator(organizator);
        etkinlik.setDurum(EtkinlikDurumu.TASLAK);

        // Veritabanına kaydetme
        Etkinlik kaydedilenEtkinlik = etkinlikRepository.save(etkinlik);

        // Entity -> Response DTO dönüşümü
        return etkinlikMapper.toResponse(kaydedilenEtkinlik);
    }

    // Etkinlik listeleme: filtreleme + sayfalama
    @Transactional(readOnly = true)
    public SayfaResponse<EtkinlikResponse> listele(
            Long kategoriId, String sehir, EtkinlikDurumu durum, String q,
            int sayfa, int boyut) {

        // İstemciden gelen sayıya güvenme: boyutu 1-50 arasına sıkıştır
        int guvenliBoyut = Math.min(Math.max(boyut, 1), 50);
        int guvenliSayfa = Math.max(sayfa, 0);

        Specification<Etkinlik> spec = (root, query, cb) -> {
            List<Predicate> kosullar = new ArrayList<>();

            if (kategoriId != null) {
                kosullar.add(cb.equal(root.get("kategori").get("id"), kategoriId));
            }
            if (sehir != null && !sehir.isBlank()) {
                kosullar.add(cb.equal(
                        cb.lower(root.get("mekan").get("city")),
                        sehir.trim().toLowerCase()));
            }
            if (durum != null) {
                kosullar.add(cb.equal(root.get("durum"), durum));
            }
            if (q != null && !q.isBlank()) {
                kosullar.add(cb.like(
                        cb.lower(root.get("title")),
                        "%" + q.trim().toLowerCase() + "%"));
            }

            return cb.and(kosullar.toArray(new Predicate[0]));
        };

        Pageable pageable = PageRequest.of(
                guvenliSayfa, guvenliBoyut, Sort.by("startDate").ascending());

        Page<Etkinlik> sonuc = etkinlikRepository.findAll(spec, pageable);

        return new SayfaResponse<>(
                sonuc.getContent().stream().map(etkinlikMapper::toResponse).toList(),
                sonuc.getNumber(),
                sonuc.getSize(),
                sonuc.getTotalElements(),
                sonuc.getTotalPages()
        );
    }

    // Tek etkinlik getirme
    @Transactional(readOnly = true)
    public EtkinlikResponse getir(Long id) {
        Etkinlik etkinlik = etkinlikRepository.findById(id)
                .orElseThrow(() -> new KaynakBulunamadiException("Etkinlik bulunamadı."));
        return etkinlikMapper.toResponse(etkinlik);
    }
    @Transactional
    public EtkinlikResponse guncelle(Long id, EtkinlikRequest request) {
        Etkinlik etkinlik = etkinlikBul(id);

        if (etkinlik.getDurum() != EtkinlikDurumu.TASLAK) {
            throw new IsKuraliException("Sadece taslak etkinlikler güncellenebilir.");
        }
        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new IsKuraliException("Etkinlik bitiş tarihi başlangıç tarihinden sonra olmalıdır.");
        }

        Kategori kategori = kategoriRepository.findById(request.getKategoriId())
                .orElseThrow(() -> new KaynakBulunamadiException("Kategori bulunamadı."));
        Mekan mekan = mekanRepository.findById(request.getMekanId())
                .orElseThrow(() -> new KaynakBulunamadiException("Mekan bulunamadı."));

        if (request.getCapacity() > mekan.getCapacity()) {
            throw new IsKuraliException("Etkinlik kapasitesi mekan kapasitesini aşamaz.");
        }

        etkinlik.setTitle(request.getTitle());
        etkinlik.setDescription(request.getDescription());
        etkinlik.setStartDate(request.getStartDate());
        etkinlik.setEndDate(request.getEndDate());
        etkinlik.setPrice(request.getPrice());
        etkinlik.setCapacity(request.getCapacity());
        etkinlik.setAvailableTickets(request.getCapacity()); // taslakta rezervasyon yok
        etkinlik.setKategori(kategori);
        etkinlik.setMekan(mekan);
        // save() gerekmez: dirty checking commit'te UPDATE atar

        return etkinlikMapper.toResponse(etkinlik);
    }

    @Transactional
    public EtkinlikResponse yayinla(Long id) {
        Etkinlik etkinlik = etkinlikBul(id);
        if (etkinlik.getDurum() != EtkinlikDurumu.TASLAK) {
            throw new IsKuraliException("Sadece taslak etkinlikler yayınlanabilir.");
        }
        etkinlik.setDurum(EtkinlikDurumu.YAYINDA);
        return etkinlikMapper.toResponse(etkinlik);
    }

    @Transactional
    public EtkinlikResponse iptalEt(Long id) {
        Etkinlik etkinlik = etkinlikBul(id);
        if (etkinlik.getDurum() == EtkinlikDurumu.IPTAL
                || etkinlik.getDurum() == EtkinlikDurumu.TAMAMLANDI) {
            throw new IsKuraliException("Bu etkinlik iptal edilemez.");
        }
        etkinlik.setDurum(EtkinlikDurumu.IPTAL);
        return etkinlikMapper.toResponse(etkinlik);
    }

    private Etkinlik etkinlikBul(Long id) {
        return etkinlikRepository.findById(id)
                .orElseThrow(() -> new KaynakBulunamadiException("Etkinlik bulunamadı."));
    }
}