package com.grup21.otel.controller;

import com.grup21.otel.dto.OdaTipiRequest;
import com.grup21.otel.entity.OdaTipi;
import com.grup21.otel.service.OdaTipiService;

import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/yonetici/oda-tipleri")
@PreAuthorize("hasRole('YONETICI')")
public class OdaTipiController {

    private final OdaTipiService service;

    public OdaTipiController(OdaTipiService service) {
        this.service = service;
    }

    @GetMapping
    public List<OdaTipi> listele() {
        return service.listele();
    }

    @GetMapping("/{id}")
    public OdaTipi getir(@PathVariable("id") Long id) {
        return service.getir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OdaTipi ekle(@Valid @RequestBody OdaTipiRequest istek) {
        return service.ekle(istek);
    }

    @PutMapping("/{id}")
    public OdaTipi guncelle(
            @PathVariable("id") Long id,
            @Valid @RequestBody OdaTipiRequest istek) {

        return service.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sil(@PathVariable("id") Long id) {
        service.sil(id);
    }
}