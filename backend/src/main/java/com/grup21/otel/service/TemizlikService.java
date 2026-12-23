package com.grup21.otel.service;

import com.grup21.otel.dto.TemizlikRequest;
import com.grup21.otel.dto.TemizlikResponse;
import com.grup21.otel.entity.Oda;
import com.grup21.otel.entity.Personel;
import com.grup21.otel.entity.TemizlikKaydi;
import com.grup21.otel.repository.OdaRepository;
import com.grup21.otel.repository.PersonelRepository;
import com.grup21.otel.repository.TemizlikKaydiRepository;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

// Odayi "musait" yapan biz degiliz: temizlik kaydi "tamamlandi" olunca
// trg_temizlik_insert / trg_temizlik_update trigger'lari odayi musait yapar.
@Service
@Transactional
public class TemizlikService {

    private final TemizlikKaydiRepository temizlikKaydiRepository;
    private final OdaRepository odaRepository;
    private final PersonelRepository personelRepository;
    private final EntityManager entityManager;

    public TemizlikService(TemizlikKaydiRepository temizlikKaydiRepository,
                           OdaRepository odaRepository,
                           PersonelRepository personelRepository,
                           EntityManager entityManager) {
        this.temizlikKaydiRepository = temizlikKaydiRepository;
        this.odaRepository = odaRepository;
        this.personelRepository = personelRepository;
        this.entityManager = entityManager;
    }

    public List<TemizlikResponse> bekleyenler() {
        return temizlikKaydiRepository.findByDurum("bekliyor").stream()
                .map(this::cevap)
                .toList();
    }

    // Yeni, tamamlanmis temizlik kaydi: insert trigger'i odayi musait yapar
    public TemizlikResponse kaydet(TemizlikRequest istek) {
        Oda oda = odaRepository.findById(istek.odaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Oda bulunamadi."));
        Personel personel = personelRepository.findById(istek.personelId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Personel bulunamadi."));
        if (!"kat_gorevlisi".equals(personel.getGorev())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Temizlik kaydi yalnizca kat gorevlisi icin girilebilir.");
        }

        TemizlikKaydi kayit = new TemizlikKaydi();
        kayit.setOda(oda);
        kayit.setPersonel(personel);
        kayit.setTemizlikZamani(LocalDateTime.now());
        kayit.setNotlar(istek.notlar());
        kayit.setDurum("tamamlandi");
        temizlikKaydiRepository.saveAndFlush(kayit);
        return cevap(kayit);
    }

    // Bekleyen kaydi tamamla: update trigger'i odayi musait yapar
    public TemizlikResponse tamamla(Long temizlikId) {
        TemizlikKaydi kayit = temizlikKaydiRepository.findById(temizlikId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Temizlik kaydi bulunamadi."));
        if ("tamamlandi".equals(kayit.getDurum())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu temizlik zaten tamamlanmis.");
        }
        kayit.setDurum("tamamlandi");
        kayit.setTemizlikZamani(LocalDateTime.now());
        temizlikKaydiRepository.saveAndFlush(kayit);
        return cevap(kayit);
    }

    private TemizlikResponse cevap(TemizlikKaydi k) {
        // Trigger odayi Java'nin haberi olmadan degistirdi; guncel durumu veritabanindan tekrar okuyoruz
        entityManager.refresh(k.getOda());
        return new TemizlikResponse(k.getTemizlikId(), k.getOda().getOdaNo(),
                k.getPersonel().getAd() + " " + k.getPersonel().getSoyad(),
                k.getTemizlikZamani(), k.getNotlar(), k.getDurum(), k.getOda().getDurum());
    }
}
