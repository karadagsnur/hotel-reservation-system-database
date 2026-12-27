package com.grup21.otel.service;

import com.grup21.otel.dto.RezervasyonRequest;
import com.grup21.otel.dto.RezervasyonResponse;
import com.grup21.otel.entity.Kullanici;
import com.grup21.otel.entity.Misafir;
import com.grup21.otel.entity.Oda;
import com.grup21.otel.entity.Rezervasyon;
import com.grup21.otel.repository.KullaniciRepository;
import com.grup21.otel.repository.OdaRepository;
import com.grup21.otel.repository.RezervasyonRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RezervasyonService {

    private final RezervasyonRepository rezervasyonRepository;
    private final OdaRepository odaRepository;
    private final KullaniciRepository kullaniciRepository;

    public RezervasyonService(RezervasyonRepository rezervasyonRepository,
                              OdaRepository odaRepository,
                              KullaniciRepository kullaniciRepository) {
        this.rezervasyonRepository = rezervasyonRepository;
        this.odaRepository = odaRepository;
        this.kullaniciRepository = kullaniciRepository;
    }

    // Cakisma ve kapasite kontrolunu veritabanindaki trigger'lar yapar.
    // Trigger reddederse GlobalExceptionHandler 409 ve trigger'in mesajini dondurur.
    @Transactional
    public RezervasyonResponse olustur(RezervasyonRequest istek, String kullaniciAdi) {
        Misafir misafir = misafirBul(kullaniciAdi);

        if (!istek.cikisTarihi().isAfter(istek.girisTarihi())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cikis tarihi giris tarihinden sonra olmalidir.");
        }
        if (istek.girisTarihi().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Gecmis bir tarih icin rezervasyon yapilamaz.");
        }

        Oda oda = odaRepository.findById(istek.odaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Oda bulunamadi."));
        if ("bakimda".equals(oda.getDurum())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu oda bakimda, rezervasyon yapilamaz.");
        }

        Rezervasyon rezervasyon = new Rezervasyon();
        rezervasyon.setMisafir(misafir);
        rezervasyon.setOda(oda);
        rezervasyon.setGirisTarihi(istek.girisTarihi());
        rezervasyon.setCikisTarihi(istek.cikisTarihi());
        rezervasyon.setKisiSayisi(istek.kisiSayisi());
        rezervasyon.setDurum("onaylandi");
        rezervasyon.setOlusturmaZamani(LocalDateTime.now());
        // saveAndFlush: trigger hemen calissin, hata varsa burada ortaya ciksin
        rezervasyonRepository.saveAndFlush(rezervasyon);

        return cevap(rezervasyon);
    }

    @Transactional
    public RezervasyonResponse iptal(Long rezervasyonId, String kullaniciAdi) {
        Misafir misafir = misafirBul(kullaniciAdi);
        Rezervasyon rezervasyon = rezervasyonRepository.findById(rezervasyonId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rezervasyon bulunamadi."));

        // Misafir yalnizca kendi rezervasyonunu iptal edebilir
        if (!rezervasyon.getMisafir().getMisafirId().equals(misafir.getMisafirId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bu rezervasyon size ait degil.");
        }
        if (!"onaylandi".equals(rezervasyon.getDurum()) && !"beklemede".equals(rezervasyon.getDurum())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Bu rezervasyon iptal edilemez. Su anki durum: " + rezervasyon.getDurum());
        }
                // Giris tarihi gecmis rezervasyon iptal edilemez
        if (rezervasyon.getGirisTarihi().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Giris tarihi gecmis bir rezervasyon iptal edilemez.");
        }

        rezervasyon.setDurum("iptal");
        rezervasyonRepository.saveAndFlush(rezervasyon);
        return cevap(rezervasyon);
    }

    public List<RezervasyonResponse> benimkiler(String kullaniciAdi) {
        Misafir misafir = misafirBul(kullaniciAdi);
        return rezervasyonRepository.findByMisafirMisafirIdOrderByGirisTarihiDesc(misafir.getMisafirId())
                .stream()
                .map(this::cevap)
                .toList();
    }

    private Misafir misafirBul(String kullaniciAdi) {
        return kullaniciRepository.findByKullaniciAdi(kullaniciAdi)
                .map(Kullanici::getMisafir)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Bu islem yalnizca misafir hesaplari icindir."));
    }

    private RezervasyonResponse cevap(Rezervasyon r) {
        return new RezervasyonResponse(r.getRezervasyonId(), r.getOda().getOdaNo(),
                r.getOda().getOdaTipi().getAd(), r.getGirisTarihi(), r.getCikisTarihi(),
                r.getKisiSayisi(), r.getDurum(), r.getOlusturmaZamani());
    }
}