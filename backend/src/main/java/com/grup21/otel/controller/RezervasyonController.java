package com.grup21.otel.controller;

import com.grup21.otel.dto.RezervasyonRequest;
import com.grup21.otel.dto.RezervasyonResponse;
import com.grup21.otel.service.RezervasyonService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/rezervasyonlar")
public class RezervasyonController {

    private final RezervasyonService rezervasyonService;

    public RezervasyonController(RezervasyonService rezervasyonService) {
        this.rezervasyonService = rezervasyonService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RezervasyonResponse olustur(@Valid @RequestBody RezervasyonRequest istek, Principal kullanici) {
        return rezervasyonService.olustur(istek, kullanici.getName());
    }

    @GetMapping("/benim")
    public List<RezervasyonResponse> benimkiler(Principal kullanici) {
        return rezervasyonService.benimkiler(kullanici.getName());
    }

    @PostMapping("/{id}/iptal")
    public RezervasyonResponse iptal(@PathVariable Long id, Principal kullanici) {
        return rezervasyonService.iptal(id, kullanici.getName());
    }
}