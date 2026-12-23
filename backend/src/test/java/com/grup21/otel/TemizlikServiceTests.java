package com.grup21.otel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grup21.otel.dto.TemizlikRequest;
import com.grup21.otel.dto.TemizlikResponse;
import com.grup21.otel.service.TemizlikService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// seed.sql: 3 numarali temizlik kaydi "bekliyor", oda 202 (oda_id 4) "temizlikte".
// Beyza (personel 3) kat gorevlisi, Sefa (personel 1) resepsiyonist.
@SpringBootTest
@Transactional
class TemizlikServiceTests {

    @Autowired
    private TemizlikService temizlikService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Trigger'in gercekten calistigini gormek icin odayi once "temizlikte" yapiyoruz
    // (test bitince bu degisiklik de geri alinir)
    private void odayiTemizligeAl() {
        jdbcTemplate.update("UPDATE Oda SET durum = 'temizlikte' WHERE oda_id = 4");
    }

    @Test
    void bekleyenTemizlikListelenir() {
        assertFalse(temizlikService.bekleyenler().isEmpty());
    }

    // Trigger: temizlik tamamlaninca oda musait olur
    @Test
    void temizlikTamamlanincaOdaMusaitOlur() {
        odayiTemizligeAl();
        TemizlikResponse cevap = temizlikService.tamamla(3L);
        assertEquals("tamamlandi", cevap.durum());
        assertEquals("musait", cevap.odaDurumu());
    }

    @Test
    void tamamlanmisTemizlikTekrarTamamlanamaz() {
        temizlikService.tamamla(3L);
        assertThrows(ResponseStatusException.class, () -> temizlikService.tamamla(3L));
    }

    @Test
    void yeniTemizlikKaydiOdayiMusaitYapar() {
        odayiTemizligeAl();
        TemizlikResponse cevap = temizlikService.kaydet(new TemizlikRequest(4L, 3L, "Hizli temizlik"));
        assertEquals("musait", cevap.odaDurumu());
    }

    @Test
    void resepsiyonistTemizlikKaydiGiremez() {
        assertThrows(ResponseStatusException.class,
                () -> temizlikService.kaydet(new TemizlikRequest(4L, 1L, null)));
    }
}
