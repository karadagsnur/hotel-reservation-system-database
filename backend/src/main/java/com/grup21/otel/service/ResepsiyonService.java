package com.grup21.otel.service;

import com.grup21.otel.dto.GunlukHareketResponse;
import com.grup21.otel.dto.OdaDurumResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;

@Service
public class ResepsiyonService {

    private final JdbcTemplate jdbcTemplate;

    public ResepsiyonService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<GunlukHareketResponse> bugunkuGirisCikislar() {
        return jdbcTemplate.query(
                "SELECT * FROM vw_bugun_giris_cikis ORDER BY islem DESC, oda_no",
                (satir, sira) -> new GunlukHareketResponse(
                        satir.getString("islem"),
                        satir.getLong("rezervasyon_id"),
                        satir.getString("ad"),
                        satir.getString("soyad"),
                        satir.getString("telefon"),
                        satir.getString("oda_no"),
                        satir.getDate("giris_tarihi").toLocalDate(),
                        satir.getDate("cikis_tarihi").toLocalDate()));
    }

    public List<OdaDurumResponse> odaDurumlari() {
        return jdbcTemplate.query(
                "SELECT * FROM vw_oda_durum ORDER BY oda_no",
                (satir, sira) -> {
                    Timestamp sonTemizlik = satir.getTimestamp("son_temizlik");
                    return new OdaDurumResponse(
                            satir.getLong("oda_id"),
                            satir.getString("oda_no"),
                            satir.getInt("kat"),
                            satir.getString("oda_tipi"),
                            satir.getString("durum"),
                            sonTemizlik == null ? null : sonTemizlik.toLocalDateTime());
                });
    }
}