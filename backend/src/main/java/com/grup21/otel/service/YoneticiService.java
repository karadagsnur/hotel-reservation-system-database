package com.grup21.otel.service;

import com.grup21.otel.dto.EkHizmetRequest;
import com.grup21.otel.dto.OdaRequest;
import com.grup21.otel.dto.OdaTipiRequest;
import com.grup21.otel.dto.PersonelRequest;
import com.grup21.otel.dto.SezonFiyatiRequest;
import com.grup21.otel.entity.EkHizmet;
import com.grup21.otel.entity.IslemLog;
import com.grup21.otel.entity.Oda;
import com.grup21.otel.entity.OdaTipi;
import com.grup21.otel.entity.Personel;
import com.grup21.otel.entity.SezonFiyati;
import com.grup21.otel.repository.EkHizmetRepository;
import com.grup21.otel.repository.IslemLogRepository;
import com.grup21.otel.repository.OdaRepository;
import com.grup21.otel.repository.OdaTipiRepository;
import com.grup21.otel.repository.PersonelRepository;
import com.grup21.otel.repository.SezonFiyatiRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// Yonetici ekranlarinin ekleme, listeleme, guncelleme ve silme (CRUD) islemleri.
// Ayni ad (UNIQUE), eksi fiyat (CHECK), kullanilan kaydi silme (FOREIGN KEY) ve
// sezon cakismasi (trigger) kurallarini veritabani uygular; hatalar 409 olarak doner.
@Service
@Transactional
public class YoneticiService {

    private final OdaTipiRepository odaTipiRepository;
    private final OdaRepository odaRepository;
    private final SezonFiyatiRepository sezonFiyatiRepository;
    private final EkHizmetRepository ekHizmetRepository;
    private final PersonelRepository personelRepository;
    private final IslemLogRepository islemLogRepository;

    public YoneticiService(OdaTipiRepository odaTipiRepository,
                           OdaRepository odaRepository,
                           SezonFiyatiRepository sezonFiyatiRepository,
                           EkHizmetRepository ekHizmetRepository,
                           PersonelRepository personelRepository,
                           IslemLogRepository islemLogRepository) {
        this.odaTipiRepository = odaTipiRepository;
        this.odaRepository = odaRepository;
        this.sezonFiyatiRepository = sezonFiyatiRepository;
        this.ekHizmetRepository = ekHizmetRepository;
        this.personelRepository = personelRepository;
        this.islemLogRepository = islemLogRepository;
    }

    // ---------- Oda tipi ----------
    public List<OdaTipi> odaTipleri() {
        return odaTipiRepository.findAll(Sort.by("odaTipiId"));
    }

    public OdaTipi odaTipiKaydet(Long id, OdaTipiRequest istek) {
        OdaTipi tip = (id == null) ? new OdaTipi() : bul(odaTipiRepository, id, "Oda tipi");
        tip.setAd(istek.ad());
        tip.setKapasite(istek.kapasite());
        tip.setAciklama(istek.aciklama());
        tip.setTemelFiyat(istek.temelFiyat());
        return odaTipiRepository.saveAndFlush(tip);
    }

    public void odaTipiSil(Long id) {
        sil(odaTipiRepository, id, "Oda tipi");
    }

    // ---------- Oda ----------
    public List<Oda> odalar() {
        return odaRepository.findAllByOrderByOdaNo();
    }

    public Oda odaKaydet(Long id, OdaRequest istek) {
        Oda oda = (id == null) ? new Oda() : bul(odaRepository, id, "Oda");
        oda.setOdaNo(istek.odaNo());
        oda.setKat(istek.kat());
        oda.setOdaTipi(bul(odaTipiRepository, istek.odaTipiId(), "Oda tipi"));

        if (istek.durum() != null && !istek.durum().equals(oda.getDurum())) {
            // Icinde misafir olan ya da temizlenmeyi bekleyen odanin durumunu elle degistirmiyoruz
            if ("dolu".equals(oda.getDurum()) || "temizlikte".equals(oda.getDurum())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Odanin durumu su an degistirilemez: " + oda.getDurum());
            }
            oda.setDurum(istek.durum());
        }
        return odaRepository.saveAndFlush(oda);
    }

    public void odaSil(Long id) {
        sil(odaRepository, id, "Oda");
    }

    // ---------- Sezon fiyati ----------
    public List<SezonFiyati> sezonFiyatlari() {
        return sezonFiyatiRepository.findAllByOrderByBaslangic();
    }

    public SezonFiyati sezonFiyatiKaydet(Long id, SezonFiyatiRequest istek) {
        if (istek.bitis().isBefore(istek.baslangic())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Bitis tarihi baslangic tarihinden once olamaz.");
        }
        SezonFiyati sezon = (id == null) ? new SezonFiyati() : bul(sezonFiyatiRepository, id, "Sezon fiyati");
        sezon.setOdaTipi(bul(odaTipiRepository, istek.odaTipiId(), "Oda tipi"));
        sezon.setSezonAdi(istek.sezonAdi());
        sezon.setBaslangic(istek.baslangic());
        sezon.setBitis(istek.bitis());
        sezon.setGecelikFiyat(istek.gecelikFiyat());
        return sezonFiyatiRepository.saveAndFlush(sezon);
    }

    public void sezonFiyatiSil(Long id) {
        sil(sezonFiyatiRepository, id, "Sezon fiyati");
    }

    // ---------- Ek hizmet ----------
    public List<EkHizmet> ekHizmetler() {
        return ekHizmetRepository.findAll(Sort.by("hizmetId"));
    }

    public EkHizmet ekHizmetKaydet(Long id, EkHizmetRequest istek) {
        EkHizmet hizmet = (id == null) ? new EkHizmet() : bul(ekHizmetRepository, id, "Ek hizmet");
        hizmet.setAd(istek.ad());
        hizmet.setBirimFiyat(istek.birimFiyat());
        return ekHizmetRepository.saveAndFlush(hizmet);
    }

    public void ekHizmetSil(Long id) {
        sil(ekHizmetRepository, id, "Ek hizmet");
    }

    // ---------- Personel ----------
    public List<Personel> personeller() {
        return personelRepository.findAll(Sort.by("personelId"));
    }

    public Personel personelKaydet(Long id, PersonelRequest istek) {
        Personel personel = (id == null) ? new Personel() : bul(personelRepository, id, "Personel");
        personel.setAd(istek.ad());
        personel.setSoyad(istek.soyad());
        personel.setGorev(istek.gorev());
        personel.setTelefon(istek.telefon());
        personel.setIseGirisTarihi(istek.iseGirisTarihi());
        return personelRepository.saveAndFlush(personel);
    }

    public void personelSil(Long id) {
        sil(personelRepository, id, "Personel");
    }

    // ---------- Islem logu (trigger'larin yazdigi kayitlar) ----------
    public List<IslemLog> sonIslemler() {
        return islemLogRepository.findTop50ByOrderByLogIdDesc();
    }

    // ---------- Ortak yardimcilar ----------
    private <T> T bul(JpaRepository<T, Long> repository, Long id, String ad) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, ad + " bulunamadi."));
    }

    // flush: silme hemen veritabanina gitsin; FOREIGN KEY hatasi varsa burada ortaya ciksin
    private <T> void sil(JpaRepository<T, Long> repository, Long id, String ad) {
        repository.delete(bul(repository, id, ad));
        repository.flush();
    }
}