package com.grup21.otel.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record RezervasyonResponse(
        Long rezervasyonId,
        String odaNo,
        String odaTipi,
        LocalDate girisTarihi,
        LocalDate cikisTarihi,
        Integer kisiSayisi,
        String durum,
        LocalDateTime olusturmaZamani
) {}