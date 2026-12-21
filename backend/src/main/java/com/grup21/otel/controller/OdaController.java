package com.grup21.otel.controller;

import com.grup21.otel.dto.BosOdaResponse;
import com.grup21.otel.service.OdaAramaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/odalar")
public class OdaController {

    private final OdaAramaService odaAramaService;

    public OdaController(OdaAramaService odaAramaService) {
        this.odaAramaService = odaAramaService;
    }

    // Ornek: GET /api/odalar/bos?giris=2027-01-10&cikis=2027-01-12&odaTipiId=1
    @GetMapping("/bos")
    public List<BosOdaResponse> bosOdalar(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate giris,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate cikis,
            @RequestParam(required = false) Long odaTipiId) {
        return odaAramaService.bosOdalar(giris, cikis, odaTipiId);
    }
}