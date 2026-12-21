package com.grup21.otel.service;

import com.grup21.otel.dto.BosOdaResponse;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class OdaAramaService {

    private final JdbcTemplate jdbcTemplate;

    public OdaAramaService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<BosOdaResponse> bosOdalar(LocalDate giris, LocalDate cikis, Long odaTipiId) {
        // Tarihleri prosedurden once kontrol ediyoruz, boylece kullaniciya 400 donuyor
        if (!cikis.isAfter(giris)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cikis tarihi giris tarihinden sonra olmalidir.");
        }
        if (giris.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Gecmis bir tarih icin arama yapilamaz.");
        }

        return jdbcTemplate.query(
                "CALL sp_bos_odalar(?, ?, ?)",
                (satir, sira) -> new BosOdaResponse(
                        satir.getLong("oda_id"),
                        satir.getString("oda_no"),
                        satir.getInt("kat"),
                        satir.getLong("oda_tipi_id"),
                        satir.getString("oda_tipi"),
                        satir.getInt("kapasite"),
                        satir.getBigDecimal("temel_fiyat")),
                giris, cikis, odaTipiId);
    }
}