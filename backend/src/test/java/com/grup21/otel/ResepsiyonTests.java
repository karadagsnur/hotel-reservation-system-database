package com.grup21.otel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grup21.otel.dto.HesapResponse;
import com.grup21.otel.repository.OdaRepository;
import com.grup21.otel.service.KonaklamaService;
import com.grup21.otel.service.ResepsiyonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@SpringBootTest
class ResepsiyonTests {

    @Autowired private ResepsiyonService resepsiyonService;
    @Autowired private KonaklamaService konaklamaService;
    @Autowired private OdaRepository odaRepository;

    @Test
    void odaDurumuViewHerOdayiListeler() {
        assertEquals(odaRepository.count(), resepsiyonService.odaDurumlari().size());
    }

    @Test
    void gunlukListeCalisir() {
        assertNotNull(resepsiyonService.bugunkuGirisCikislar());
    }

    // seed.sql: 2 numarali konaklama 2 gece x 2050 + SPA 1500 = 5600, tamami odenmis
    @Test
    void hesapProseduruDogruHesaplar() {
        HesapResponse h = konaklamaService.hesap(2L);
        assertEquals(2, h.geceSayisi());
        assertEquals(0, new BigDecimal("5600").compareTo(h.toplam()));
        assertEquals(0, BigDecimal.ZERO.compareTo(h.kalan()));
    }

    // seed.sql: 4 numarali rezervasyon iptal edilmis
    @Test
    void iptalEdilmisRezervasyonaCheckinYapilamaz() {
        assertThrows(ResponseStatusException.class,
                () -> konaklamaService.checkin(4L, "sefa_resepsiyon"));
    }
}