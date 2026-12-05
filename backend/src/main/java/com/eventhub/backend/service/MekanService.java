package com.eventhub.backend.service;

import com.eventhub.backend.dto.MekanRequest;
import com.eventhub.backend.dto.MekanResponse;
import com.eventhub.backend.entity.Mekan;
import com.eventhub.backend.exception.CakismaException;
import com.eventhub.backend.exception.KaynakBulunamadiException;
import com.eventhub.backend.mapper.MekanMapper;
import com.eventhub.backend.repository.EtkinlikRepository;
import com.eventhub.backend.repository.MekanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MekanService {

    private final MekanRepository mekanRepository;
    private final EtkinlikRepository etkinlikRepository;
    private final MekanMapper mekanMapper;

    public MekanService(MekanRepository mekanRepository,
                        EtkinlikRepository etkinlikRepository,
                        MekanMapper mekanMapper) {
        this.mekanRepository = mekanRepository;
        this.etkinlikRepository = etkinlikRepository;
        this.mekanMapper = mekanMapper;
    }

    @Transactional
    public MekanResponse olustur(MekanRequest request) {
        Mekan mekan = new Mekan();
        alanlariDoldur(mekan, request);
        return mekanMapper.toResponse(mekanRepository.save(mekan));
    }

    @Transactional(readOnly = true)
    public List<MekanResponse> hepsiniGetir(String sehir) {
        List<Mekan> mekanlar = (sehir == null || sehir.isBlank())
                ? mekanRepository.findAll()
                : mekanRepository.findByCity(sehir.trim());

        return mekanlar.stream().map(mekanMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MekanResponse getir(Long id) {
        return mekanMapper.toResponse(mekanBul(id));
    }

    @Transactional
    public MekanResponse guncelle(Long id, MekanRequest request) {
        Mekan mekan = mekanBul(id);

        // Mevcut bir etkinliğin kapasitesinin altına inilemez
        if (etkinlikRepository.existsByMekanIdAndCapacityGreaterThan(id, request.getCapacity())) {
            throw new CakismaException(
                    "Bu mekanda, yeni kapasiteden büyük kapasiteli etkinlikler var.");
        }

        alanlariDoldur(mekan, request);
        // save() gerekmez: dirty checking commit'te UPDATE atar
        return mekanMapper.toResponse(mekan);
    }

    @Transactional
    public void sil(Long id) {
        Mekan mekan = mekanBul(id);

        if (etkinlikRepository.existsByMekanId(id)) {
            throw new CakismaException("Bu mekana bağlı etkinlikler var, silinemez.");
        }

        mekanRepository.delete(mekan);
    }

    private Mekan mekanBul(Long id) {
        return mekanRepository.findById(id)
                .orElseThrow(() -> new KaynakBulunamadiException("Mekan bulunamadı."));
    }

    private void alanlariDoldur(Mekan mekan, MekanRequest request) {
        mekan.setName(request.getName().trim());
        mekan.setCity(request.getCity().trim());
        mekan.setAddress(request.getAddress().trim());
        mekan.setCapacity(request.getCapacity());
    }
}