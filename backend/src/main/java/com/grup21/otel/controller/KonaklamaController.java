package com.grup21.otel.controller;

import com.grup21.otel.dto.*;
import com.grup21.otel.service.KonaklamaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

// /api/resepsiyon/** altinda oldugu icin yalnizca resepsiyon ve yonetici erisebilir
@RestController
@RequestMapping("/api/resepsiyon/konaklamalar")
public class KonaklamaController {

    private final KonaklamaService konaklamaService;

    public KonaklamaController(KonaklamaService konaklamaService) {
        this.konaklamaService = konaklamaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KonaklamaResponse checkin(@Valid @RequestBody CheckinRequest istek, Principal kullanici) {
        return konaklamaService.checkin(istek.rezervasyonId(), kullanici.getName());
    }

    @PostMapping("/{id}/hizmetler")
    @ResponseStatus(HttpStatus.CREATED)
    public void hizmetEkle(@PathVariable Long id, @Valid @RequestBody HizmetEkleRequest istek) {
        konaklamaService.hizmetEkle(id, istek);
    }

    @PostMapping("/{id}/odemeler")
    @ResponseStatus(HttpStatus.CREATED)
    public void odemeAl(@PathVariable Long id, @Valid @RequestBody OdemeRequest istek) {
        konaklamaService.odemeAl(id, istek);
    }

    @GetMapping("/{id}/hesap")
    public HesapResponse hesap(@PathVariable Long id) {
        return konaklamaService.hesap(id);
    }

    @PostMapping("/{id}/checkout")
    public HesapResponse checkout(@PathVariable Long id, @RequestBody CheckoutRequest istek) {
        return konaklamaService.checkout(id, istek);
    }
}