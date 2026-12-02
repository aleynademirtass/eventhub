package com.eventhub.backend.repository;

import com.eventhub.backend.entity.Mekan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MekanRepository extends JpaRepository<Mekan, Long> {

    List<Mekan> findByCity(String city);
}