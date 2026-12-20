package com.grup21.otel.repository;

import com.grup21.otel.entity.TemizlikKaydi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TemizlikKaydiRepository extends JpaRepository<TemizlikKaydi, Long> {

    List<TemizlikKaydi> findByDurum(String durum);
}