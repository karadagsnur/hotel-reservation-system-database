package com.grup21.otel.service;

import com.grup21.otel.dto.AylikRaporResponse;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RaporService {

    private final JdbcTemplate jdbcTemplate;

    public RaporService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Hesabi sp_aylik_rapor proseduru yapar; Java yalnizca cagirir ve sonucu dondurur.
    public AylikRaporResponse aylikRapor(int yil, int ay) {
        // Prosedur de kontrol ediyor; burada da bakiyoruz ki kullanici 400 alsin
        if (yil < 2000 || yil > 2100 || ay < 1 || ay > 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gecersiz yil veya ay.");
        }
        return jdbcTemplate.queryForObject(
                "CALL sp_aylik_rapor(?, ?)",
                (satir, sira) -> new AylikRaporResponse(
                        satir.getInt("yil"),
                        satir.getInt("ay"),
                        satir.getInt("gun_sayisi"),
                        satir.getInt("oda_sayisi"),
                        satir.getInt("toplam_oda_gecesi"),
                        satir.getInt("dolu_oda_gecesi"),
                        satir.getBigDecimal("doluluk_yuzdesi"),
                        satir.getBigDecimal("gelir")),
                yil, ay);
    }
}