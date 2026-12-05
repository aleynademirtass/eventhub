package com.eventhub.backend.repository;

import com.eventhub.backend.entity.Rezervasyon;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RezervasyonRepository extends JpaRepository<Rezervasyon, Long> {

    @EntityGraph(attributePaths = {"kullanici", "etkinlik"})
    List<Rezervasyon> findByKullaniciIdOrderByCreatedAtDesc(Long kullaniciId);
}