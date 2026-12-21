package com.grup21.otel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grup21.otel.dto.BosOdaResponse;
import com.grup21.otel.repository.OdaRepository;
import com.grup21.otel.service.OdaAramaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@SpringBootTest
class OdaAramaServiceTests {

    @Autowired
    private OdaAramaService odaAramaService;

    @Autowired
    private OdaRepository odaRepository;

    // Iki yil sonrasinda rezervasyon yok: bakimdaki odalar disinda hepsi bos olmali
    @Test
    void uzakTarihteBakimdakilerDisindakiOdalarBos() {
        LocalDate giris = LocalDate.now().plusYears(2);
        long beklenen = odaRepository.findAll().stream()
                .filter(o -> !"bakimda".equals(o.getDurum()))
                .count();
        List<BosOdaResponse> sonuc = odaAramaService.bosOdalar(giris, giris.plusDays(2), null);
        assertEquals(beklenen, sonuc.size());
    }

    @Test
    void odaTipiFiltresiCalisir() {
        LocalDate giris = LocalDate.now().plusYears(2);
        List<BosOdaResponse> sonuc = odaAramaService.bosOdalar(giris, giris.plusDays(2), 1L);
        assertTrue(sonuc.stream().allMatch(o -> o.odaTipiId() == 1L));
    }

    @Test
    void cikisGiristenOnceyseReddedilir() {
        LocalDate giris = LocalDate.now().plusDays(5);
        assertThrows(ResponseStatusException.class,
                () -> odaAramaService.bosOdalar(giris, giris, null));
    }
} 