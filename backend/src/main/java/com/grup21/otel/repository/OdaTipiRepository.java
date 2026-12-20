package com.grup21.otel.repository;

import com.grup21.otel.entity.OdaTipi;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OdaTipiRepository extends JpaRepository<OdaTipi, Long> {

    boolean existsByAd(String ad);
}