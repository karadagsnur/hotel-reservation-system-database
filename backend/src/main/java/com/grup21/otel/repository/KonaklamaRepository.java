package com.grup21.otel.repository;

import com.grup21.otel.entity.Konaklama;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KonaklamaRepository extends JpaRepository<Konaklama, Long> {

    Optional<Konaklama> findByRezervasyonRezervasyonId(Long rezervasyonId);
}