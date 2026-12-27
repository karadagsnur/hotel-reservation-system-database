package com.grup21.otel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grup21.otel.dto.RezervasyonRequest;
import com.grup21.otel.dto.RezervasyonResponse;
import com.grup21.otel.service.RezervasyonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;

// @Transactional: her test bitince yaptigi degisiklikler geri alinir, veritabani bozulmaz
@SpringBootTest
@Transactional
class RezervasyonServiceTests {

    @Autowired
    private RezervasyonService rezervasyonService;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final LocalDate giris = LocalDate.now().plusYears(2);

    @Test
    void rezervasyonOlusturulur() {
        RezervasyonResponse r = rezervasyonService.olustur(
                new RezervasyonRequest(1L, giris, giris.plusDays(2), 2), "nur_misafir");
        assertEquals("onaylandi", r.durum());
        assertEquals("101", r.odaNo());
    }

    // Trigger: ayni oda, cakisan tarih
    @Test
    void cakisanRezervasyonReddedilir() {
        rezervasyonService.olustur(new RezervasyonRequest(1L, giris, giris.plusDays(3), 2), "nur_misafir");
        assertThrows(DataAccessException.class, () -> rezervasyonService.olustur(
                new RezervasyonRequest(1L, giris.plusDays(1), giris.plusDays(4), 1), "sahil_misafir"));
    }

    // Trigger: Standart oda 2 kisilik
    @Test
    void kapasiteAsilirsaReddedilir() {
        assertThrows(DataAccessException.class, () -> rezervasyonService.olustur(
                new RezervasyonRequest(1L, giris, giris.plusDays(2), 9), "nur_misafir"));
    }

    // seed.sql: 3 numarali rezervasyon Furkan'in
    @Test
    void baskasininRezervasyonuIptalEdilemez() {
        assertThrows(ResponseStatusException.class, () -> rezervasyonService.iptal(3L, "nur_misafir"));
    }

    @Test
    void iptalEdilenTarihTekrarAlinabilir() {
        RezervasyonResponse r = rezervasyonService.olustur(
                new RezervasyonRequest(1L, giris, giris.plusDays(2), 2), "nur_misafir");
        rezervasyonService.iptal(r.rezervasyonId(), "nur_misafir");
        RezervasyonResponse yeni = rezervasyonService.olustur(
                new RezervasyonRequest(1L, giris, giris.plusDays(2), 1), "sahil_misafir");
        assertEquals("onaylandi", yeni.durum());
    }

    @Test
    void misafirKendiRezervasyonlariniGorur() {
        assertFalse(rezervasyonService.benimkiler("nur_misafir").isEmpty());
    }

    // Gecmis tarihli bir rezervasyonu dogrudan veritabanina ekleyip iptal etmeyi
    // deniyoruz
    @Test
    void gecmisRezervasyonIptalEdilemez() {
        jdbcTemplate
                .update("INSERT INTO Rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum) "
                        + "VALUES (2, 1, '2020-01-10', '2020-01-12', 1, 'onaylandi')");
        Long id = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        assertThrows(ResponseStatusException.class, () -> rezervasyonService.iptal(id, "nur_misafir"));
    }
}