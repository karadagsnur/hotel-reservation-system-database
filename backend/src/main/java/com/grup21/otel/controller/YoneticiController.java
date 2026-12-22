package com.grup21.otel.controller;

import com.grup21.otel.dto.AylikRaporResponse;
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
import com.grup21.otel.service.RaporService;
import com.grup21.otel.service.YoneticiService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// /api/yonetici/** adreslerine yalnizca YONETICI rolu girebilir (SecurityConfig).
@RestController
@RequestMapping("/api/yonetici")
public class YoneticiController {

    private final YoneticiService yoneticiService;
    private final RaporService raporService;

    public YoneticiController(YoneticiService yoneticiService, RaporService raporService) {
        this.yoneticiService = yoneticiService;
        this.raporService = raporService;
    }

    // ---------- Oda tipi ----------
    @GetMapping("/oda-tipleri")
    public List<OdaTipi> odaTipleri() {
        return yoneticiService.odaTipleri();
    }

    @PostMapping("/oda-tipleri")
    @ResponseStatus(HttpStatus.CREATED)
    public OdaTipi odaTipiEkle(@Valid @RequestBody OdaTipiRequest istek) {
        return yoneticiService.odaTipiKaydet(null, istek);
    }

    @PutMapping("/oda-tipleri/{id}")
    public OdaTipi odaTipiGuncelle(@PathVariable Long id, @Valid @RequestBody OdaTipiRequest istek) {
        return yoneticiService.odaTipiKaydet(id, istek);
    }

    @DeleteMapping("/oda-tipleri/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void odaTipiSil(@PathVariable Long id) {
        yoneticiService.odaTipiSil(id);
    }

    // ---------- Oda ----------
    @GetMapping("/odalar")
    public List<Oda> odalar() {
        return yoneticiService.odalar();
    }

    @PostMapping("/odalar")
    @ResponseStatus(HttpStatus.CREATED)
    public Oda odaEkle(@Valid @RequestBody OdaRequest istek) {
        return yoneticiService.odaKaydet(null, istek);
    }

    @PutMapping("/odalar/{id}")
    public Oda odaGuncelle(@PathVariable Long id, @Valid @RequestBody OdaRequest istek) {
        return yoneticiService.odaKaydet(id, istek);
    }

    @DeleteMapping("/odalar/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void odaSil(@PathVariable Long id) {
        yoneticiService.odaSil(id);
    }

    // ---------- Sezon fiyati ----------
    @GetMapping("/sezon-fiyatlari")
    public List<SezonFiyati> sezonFiyatlari() {
        return yoneticiService.sezonFiyatlari();
    }

    @PostMapping("/sezon-fiyatlari")
    @ResponseStatus(HttpStatus.CREATED)
    public SezonFiyati sezonFiyatiEkle(@Valid @RequestBody SezonFiyatiRequest istek) {
        return yoneticiService.sezonFiyatiKaydet(null, istek);
    }

    @PutMapping("/sezon-fiyatlari/{id}")
    public SezonFiyati sezonFiyatiGuncelle(@PathVariable Long id, @Valid @RequestBody SezonFiyatiRequest istek) {
        return yoneticiService.sezonFiyatiKaydet(id, istek);
    }

    @DeleteMapping("/sezon-fiyatlari/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sezonFiyatiSil(@PathVariable Long id) {
        yoneticiService.sezonFiyatiSil(id);
    }

    // ---------- Ek hizmet ----------
    @GetMapping("/ek-hizmetler")
    public List<EkHizmet> ekHizmetler() {
        return yoneticiService.ekHizmetler();
    }

    @PostMapping("/ek-hizmetler")
    @ResponseStatus(HttpStatus.CREATED)
    public EkHizmet ekHizmetEkle(@Valid @RequestBody EkHizmetRequest istek) {
        return yoneticiService.ekHizmetKaydet(null, istek);
    }

    @PutMapping("/ek-hizmetler/{id}")
    public EkHizmet ekHizmetGuncelle(@PathVariable Long id, @Valid @RequestBody EkHizmetRequest istek) {
        return yoneticiService.ekHizmetKaydet(id, istek);
    }

    @DeleteMapping("/ek-hizmetler/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ekHizmetSil(@PathVariable Long id) {
        yoneticiService.ekHizmetSil(id);
    }

    // ---------- Personel ----------
    @GetMapping("/personel")
    public List<Personel> personeller() {
        return yoneticiService.personeller();
    }

    @PostMapping("/personel")
    @ResponseStatus(HttpStatus.CREATED)
    public Personel personelEkle(@Valid @RequestBody PersonelRequest istek) {
        return yoneticiService.personelKaydet(null, istek);
    }

    @PutMapping("/personel/{id}")
    public Personel personelGuncelle(@PathVariable Long id, @Valid @RequestBody PersonelRequest istek) {
        return yoneticiService.personelKaydet(id, istek);
    }

    @DeleteMapping("/personel/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void personelSil(@PathVariable Long id) {
        yoneticiService.personelSil(id);
    }

    // ---------- Rapor ve log ----------
    @GetMapping("/rapor/aylik")
    public AylikRaporResponse aylikRapor(@RequestParam int yil, @RequestParam int ay) {
        return raporService.aylikRapor(yil, ay);
    }

    @GetMapping("/islem-loglari")
    public List<IslemLog> sonIslemler() {
        return yoneticiService.sonIslemler();
    }
}