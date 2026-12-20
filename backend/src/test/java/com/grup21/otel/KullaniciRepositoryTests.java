package com.grup21.otel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grup21.otel.entity.Kullanici;
import com.grup21.otel.repository.KullaniciRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class KullaniciRepositoryTests {

    @Autowired
    private KullaniciRepository kullaniciRepository;

    @Test
    void misafirHesabiBulunur() {
        Kullanici k = kullaniciRepository.findByKullaniciAdi("nur_misafir").orElseThrow();
        assertEquals("misafir", k.getRol());
        assertEquals("Nur", k.getMisafir().getAd());
    }

    @Test
    void personelHesabiBulunur() {
        Kullanici k = kullaniciRepository.findByKullaniciAdi("sefa_resepsiyon").orElseThrow();
        assertEquals("resepsiyon", k.getRol());
        assertEquals("Sefa", k.getPersonel().getAd());
    }
}