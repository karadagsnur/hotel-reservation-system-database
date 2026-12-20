package com.grup21.otel.repository;

import com.grup21.otel.entity.KonaklamaHizmeti;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KonaklamaHizmetiRepository extends JpaRepository<KonaklamaHizmeti, Long> {

    List<KonaklamaHizmeti> findByKonaklamaKonaklamaId(Long konaklamaId);
}