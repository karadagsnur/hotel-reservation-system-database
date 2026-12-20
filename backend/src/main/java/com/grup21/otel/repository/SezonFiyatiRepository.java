package com.grup21.otel.repository;

import com.grup21.otel.entity.SezonFiyati;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SezonFiyatiRepository extends JpaRepository<SezonFiyati, Long> {

    List<SezonFiyati> findAllByOrderByBaslangic();
}