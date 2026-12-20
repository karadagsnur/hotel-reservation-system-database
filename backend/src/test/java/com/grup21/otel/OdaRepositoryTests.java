package com.grup21.otel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grup21.otel.entity.Oda;
import com.grup21.otel.entity.SezonFiyati;
import com.grup21.otel.repository.EkHizmetRepository;
import com.grup21.otel.repository.OdaRepository;
import com.grup21.otel.repository.SezonFiyatiRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class OdaRepositoryTests {

    @Autowired
    private OdaRepository odaRepository;

    @Autowired
    private SezonFiyatiRepository sezonFiyatiRepository;

    @Autowired
    private EkHizmetRepository ekHizmetRepository;

    @Test
    void odaTipiyleBirlikteOkunur() {
        Oda oda = odaRepository.findByOdaNo("101").orElseThrow();
        assertEquals("Standart", oda.getOdaTipi().getAd());
        assertEquals(2, oda.getOdaTipi().getKapasite());
    }

    @Test
    void sezonFiyatlariOkunur() {
        List<SezonFiyati> sezonlar = sezonFiyatiRepository.findAllByOrderByBaslangic();
        assertFalse(sezonlar.isEmpty());
        assertEquals("Yaz Sezonu", sezonlar.get(0).getSezonAdi());
    }

    @Test
    void ekHizmetlerOkunur() {
        assertFalse(ekHizmetRepository.findAll().isEmpty());
    }
}