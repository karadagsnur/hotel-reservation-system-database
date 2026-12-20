package com.grup21.otel.repository;

import com.grup21.otel.entity.Odeme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OdemeRepository extends JpaRepository<Odeme, Long> {

    List<Odeme> findByKonaklamaKonaklamaId(Long konaklamaId);
}