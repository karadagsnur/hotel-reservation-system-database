package com.grup21.otel.repository;

import com.grup21.otel.entity.Rezervasyon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RezervasyonRepository extends JpaRepository<Rezervasyon, Long> {

    List<Rezervasyon> findByMisafirMisafirIdOrderByGirisTarihiDesc(Long misafirId);
}