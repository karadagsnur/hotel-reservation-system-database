package com.grup21.otel.controller;

import com.grup21.otel.dto.GunlukHareketResponse;
import com.grup21.otel.dto.OdaDurumResponse;
import com.grup21.otel.service.ResepsiyonService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// /api/resepsiyon/** adreslerine yalnizca resepsiyon ve yonetici girebilir (SecurityConfig)
@RestController
@RequestMapping("/api/resepsiyon")
public class ResepsiyonController {

    private final ResepsiyonService resepsiyonService;

    public ResepsiyonController(ResepsiyonService resepsiyonService) {
        this.resepsiyonService = resepsiyonService;
    }

    @GetMapping("/bugun")
    public List<GunlukHareketResponse> bugun() {
        return resepsiyonService.bugunkuGirisCikislar();
    }

    @GetMapping("/oda-durumu")
    public List<OdaDurumResponse> odaDurumu() {
        return resepsiyonService.odaDurumlari();
    }
}