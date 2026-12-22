package com.grup21.otel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grup21.otel.dto.AylikRaporResponse;
import com.grup21.otel.dto.OdaTipiRequest;
import com.grup21.otel.dto.SezonFiyatiRequest;
import com.grup21.otel.entity.OdaTipi;
import com.grup21.otel.service.RaporService;
import com.grup21.otel.service.YoneticiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;

// @Transactional: her test bitince yaptigi degisiklikler geri alinir
@SpringBootTest
@Transactional
class YoneticiServiceTests {

    @Autowired
    private YoneticiService yoneticiService;

    @Autowired
    private RaporService raporService;

    @Test
    void odaTipiEklenirVeGuncellenir() {
        OdaTipi tip = yoneticiService.odaTipiKaydet(null,
                new OdaTipiRequest("Deneme Tipi", 2, null, new BigDecimal("1500.00")));
        OdaTipi guncel = yoneticiService.odaTipiKaydet(tip.getOdaTipiId(),
                new OdaTipiRequest("Deneme Tipi", 3, "guncellendi", new BigDecimal("1800.00")));
        assertEquals(3, guncel.getKapasite());
    }

    // UNIQUE (uq_oda_tipi_ad): seed.sql'de "Standart" zaten var
    @Test
    void ayniAdliOdaTipiReddedilir() {
        assertThrows(DataAccessException.class, () -> yoneticiService.odaTipiKaydet(null,
                new OdaTipiRequest("Standart", 2, null, new BigDecimal("1000.00"))));
    }

    // Trigger: Standart tipin Kis Sezonu 2026-12-01 / 2027-02-28 arasinda
    @Test
    void cakisanSezonReddedilir() {
        assertThrows(DataAccessException.class, () -> yoneticiService.sezonFiyatiKaydet(null,
                new SezonFiyatiRequest(1L, "Yilbasi", LocalDate.of(2027, 1, 10),
                        LocalDate.of(2027, 1, 20), new BigDecimal("5000.00"))));
    }

    // FOREIGN KEY: Standart tipte odalar var, tip silinemez
    @Test
    void kullanilanOdaTipiSilinemez() {
        assertThrows(DataAccessException.class, () -> yoneticiService.odaTipiSil(1L));
    }

    @Test
    void aylikRaporHesaplanir() {
        AylikRaporResponse rapor = raporService.aylikRapor(2026, 12);
        assertEquals(31, rapor.gunSayisi());
        assertTrue(rapor.odaSayisi() > 0);
    }

    @Test
    void gecersizAyReddedilir() {
        assertThrows(ResponseStatusException.class, () -> raporService.aylikRapor(2026, 13));
    }
}