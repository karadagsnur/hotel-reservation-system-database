package com.grup21.otel.service;

import com.grup21.otel.dto.*;
import com.grup21.otel.entity.*;
import com.grup21.otel.repository.*;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class KonaklamaService {

    private final KonaklamaRepository konaklamaRepository;
    private final RezervasyonRepository rezervasyonRepository;
    private final KullaniciRepository kullaniciRepository;
    private final EkHizmetRepository ekHizmetRepository;
    private final KonaklamaHizmetiRepository konaklamaHizmetiRepository;
    private final OdemeRepository odemeRepository;
    private final JdbcTemplate jdbcTemplate;

    public KonaklamaService(KonaklamaRepository konaklamaRepository,
                            RezervasyonRepository rezervasyonRepository,
                            KullaniciRepository kullaniciRepository,
                            EkHizmetRepository ekHizmetRepository,
                            KonaklamaHizmetiRepository konaklamaHizmetiRepository,
                            OdemeRepository odemeRepository,
                            JdbcTemplate jdbcTemplate) {
        this.konaklamaRepository = konaklamaRepository;
        this.rezervasyonRepository = rezervasyonRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.ekHizmetRepository = ekHizmetRepository;
        this.konaklamaHizmetiRepository = konaklamaHizmetiRepository;
        this.odemeRepository = odemeRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    // CHECK-IN: Konaklama kaydi olusur. Oda 'dolu', rezervasyon 'konaklamada'
    // durumuna veritabanindaki trigger tarafindan getirilir.
    @Transactional
    public KonaklamaResponse checkin(Long rezervasyonId, String kullaniciAdi) {
        Rezervasyon rezervasyon = rezervasyonRepository.findById(rezervasyonId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rezervasyon bulunamadi."));

        if (!"onaylandi".equals(rezervasyon.getDurum())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Yalnizca onaylanmis rezervasyona check-in yapilabilir. Su anki durum: " + rezervasyon.getDurum());
        }
        if (rezervasyon.getGirisTarihi().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Giris tarihi henuz gelmedi.");
        }

        Personel personel = kullaniciRepository.findByKullaniciAdi(kullaniciAdi)
                .map(Kullanici::getPersonel)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Check-in yalnizca personel tarafindan yapilabilir."));

        Konaklama konaklama = new Konaklama();
        konaklama.setRezervasyon(rezervasyon);
        konaklama.setPersonel(personel);
        konaklama.setCheckinZamani(LocalDateTime.now());
        konaklama.setDurum("devam");
        // saveAndFlush: trigger hatasi (ornegin oda dolu) hemen burada ortaya ciksin
        konaklamaRepository.saveAndFlush(konaklama);

        return cevap(konaklama);
    }

    @Transactional
    public void hizmetEkle(Long konaklamaId, HizmetEkleRequest istek) {
        Konaklama konaklama = aktifKonaklama(konaklamaId);
        EkHizmet hizmet = ekHizmetRepository.findById(istek.hizmetId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ek hizmet bulunamadi."));

        KonaklamaHizmeti kayit = new KonaklamaHizmeti();
        kayit.setKonaklama(konaklama);
        kayit.setHizmet(hizmet);
        kayit.setAdet(istek.adet());
        kayit.setTarih(LocalDate.now());
        konaklamaHizmetiRepository.save(kayit);
    }

    @Transactional
    public void odemeAl(Long konaklamaId, OdemeRequest istek) {
        Konaklama konaklama = konaklamaBul(konaklamaId);

        Odeme odeme = new Odeme();
        odeme.setKonaklama(konaklama);
        odeme.setTutar(istek.tutar());
        odeme.setYontem(istek.yontem());
        odeme.setTarih(LocalDateTime.now());
        odemeRepository.save(odeme);
    }

    // sp_konaklama_toplam_tutar: her gecenin sezon fiyati + ek hizmetler - odenenler
    public HesapResponse hesap(Long konaklamaId) {
        konaklamaBul(konaklamaId);
        return jdbcTemplate.queryForObject(
                "CALL sp_konaklama_toplam_tutar(?)",
                (satir, sira) -> new HesapResponse(
                        satir.getInt("gece_sayisi"),
                        satir.getBigDecimal("oda_tutari"),
                        satir.getBigDecimal("hizmet_tutari"),
                        satir.getBigDecimal("toplam"),
                        satir.getBigDecimal("odenen"),
                        satir.getBigDecimal("kalan")),
                konaklamaId);
    }

    // sp_checkout: konaklamayi kapatir ve odemeyi tek transaction icinde alir.
    // Herhangi bir adim hata verirse prosedur ROLLBACK yapar, hicbir sey degismez.
    public HesapResponse checkout(Long konaklamaId, CheckoutRequest istek) {
        konaklamaBul(konaklamaId);
        try {
            jdbcTemplate.update("CALL sp_checkout(?, ?, ?)",
                    konaklamaId, istek.odemeTutari(), istek.yontem());
        } catch (DataAccessException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Check-out tamamlanamadi, islem geri alindi (ROLLBACK): "
                            + e.getMostSpecificCause().getMessage());
        }
        return hesap(konaklamaId);
    }

    private Konaklama konaklamaBul(Long konaklamaId) {
        return konaklamaRepository.findById(konaklamaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Konaklama bulunamadi."));
    }

    private Konaklama aktifKonaklama(Long konaklamaId) {
        Konaklama konaklama = konaklamaBul(konaklamaId);
        if (!"devam".equals(konaklama.getDurum())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu konaklama tamamlanmis.");
        }
        return konaklama;
    }

    private KonaklamaResponse cevap(Konaklama k) {
        Rezervasyon r = k.getRezervasyon();
        return new KonaklamaResponse(k.getKonaklamaId(), r.getRezervasyonId(), r.getOda().getOdaNo(),
                r.getMisafir().getAd() + " " + r.getMisafir().getSoyad(),
                k.getCheckinZamani(), k.getDurum());
    }
}