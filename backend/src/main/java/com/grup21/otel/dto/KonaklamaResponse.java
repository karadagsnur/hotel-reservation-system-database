package com.grup21.otel.dto;

import java.time.LocalDateTime;

public record KonaklamaResponse(
        Long konaklamaId,
        Long rezervasyonId,
        String odaNo,
        String misafir,
        LocalDateTime checkinZamani,
        String durum
) {}