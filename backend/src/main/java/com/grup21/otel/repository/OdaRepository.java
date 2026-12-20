package com.grup21.otel.repository;

import com.grup21.otel.entity.Oda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OdaRepository extends JpaRepository<Oda, Long> {

    Optional<Oda> findByOdaNo(String odaNo);

    List<Oda> findAllByOrderByOdaNo();
}