package com.grup21.otel.dto;

import java.time.LocalDateTime;

public record HataResponse(int durum, String mesaj, LocalDateTime zaman) {

    public HataResponse(int durum, String mesaj) {
        this(durum, mesaj, LocalDateTime.now());
    }
}