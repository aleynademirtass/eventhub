package com.eventhub.backend.repository;

import com.eventhub.backend.entity.Etkinlik;
import com.eventhub.backend.entity.EtkinlikDurumu;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.List;

public interface EtkinlikRepository
        extends JpaRepository<Etkinlik, Long>, JpaSpecificationExecutor<Etkinlik> {

    // Liste sorgusunda ilişkileri tek sorguda getirir (N+1 çözümü)
    @Override
    @EntityGraph(attributePaths = {"kategori", "mekan", "organizator"})
    Page<Etkinlik> findAll(Specification<Etkinlik> spec, Pageable pageable);

    boolean existsByKategoriId(Long kategoriId);


    boolean existsByMekanId(Long mekanId);

    // Bu mekanda, verilen kapasiteden BÜYÜK kapasiteli etkinlik var mı?
    boolean existsByMekanIdAndCapacityGreaterThan(Long mekanId, Integer capacity);
    // Bitiş zamanı geçmiş ve hâlâ belirli durumda olan etkinlikler
    List<Etkinlik> findByDurumAndEndDateBefore(EtkinlikDurumu durum, Instant zaman);
}