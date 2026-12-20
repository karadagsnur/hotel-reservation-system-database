package com.grup21.otel.repository;

import com.grup21.otel.entity.EkHizmet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EkHizmetRepository extends JpaRepository<EkHizmet, Long> {

    boolean existsByAd(String ad);
}