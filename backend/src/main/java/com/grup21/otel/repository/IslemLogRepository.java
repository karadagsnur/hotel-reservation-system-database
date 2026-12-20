package com.grup21.otel.repository;

import com.grup21.otel.entity.IslemLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IslemLogRepository extends JpaRepository<IslemLog, Long> {

    List<IslemLog> findTop50ByOrderByLogIdDesc();
}