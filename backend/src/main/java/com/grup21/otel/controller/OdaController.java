package com.grup21.otel.controller;

import com.grup21.otel.dto.OdaRequest;
import com.grup21.otel.entity.Oda;
import com.grup21.otel.service.OdaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/yonetici/odalar")
@PreAuthorize("hasRole('YONETICI')")
public class OdaController {

    private final OdaService service;

    public OdaController(OdaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Oda> listele() {
        return service.listele();
    }

    @GetMapping("/{id}")
    public Oda getir(@PathVariable("id") Long id) {
        return service.getir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Oda ekle(@Valid @RequestBody OdaRequest istek) {
        return service.ekle(istek);
    }

    @PutMapping("/{id}")
    public Oda guncelle(
            @PathVariable("id") Long id,
            @Valid @RequestBody OdaRequest istek) {
        return service.guncelle(id, istek);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sil(@PathVariable("id") Long id) {
        service.sil(id);
    }
}
