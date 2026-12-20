package com.grup21.otel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grup21.otel.entity.Konaklama;
import com.grup21.otel.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

@SpringBootTest
class RezervasyonRepositoryTests {

    @Autowired private RezervasyonRepository rezervasyonRepository;
    @Autowired private KonaklamaRepository konaklamaRepository;
    @Autowired private KonaklamaHizmetiRepository konaklamaHizmetiRepository;
    @Autowired private OdemeRepository odemeRepository;
    @Autowired private TemizlikKaydiRepository temizlikKaydiRepository;
    @Autowired private IslemLogRepository islemLogRepository;

    // seed.sql: 3 numarali rezervasyon Furkan'in 101'deki tamamlanmis konaklamasi
    @Test
    void konaklamaZinciriOkunur() {
        Konaklama k = konaklamaRepository.findByRezervasyonRezervasyonId(3L).orElseThrow();
        assertEquals("tamamlandi", k.getDurum());
        assertEquals("101", k.getRezervasyon().getOda().getOdaNo());
        assertEquals("Furkan Can", k.getRezervasyon().getMisafir().getAd());
    }

    @Test
    void hizmetVeOdemeOkunur() {
        Long id = konaklamaRepository.findByRezervasyonRezervasyonId(3L).orElseThrow().getKonaklamaId();
        assertEquals("SPA", konaklamaHizmetiRepository.findByKonaklamaKonaklamaId(id).get(0).getHizmet().getAd());
        BigDecimal tutar = odemeRepository.findByKonaklamaKonaklamaId(id).get(0).getTutar();
        assertEquals(0, new BigDecimal("5600").compareTo(tutar));
    }

    @Test
    void misafirinRezervasyonlariOkunur() {
        assertFalse(rezervasyonRepository.findByMisafirMisafirIdOrderByGirisTarihiDesc(1L).isEmpty());
    }

    @Test
    void temizlikVeLogOkunur() {
        assertFalse(temizlikKaydiRepository.findByDurum("tamamlandi").isEmpty());
        assertFalse(islemLogRepository.findTop50ByOrderByLogIdDesc().isEmpty());
    }
}