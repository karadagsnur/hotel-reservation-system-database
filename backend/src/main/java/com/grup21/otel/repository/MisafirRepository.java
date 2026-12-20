package com.grup21.otel.repository;

import com.grup21.otel.entity.Misafir;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MisafirRepository extends JpaRepository<Misafir, Long> {

    boolean existsByEmail(String email);

    boolean existsByTcPasaport(String tcPasaport);
}