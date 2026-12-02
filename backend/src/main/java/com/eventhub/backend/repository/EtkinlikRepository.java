package com.eventhub.backend.repository;

import com.eventhub.backend.entity.Etkinlik;
import com.eventhub.backend.entity.EtkinlikDurumu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtkinlikRepository extends JpaRepository<Etkinlik, Long> {

    // Belirli bir kategoriye ait etkinlikleri getirir
    List<Etkinlik> findByKategoriId(Long kategoriId);

    // Belirli bir mekanda düzenlenen etkinlikleri getirir
    List<Etkinlik> findByMekanId(Long mekanId);

    // Belirli bir organizatörün etkinliklerini getirir
    List<Etkinlik> findByOrganizatorId(Long organizatorId);

    // Durumuna göre etkinlikleri getirir
    List<Etkinlik> findByDurum(EtkinlikDurumu durum);

    // Yayındaki etkinlikleri getirir
    List<Etkinlik> findByDurumOrderByStartDateAsc(EtkinlikDurumu durum);
    boolean existsByKategoriId(Long kategoriId);
}