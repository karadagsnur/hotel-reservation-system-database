package com.grup21.otel.dto;

import java.time.LocalDate;

// vw_bugun_giris_cikis view'inin bir satiri
public record GunlukHareketResponse(
        String islem,
        Long rezervasyonId,
        String ad,
        String soyad,
        String telefon,
        String odaNo,
        LocalDate girisTarihi,
        LocalDate cikisTarihi
) {}