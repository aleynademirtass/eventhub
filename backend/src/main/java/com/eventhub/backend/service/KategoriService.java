package com.eventhub.backend.service;

import com.eventhub.backend.dto.KategoriRequest;
import com.eventhub.backend.dto.KategoriResponse;
import com.eventhub.backend.entity.Kategori;
import com.eventhub.backend.exception.CakismaException;
import com.eventhub.backend.exception.KaynakBulunamadiException;
import com.eventhub.backend.mapper.KategoriMapper;
import com.eventhub.backend.repository.EtkinlikRepository;
import com.eventhub.backend.repository.KategoriRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class KategoriService {

    private final KategoriRepository kategoriRepository;
    private final EtkinlikRepository etkinlikRepository;
    private final KategoriMapper kategoriMapper;

    public KategoriService(KategoriRepository kategoriRepository,
                           EtkinlikRepository etkinlikRepository,
                           KategoriMapper kategoriMapper) {
        this.kategoriRepository = kategoriRepository;
        this.etkinlikRepository = etkinlikRepository;
        this.kategoriMapper = kategoriMapper;
    }

    @Transactional
    public KategoriResponse olustur(KategoriRequest request) {
        if (kategoriRepository.existsByName(request.getName())) {
            throw new CakismaException("Bu isimde bir kategori zaten var.");
        }

        Kategori kategori = new Kategori();
        kategori.setName(request.getName());

        return kategoriMapper.toResponse(kategoriRepository.save(kategori));
    }

    @Transactional(readOnly = true)
    public List<KategoriResponse> hepsiniGetir() {
        return kategoriRepository.findAll().stream()
                .map(kategoriMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public KategoriResponse getir(Long id) {
        return kategoriMapper.toResponse(kategoriBul(id));
    }

    @Transactional
    public KategoriResponse guncelle(Long id, KategoriRequest request) {
        Kategori kategori = kategoriBul(id);

        if (kategoriRepository.existsByNameAndIdNot(request.getName(), id)) {
            throw new CakismaException("Bu isimde bir kategori zaten var.");
        }

        kategori.setName(request.getName());
        // save() çağırmaya gerek yok: transaction içinde değişen entity
        // commit sırasında otomatik UPDATE edilir (dirty checking)
        return kategoriMapper.toResponse(kategori);
    }

    @Transactional
    public void sil(Long id) {
        Kategori kategori = kategoriBul(id);

        if (etkinlikRepository.existsByKategoriId(id)) {
            throw new CakismaException("Bu kategoriye bağlı etkinlikler var, silinemez.");
        }

        kategoriRepository.delete(kategori);
    }

    // Tekrarlanan "bul ya da 404" kodunu tek yere topladık
    private Kategori kategoriBul(Long id) {
        return kategoriRepository.findById(id)
                .orElseThrow(() -> new KaynakBulunamadiException("Kategori bulunamadı."));
    }
}